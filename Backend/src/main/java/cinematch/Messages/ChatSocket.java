package cinematch.Messages;

import cinematch.Friends.Friendship;
import cinematch.Friends.FriendshipRepository;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@ServerEndpoint("/chat/{friendshipId}/{username}")
public class ChatSocket {

	private static MessageRepository msgRepo;
	private static ChatRepository chatRepo;
	private static FriendshipRepository friendshipRepo;

	@Autowired
	public void setMessageRepository(MessageRepository repo) {
		msgRepo = repo;
	}

	@Autowired
	public void setChatRepository(ChatRepository repo) {
		chatRepo = repo;
	}

	@Autowired
	public void setFriendshipRepository(FriendshipRepository repo) {
		friendshipRepo = repo;
	}

	// Sessions isolated per friendship
	private static Map<Long, Map<Session, String>> sessionsByFriendship = new HashMap<>();

	private Logger logger = LoggerFactory.getLogger(ChatSocket.class);

	@OnOpen
	public void onOpen(Session session,
					   @PathParam("friendshipId") Long friendshipId,
					   @PathParam("username") String username) throws IOException {

		logger.info("OPEN: user={} friendship={}", username, friendshipId);

		sessionsByFriendship.putIfAbsent(friendshipId, new HashMap<>());
		sessionsByFriendship.get(friendshipId).put(session, username);

		sendToSession(session, getChatHistory(friendshipId));

		broadcast(friendshipId, "User " + username + " joined the chat");
	}

	@OnMessage
	public void onMessage(Session session,
						  @PathParam("friendshipId") Long friendshipId,
						  String message) throws IOException {

		String username = sessionsByFriendship.get(friendshipId).get(session);

		broadcast(friendshipId, username + ": " + message);

		Chat chat = chatRepo.findByFriendshipId(friendshipId);

		if (chat == null) {
			Friendship f = friendshipRepo.findById(friendshipId).orElse(null);
			chat = new Chat();
			chat.setFriendship(f);
			chatRepo.save(chat);
		}

		msgRepo.save(new Message(username, message, chat));

		logger.info("SAVED message for friendship {}", friendshipId);
	}

	@OnClose
	public void onClose(Session session,
						@PathParam("friendshipId") Long friendshipId) throws IOException {

		String username = sessionsByFriendship.get(friendshipId).remove(session);

		broadcast(friendshipId, "User " + username + " left the chat");

		if (sessionsByFriendship.get(friendshipId).isEmpty()) {
			sessionsByFriendship.remove(friendshipId);
		}
	}

	@OnError
	public void onError(Session session, Throwable throwable) {
		logger.error("ERROR:", throwable);
	}

	private void broadcast(Long friendshipId, String message) {
		Map<Session, String> groupSessions = sessionsByFriendship.get(friendshipId);
		if (groupSessions == null) return;

		groupSessions.forEach((s, u) -> {
			try {
				s.getBasicRemote().sendText(message);
			} catch (IOException ignored) {}
		});
	}

	private void sendToSession(Session session, String message) throws IOException {
		session.getBasicRemote().sendText(message);
	}

	private String getChatHistory(Long friendshipId) {

		Chat chat = chatRepo.findByFriendshipId(friendshipId);

		if (chat == null || chat.getMessages() == null) return "";

		return chat.getMessages()
				.stream()
				.map(m -> m.getUserName() + ": " + m.getContent())
				.collect(Collectors.joining("\n"));
	}
}
