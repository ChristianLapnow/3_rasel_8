package cinematch.Lobby;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Controller
@ServerEndpoint("/lobby/{lobbyId}/{username}")
public class LobbySocket {

    private static final Map<String, Lobby> lobbies = new ConcurrentHashMap<>();
    private static final ObjectMapper mapper = new ObjectMapper();

    private final Logger logger = LoggerFactory.getLogger(LobbySocket.class);

    @OnOpen
    public void onOpen(Session session,
                       @PathParam("lobbyId") String lobbyId,
                       @PathParam("username") String username) {
        Lobby lobby = lobbies.computeIfAbsent(lobbyId, id -> new Lobby(id));
        lobby.addMember(session, username);
        broadcastLobbyState(lobby);
    }

    @OnMessage
    public void onMessage(String message,
                          Session session,
                          @PathParam("lobbyId") String lobbyId,
                          @PathParam("username") String username) {
        Lobby lobby = lobbies.get(lobbyId);
        if (lobby == null) {
            sendError(session, "Lobby not found");
            return;
        }

        LobbyClientMessage msg;
        try {
            msg = mapper.readValue(message, LobbyClientMessage.class);
        } catch (IOException e) {
            sendError(session, "Invalid message format");
            return;
        }

        String type = msg.getType();
        if (type == null) {
            sendError(session, "Message type is required");
            return;
        }

        switch (type) {
            case "READY":
                lobby.setReady(session, true);
                broadcastLobbyState(lobby);
                break;
            case "UNREADY":
                lobby.setReady(session, false);
                broadcastLobbyState(lobby);
                break;
            case "START":
                handleStart(session, lobby, username);
                break;
            case "LEAVE":
                handleLeave(session, lobby);
                break;
            default:
                sendError(session, "Unknown message type: " + type);
        }
    }

