package com.example.androidexample.network;

import android.app.Activity;
import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

/**
 * Singleton WebSocketManager instance used for managing WebSocket connections
 * in the Android application.
 *
 * This instance ensures that there is only one WebSocketManager throughout
 * the application's lifecycle, allowing for centralized WebSocket handling.
 */
public class WebSocketManager {

    private static WebSocketManager instance;
    private MyWebSocketClient webSocketClient;
    private WebSocketListener webSocketListener;

    // for Notification WebSocket
    private WebSocketClient notificationSocket;
    private NotificationListener notificationListener;

    private WebSocketManager() {}

    /**
     * Retrieves a synchronized instance of the WebSocketManager, ensuring that
     * only one instance of the WebSocketManager exists throughout the application.
     * Synchronization ensures thread safety when accessing or creating the instance.
     *
     * @return A synchronized instance of WebSocketManager.
     */
    public static synchronized WebSocketManager getInstance() {
        if (instance == null) {
            instance = new WebSocketManager();
        }
        return instance;
    }

    /**
     * Sets the WebSocketListener for this WebSocketManager instance. The WebSocketListener
     * is responsible for handling WebSocket events, such as received messages and errors.
     *
     * @param listener The WebSocketListener to be set for this WebSocketManager.
     */
    public void setWebSocketListener(WebSocketListener listener) {
        this.webSocketListener = listener;
    }

    /**
     * Removes the currently set WebSocketListener from this WebSocketManager instance.
     * This action effectively disconnects the listener from handling WebSocket events.
     */
    public void removeWebSocketListener() {
        this.webSocketListener = null;
    }

    /**
     * Initiates a WebSocket connection to the specified server URL. This method
     * establishes a connection with the WebSocket server located at the given URL.
     *
     * Used by:
     *  - LobbyActivity for /lobby/{lobbyId}/{username}
     *  - SwipeMoviesActivity for /swipe/{sessionId}/{userId}
     *
     * @param serverUrl The URL of the WebSocket server to connect to.
     */
    public synchronized void connectWebSocket(String serverUrl) {
        try {
            // 🔥 Make sure any existing primary socket is closed first
            if (webSocketClient != null &&
                    (webSocketClient.isOpen() || webSocketClient.isClosing())) {
                Log.d("ChatWS", "Closing existing WebSocket before connecting to: " + serverUrl);
                try {
                    webSocketClient.close();
                } catch (Exception e) {
                    Log.e("ChatWS", "Error closing previous WebSocket", e);
                }
            }

            URI serverUri = URI.create(serverUrl);
            Log.d("ChatWS", "Connecting WebSocket to: " + serverUrl);

            webSocketClient = new MyWebSocketClient(serverUri);
            webSocketClient.connect();

        } catch (Exception e) {
            Log.e("ChatWS", "Failed to connect WebSocket to: " + serverUrl, e);
            if (webSocketListener != null) {
                webSocketListener.onWebSocketError(e);
            }
        }
    }

