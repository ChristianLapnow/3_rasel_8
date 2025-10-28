package com.example.demo.websocket;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Hashtable;
import java.util.Map;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * CineMatchSocket
 * Personalized WebSocket chat server for Demo3 experiment.
 * Supports timestamped broadcasts, direct messages, user listing,
 * and structured (JSON) server responses.
 *
 * Endpoint: ws://localhost:8080/cinematch/{username}
 */
@ServerEndpoint("/cinematch/{username}")
@Component
public class CineMatchSocket {

    private static final Map<Session, String> sessionUsernameMap = new Hashtable<>();
    private static final Map<String, Session> usernameSessionMap = new Hashtable<>();
    private final Logger logger = LoggerFactory.getLogger(CineMatchSocket.class);
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        logger.info("[CONNECT] " + username);

        if (usernameSessionMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists. Try another name.");
            session.close();
            return;
        }

        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);

        sendToUser(username, "Welcome to CineMatch Chat, " + username + "!");
        broadcast("🚀 " + username + " joined the chat at " + currentTime());
    }

    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        String username = sessionUsernameMap.get(session);
        logger.info("[MESSAGE] " + username + ": " + message);

        if (message.equalsIgnoreCase("!users")) {
            String users = String.join(", ", usernameSessionMap.keySet());
            sendToUser(username, "Online users: " + users);
            return;
        }

        if (message.startsWith("@")) {
            String[] parts = message.split("\\s+", 2);
            if (parts.length < 2) {
                sendToUser(username, "Invalid DM format. Use: @username message");
                return;
            }
            String target = parts[0].substring(1);
            String msg = parts[1];
            sendToUser(target, "[DM from " + username + "]: " + msg);
            sendToUser(username, "[DM to " + target + "]: " + msg);
            return;
        }

        broadcast("[" + currentTime() + "] " + username + ": " + message);
    }

    @OnClose
    public void onClose(Session session) throws IOException {
        String username = sessionUsernameMap.remove(session);
        if (username != null) {
            usernameSessionMap.remove(username);
            broadcast("❌ " + username + " disconnected at " + currentTime());
            logger.info("[DISCONNECT] " + username);
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        String username = sessionUsernameMap.get(session);
        logger.error("[ERROR] " + username + ": " + throwable.getMessage());
    }

    private void sendToUser(String username, String message) {
        Session session = usernameSessionMap.get(username);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(formatJson(username, message));
            } catch (IOException e) {
                logger.error("[SEND ERROR] " + e.getMessage());
            }
        }
    }

    private void broadcast(String message) {
        sessionUsernameMap.forEach((session, username) -> {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(formatJson("Server", message));
                } catch (IOException e) {
                    logger.error("[BROADCAST ERROR] " + e.getMessage());
                }
            }
        });
    }

    private String formatJson(String sender, String message) {
        String time = currentTime();
        return String.format("{\"time\":\"%s\",\"sender\":\"%s\",\"message\":\"%s\"}", time, sender, message);
    }

    private String currentTime() {
        return LocalDateTime.now().format(timeFormatter);
    }
}