    @OnClose
    public void onClose(Session session,
                        @PathParam("lobbyId") String lobbyId,
                        @PathParam("username") String username) {
        Lobby lobby = lobbies.get(lobbyId);
        if (lobby == null) {
            return;
        }
        lobby.removeMember(session);
        if (lobby.isEmpty()) {
            lobbies.remove(lobbyId);
        } else {
            broadcastLobbyState(lobby);
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        logger.error("LobbySocket error", throwable);
    }

    private void handleStart(Session session, Lobby lobby, String username) {
        if (!lobby.isAdmin(session)) {
            sendError(session, "Only the admin can start the session");
            return;
        }
        if (!lobby.allReady()) {
            sendError(session, "Not all users are ready");
            return;
        }

        String swipeSessionId = UUID.randomUUID().toString();
        lobby.setSwipeSessionId(swipeSessionId);

        LobbyServerMessage startMsg = new LobbyServerMessage();
        startMsg.setType("START");
        startMsg.setLobbyId(lobby.getLobbyId());
        startMsg.setSwipeSessionId(swipeSessionId);

        broadcast(lobby, startMsg);
    }

    private void handleLeave(Session session, Lobby lobby) {
        lobby.removeMember(session);
        if (lobby.isEmpty()) {
            lobbies.remove(lobby.getLobbyId());
        } else {
            broadcastLobbyState(lobby);
        }
        try {
            session.close();
        } catch (IOException ignored) {
        }
    }

    private void broadcastLobbyState(Lobby lobby) {
        LobbyServerMessage msg = new LobbyServerMessage();
        msg.setType("LOBBY_STATE");
        msg.setLobbyId(lobby.getLobbyId());
        msg.setSwipeSessionId(lobby.getSwipeSessionId());
        msg.setMembers(lobby.getMemberSnapshots());
        broadcast(lobby, msg);
    }

    private void broadcast(Lobby lobby, LobbyServerMessage msg) {
        String json;
        try {
            json = mapper.writeValueAsString(msg);
        } catch (IOException e) {
            logger.error("Failed to serialize lobby message", e);
            return;
        }

        for (Session s : lobby.getSessions()) {
            if (!s.isOpen()) {
                continue;
            }
            try {
                s.getBasicRemote().sendText(json);
            } catch (IOException e) {
                logger.error("Failed to send lobby message", e);
            }
        }
    }

    private void sendError(Session session, String error) {
        LobbyServerMessage msg = new LobbyServerMessage();
        msg.setType("ERROR");
        msg.setError(error);

        try {
            session.getBasicRemote().sendText(mapper.writeValueAsString(msg));
        } catch (IOException ignored) {
        }
    }

    private static class Lobby {

        private final String lobbyId;
        private final Map<Session, LobbyMember> members = new ConcurrentHashMap<>();
        private volatile String swipeSessionId;

        Lobby(String lobbyId) {
            this.lobbyId = lobbyId;
        }

        String getLobbyId() {
            return lobbyId;
        }

        void addMember(Session session, String username) {
            boolean isFirst = members.isEmpty();
            LobbyMember member = new LobbyMember();
            member.setUsername(username);
            member.setReady(false);
            member.setAdmin(isFirst);
            members.put(session, member);
        }

        void removeMember(Session session) {
            if (!members.containsKey(session)) {
                return;
            }
            boolean wasAdmin = isAdmin(session);
            members.remove(session);
            if (wasAdmin && !members.isEmpty()) {
                Session newAdminSession = members.keySet().iterator().next();
                LobbyMember m = members.get(newAdminSession);
                if (m != null) {
                    m.setAdmin(true);
                }
            }
        }

        boolean isAdmin(Session session) {
            LobbyMember m = members.get(session);
            return m != null && m.isAdmin();
        }

        void setReady(Session session, boolean ready) {
            LobbyMember m = members.get(session);
            if (m != null) {
                m.setReady(ready);
            }
        }

        boolean allReady() {
            for (LobbyMember m : members.values()) {
                if (!m.isReady()) {
                    return false;
                }
            }
            return !members.isEmpty();
        }

        boolean isEmpty() {
            return members.isEmpty();
        }

        List<Session> getSessions() {
            return new ArrayList<>(members.keySet());
        }

        List<LobbyMemberSnapshot> getMemberSnapshots() {
            List<LobbyMemberSnapshot> list = new ArrayList<>();
            for (LobbyMember m : members.values()) {
                LobbyMemberSnapshot snap = new LobbyMemberSnapshot();
                snap.setUsername(m.getUsername());
                snap.setReady(m.isReady());
                snap.setAdmin(m.isAdmin());
                list.add(snap);
            }
            return Collections.unmodifiableList(list);
        }

        String getSwipeSessionId() {
            return swipeSessionId;
        }

        void setSwipeSessionId(String swipeSessionId) {
            this.swipeSessionId = swipeSessionId;
        }
    }

    private static class LobbyMember {

        private String username;
        private boolean ready;
        private boolean admin;

        String getUsername() {
            return username;
        }

        void setUsername(String username) {
            this.username = username;
        }

        boolean isReady() {
            return ready;
        }

        void setReady(boolean ready) {
            this.ready = ready;
        }

        boolean isAdmin() {
            return admin;
        }

        void setAdmin(boolean admin) {
            this.admin = admin;
        }
    }

    public static class LobbyMemberSnapshot {

        private String username;
        private boolean ready;
        private boolean admin;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public boolean isReady() {
            return ready;
        }

        public void setReady(boolean ready) {
            this.ready = ready;
        }

        public boolean isAdmin() {
            return admin;
        }

        public void setAdmin(boolean admin) {
            this.admin = admin;
        }
    }

    public static class LobbyClientMessage {

        private String type;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }
    }

    public static class LobbyServerMessage {

        private String type;
        private String lobbyId;
        private String swipeSessionId;
        private List<LobbyMemberSnapshot> members;
        private String error;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getLobbyId() {
            return lobbyId;
        }

        public void setLobbyId(String lobbyId) {
            this.lobbyId = lobbyId;
        }

        public String getSwipeSessionId() {
            return swipeSessionId;
        }

        public void setSwipeSessionId(String swipeSessionId) {
            this.swipeSessionId = swipeSessionId;
        }

        public List<LobbyMemberSnapshot> getMembers() {
            return members;
        }

        public void setMembers(List<LobbyMemberSnapshot> members) {
            this.members = members;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }
    }
}
