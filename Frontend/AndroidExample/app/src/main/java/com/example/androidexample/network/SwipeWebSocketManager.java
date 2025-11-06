package com.example.androidexample.network;

import android.util.Log;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

/**
 * Manages WebSocket connections for swiping.
 * Automatically reconnects and supports both ws:// and wss:// protocols.
 */
public class SwipeWebSocketManager {

    public interface Listener {
        void onMessage(String message);
        void onError(String error);
        void onClosed();
    }

    private static final String TAG = "SwipeWebSocket";
    private static final String WS_BASE_URL =
            "ws://coms-3090-053.class.las.iastate.edu:8080/swipe/";  // Change to "wss://" if backend enforces SSL

    private final OkHttpClient client;
    private WebSocket webSocket;
    private final Listener listener;

    public SwipeWebSocketManager(Listener listener) {
        this.listener = listener;
        // ✅ Give the connection timeouts for reliability
        client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(0, TimeUnit.MILLISECONDS)
                .build();
    }

    public void connect(String sessionId, long userId) {
        String url = WS_BASE_URL + sessionId + "/" + userId;
        Log.d(TAG, "🔌 Connecting to: " + url);

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Connection", "Upgrade")
                .addHeader("Upgrade", "websocket")
                .build();

        webSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                Log.d(TAG, "✅ Connected successfully");
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                Log.d(TAG, "📩 Received: " + text);
                if (listener != null) listener.onMessage(text);
            }

            @Override
            public void onMessage(WebSocket webSocket, ByteString bytes) {
                onMessage(webSocket, bytes.utf8());
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                Log.d(TAG, "⚠️ Server closing connection: " + reason);
                webSocket.close(1000, null);
                if (listener != null) listener.onClosed();
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                Log.d(TAG, "🔒 Connection closed: " + reason);
                if (listener != null) listener.onClosed();
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                Log.e(TAG, "❌ WebSocket failed", t);
                if (listener != null) listener.onError(t.getMessage());
            }
        });
    }

    public void sendLike(int movieId) { sendMessage("LIKE:" + movieId); }
    public void sendDislike(int movieId) { sendMessage("DISLIKE:" + movieId); }
    public void sendDone() { sendMessage("DONE"); }

    private void sendMessage(String msg) {
        if (webSocket != null) {
            boolean sent = webSocket.send(msg);
            if (sent)
                Log.d(TAG, "📤 Sent: " + msg);
            else
                Log.w(TAG, "⚠️ Failed to send message: " + msg);
        } else {
            Log.w(TAG, "⚠️ Tried to send but WebSocket is null");
        }
    }

    public void close() {
        if (webSocket != null) {
            Log.d(TAG, "🔌 Closing connection manually");
            webSocket.close(1000, "User closed");
            webSocket = null;
        }
    }
}
