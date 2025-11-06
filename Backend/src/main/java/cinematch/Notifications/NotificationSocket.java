package cinematch.Notifications;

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
@ServerEndpoint("/notification/{username}")
public class NotificationSocket {

	// Sessions isolated per friendship
	private static Map<String, Session> sessionByUsername = new HashMap<>();

	private Logger logger = LoggerFactory.getLogger(NotificationSocket .class);

	@OnOpen
	public void onOpen(Session session, @PathParam("username") String username) throws IOException {

		logger.info("OPEN: notification session for user={}", username);

		sessionByUsername.putIfAbsent(username, session);
	}

	@OnMessage
	public void onMessage(Session session, @PathParam("username") String username, String message) throws IOException {

        String senderUsername = username;
        String recipientUsername = message;

        broadcast(recipientUsername, username);
	}

	@OnClose
	public void onClose(Session session, @PathParam("username") String username) throws IOException {
        sessionByUsername.remove(username);
	}

	@OnError
	public void onError(Session session, Throwable throwable) {
		logger.error("ERROR:", throwable);
	}

    /**
     * @param username : the user who is recieving the message
     * @param message : the user who sent the message
     */
	private void broadcast(@PathParam("username") String username, String message) {
        Session recipientSession = sessionByUsername.get(username);
        try {
            if (recipientSession != null)
                recipientSession.getBasicRemote().sendText(message);
        } catch (IOException ignore) { }
	}

	private void sendToSession(Session session, String message) throws IOException {
		session.getBasicRemote().sendText(message);
	}
}