    /**
     * Sends a WebSocket message to the connected WebSocket server. This method allows
     * the application to send a message to the server through the established WebSocket
     * connection.
     *
     * @param message The message to be sent to the WebSocket server.
     */
    public void sendMessage(String message) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.send(message);
        } else {
            Log.w("ChatWS", "sendMessage called but WebSocket is not open. Message=" + message);
        }
    }

    /**
     * Disconnects the WebSocket connection, terminating the communication with the
     * WebSocket server.
     *
     * Called when:
     *  - Leaving LobbyActivity
     *  - Navigating from lobby -> swipe
     *  - Destroying SwipeMoviesActivity
     */
    public synchronized void disconnectWebSocket() {
        if (webSocketClient != null) {
            try {
                Log.d("ChatWS", "Closing WebSocket: " + webSocketClient.getURI());
                webSocketClient.close();
            } catch (Exception e) {
                Log.e("ChatWS", "Error closing WebSocket", e);
            } finally {
                webSocketClient = null;
            }
        }
    }


    // ---------- Notification WebSocket Section -----------
    public void setNotificationListener(NotificationListener listener) {
        this.notificationListener = listener;
    }

    public void connectNotificationSocket(String serverUrl) {
        try {
            if (notificationSocket != null && notificationSocket.isOpen()) {
                Log.d("NotificationWS", "Already connected");
                return;
            }

            notificationSocket = new WebSocketClient(URI.create(serverUrl)) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    Log.d("NotificationWS", "✅ Connected to notification socket: " + serverUrl);
                }

                @Override
                public void onMessage(String message) {
                    Log.d("NotificationWS", "📨 Incoming notification message: " + message);

                    if (notificationListener != null) {
                        Log.d("NotificationWS", "➡️ Passing message to listener");
                        notificationListener.onNotificationMessage(message);
                    } else {
                        Log.w("NotificationWS", "⚠️ No listener set for notifications!");
                    }
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    Log.d("NotificationWS", "❌ Notification socket closed: " + reason);
                }

                @Override
                public void onError(Exception ex) {
                    Log.e("NotificationWS", "⚠️ Notification socket error", ex);
                }
            };

            notificationSocket.connect();

        } catch (Exception e) {
            Log.e("NotificationWS", "❌ Failed to connect to notification socket", e);
        }
    }


    public void disconnectNotificationSocket() {
        if (notificationSocket != null) {
            try {
                notificationSocket.close();
                Log.d("NotificationWS", "Notification socket disconnected");
            } catch (Exception e) {
                Log.e("NotificationWS", "Error disconnecting notification socket", e);
            }
            notificationSocket = null;
        }
    }

    public void sendNotification(String recipientUsername) {
        if (notificationSocket != null && notificationSocket.isOpen()) {
            Log.d("NotificationWS", "Sending notification to " + recipientUsername);
            notificationSocket.send(recipientUsername);
        } else {
            Log.w("NotificationWS", "Notification socket not open; cannot send to " + recipientUsername);
        }
    }


    // for lobby/swipe websocket (primary socket)
    /**
     * A private inner class that extends WebSocketClient and represents a WebSocket
     * client instance tailored for specific functionalities within the WebSocketManager.
     * This class encapsulates the WebSocketClient and provides custom behavior or
     * handling for WebSocket communication as needed by the application.
     */
    private class MyWebSocketClient extends WebSocketClient {

        private MyWebSocketClient(URI serverUri) {
            super(serverUri);
        }

        private void runOnUiIfPossible(Runnable r) {
            if (webSocketListener instanceof Activity) {
                Activity act = (Activity) webSocketListener;
                act.runOnUiThread(r);
            } else {
                r.run();
            }
        }

        /**
         * Called when the WebSocket connection is successfully opened and a handshake
         * with the server has been completed.
         */
        @Override
        public void onOpen(ServerHandshake handshakedata) {
            Log.d("ChatWS", "✅ WebSocket connected to: " + getURI());
            if (webSocketListener != null) {
                runOnUiIfPossible(() -> webSocketListener.onWebSocketOpen(handshakedata));
            }
        }

        /**
         * Called when a WebSocket message is received from the server.
         */
        @Override
        public void onMessage(String message) {
            Log.d("ChatWS", "💬 Message received: " + message);
            if (webSocketListener != null) {
                runOnUiIfPossible(() -> webSocketListener.onWebSocketMessage(message));
            }
        }

        /**
         * Called when the WebSocket connection is closed.
         */
        @Override
        public void onClose(int code, String reason, boolean remote) {
            Log.d("ChatWS", "❌ WebSocket closed. Code=" + code +
                    " Reason=" + reason + " Remote=" + remote);
            if (webSocketListener != null) {
                runOnUiIfPossible(() -> webSocketListener.onWebSocketClose(code, reason, remote));
            }
        }

        /**
         * Called when an error occurs during WebSocket communication.
         */
        @Override
        public void onError(Exception ex) {
            Log.e("ChatWS", "⚠️ WebSocket error", ex);
            if (webSocketListener != null) {
                runOnUiIfPossible(() -> webSocketListener.onWebSocketError(ex));
            }
        }
    }
}
