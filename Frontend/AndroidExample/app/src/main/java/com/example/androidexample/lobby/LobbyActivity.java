package com.example.androidexample.lobby;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.androidexample.R;
import com.example.androidexample.network.WebSocketListener;
import com.example.androidexample.network.WebSocketManager;
import com.example.androidexample.swiping.SwipeMoviesActivity;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import android.graphics.Typeface;
import android.graphics.Color;
import android.content.res.ColorStateList;

/**
 * FINAL LOBBY IMPLEMENTATION — MATCHES BACKEND LOBBY SPEC
 *
 * Handles:
 *  - Lobby WebSocket: /lobby/{lobbyId}/{username}
 *  - Chat WebSocket:  /chat/{lobbyId}/{username}
 *  - Ready/Unready system
 *  - Admin hierarchy
 *  - Start button enabled only for admin
 *  - Leave lobby
 *  - JSON messages:
 *      READY, UNREADY, START, LEAVE
 *  - JSON responses:
 *      LOBBY_STATE, START, ERROR
 */
public class LobbyActivity extends AppCompatActivity implements WebSocketListener {

    private static final String TAG = "LobbyActivity";

    // UI
    private View usersView, chatView;
    private Button btnUsers, btnChat;
    private Button startBtn, leaveBtn, readyBtn;
    private ImageButton sendBtn;
    private androidx.recyclerview.widget.RecyclerView chatRecycler;
    private EditText chatInput;
    private TextView groupCode;
    private ChatAdapter chatAdapter;

    // Lobby identity
    private long friendshipId;
    private String username;

    // Lobby state
    private final List<LobbyMemberUi> lobbyMembers = new ArrayList<>();
    private boolean isAdmin = false;
    private boolean isManager = false;
    private boolean isCurrentUserReady = false;

    // Separate chat WebSocket (plain-text chat)
    private WebSocketClient chatSocket;

    private static class LobbyMemberUi {
        String username;
        boolean ready;
        boolean admin;
        boolean manager;

        LobbyMemberUi(String username, boolean ready, boolean admin, boolean manager) {
            this.username = username;
            this.ready = ready;
            this.admin = admin;
            this.manager = manager;
        }
    }

    // --------------------------------------------------------------------
    // Lifecycle
    // --------------------------------------------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lobby);

        // Find views
        btnUsers   = findViewById(R.id.btn_users);
        btnChat    = findViewById(R.id.btn_chat);
        startBtn   = findViewById(R.id.start_btn);
        leaveBtn   = findViewById(R.id.leave_btn);
        readyBtn   = findViewById(R.id.ready_btn);
        usersView  = findViewById(R.id.users_view);
        chatView   = findViewById(R.id.chat_view);
        groupCode  = findViewById(R.id.lobby_group_code);

        chatRecycler = findViewById(R.id.chat_recycler);
        chatInput    = findViewById(R.id.chat_input);
        sendBtn      = findViewById(R.id.send_btn);

        chatAdapter = new ChatAdapter();
        chatRecycler.setLayoutManager(new LinearLayoutManager(this));
        chatRecycler.setAdapter(chatAdapter);

        // Default to Users tab on open
        selectUsersTab();

        // Toggle views
        btnUsers.setOnClickListener(v -> selectUsersTab());
        btnChat.setOnClickListener(v -> selectChatTab());


        // Load user + lobby info
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        username = prefs.getString("USERNAME", "Unknown");
        friendshipId = getIntent().getLongExtra("friendshipId", 0);

        if (friendshipId == 0) {
            Toast.makeText(this, "❌ Missing friendshipId", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        final String lobbyId = String.valueOf(friendshipId);
        groupCode.setText("Group Code: " + lobbyId);

        // ---------------- Lobby WebSocket (state, ready/start/leave) ----------------
        String wsUrl = "ws://coms-3090-053.class.las.iastate.edu:8080/lobby/"
                + Uri.encode(lobbyId) + "/" + Uri.encode(username);

        Log.d(TAG, "Connecting to Lobby WebSocket: " + wsUrl);

        WebSocketManager socketManager = WebSocketManager.getInstance();
        // Close any previous primary socket (from other screens)
        socketManager.disconnectWebSocket();
        socketManager.setWebSocketListener(this);
        socketManager.connectWebSocket(wsUrl);

        // ---------------- Chat WebSocket (plain-text chat) ----------------
        String chatUrl = "ws://coms-3090-053.class.las.iastate.edu:8080/chat/"
                + friendshipId + "/" + username;
        Log.d(TAG, "Connecting to Chat WebSocket: " + chatUrl);

        chatSocket = new WebSocketClient(URI.create(chatUrl)) {
            @Override
            public void onOpen(ServerHandshake handshakedata) {
                Log.d(TAG, "Chat WebSocket opened");
                runOnUiThread(() -> chatAdapter.addMessage("✅ Connected to chat"));
            }

            @Override
            public void onMessage(String message) {
                Log.d(TAG, "Chat message: " + message);
                runOnUiThread(() -> {
                    chatAdapter.addMessage(message);
                    chatRecycler.scrollToPosition(chatAdapter.getItemCount() - 1);
                });
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                Log.d(TAG, "Chat WebSocket closed. code=" + code + ", reason=" + reason + ", remote=" + remote);
                runOnUiThread(() ->
                        chatAdapter.addMessage("❌ Chat disconnected (code " + code + "): " + reason));
                chatSocket = null;
            }

            @Override
            public void onError(Exception ex) {
                Log.e(TAG, "Chat WebSocket error", ex);
                runOnUiThread(() ->
                        chatAdapter.addMessage("⚠️ Chat error: " + ex.getMessage()));
            }
        };

        chatSocket.connect();

        // Ready button
        readyBtn.setOnClickListener(v -> {
            if (isCurrentUserReady) {
                sendUnready();
            } else {
                sendReady();
            }
        });

        // Start button — only admin
        startBtn.setOnClickListener(v -> {
            if (!isAdmin) {
                Toast.makeText(this, "Only the admin can start", Toast.LENGTH_SHORT).show();
                return;
            }
            sendStart();
        });

        // Leave button (user explicitly leaves lobby)
        leaveBtn.setOnClickListener(v -> {
            sendLeave();

            // User is done with lobby entirely -> close primary WS
            WebSocketManager.getInstance().disconnectWebSocket();
            WebSocketManager.getInstance().removeWebSocketListener();

            if (chatSocket != null) {
                try {
                    chatSocket.close();
                } catch (Exception ignored) { }
                chatSocket = null;
            }

            finish();
        });

        // Chat send
        sendBtn.setOnClickListener(v -> {
            String t = chatInput.getText().toString().trim();
            if (t.isEmpty()) return;

            // Slash command: /clear chat
            if (isClearChatCommand(t)) {
                handleClearChatCommand();
                chatInput.setText("");
                return; // do NOT send this text to the server
            }

            if (chatSocket != null && chatSocket.isOpen()) {
                chatSocket.send(t);
                chatInput.setText("");
            } else {
                Toast.makeText(this, "Chat not connected", Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // SwipeMoviesActivity owns the primary WebSocket once we navigate away.

        // Just clean up chat socket
        if (chatSocket != null) {
            try {
                chatSocket.close();
            } catch (Exception ignored) { }
            chatSocket = null;
        }
    }

    // --------------------------------------------------------------------
    // Sending commands (lobby WebSocket)
    // --------------------------------------------------------------------
    private void sendLobbyCommand(String type) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("type", type);

            String payload = obj.toString();

            Log.d(TAG, "SEND: " + payload);
            //chatAdapter.addMessage("➡️ SEND: " + payload);

            WebSocketManager.getInstance().sendMessage(payload);

        } catch (JSONException e) {
            Log.e(TAG, "JSON error", e);
        }
    }

    private void sendReady()   { sendLobbyCommand("READY"); }
    private void sendUnready() { sendLobbyCommand("UNREADY"); }
    private void sendStart()   { sendLobbyCommand("START"); }
    private void sendLeave()   { sendLobbyCommand("LEAVE"); }

    // --------------------------------------------------------------------
    // WebSocketListener callbacks (lobby WebSocket)
    // --------------------------------------------------------------------
    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        //chatAdapter.addMessage("✅ Connected to lobby");
    }

    @Override
    public void onWebSocketMessage(String message) {
        Log.d(TAG, "RECV: " + message);

        try {
            JSONObject msg = new JSONObject(message);
            String type = msg.optString("type");

            switch (type) {
                case "LOBBY_STATE":
                    handleLobbyState(msg);
                    break;

                case "START": {
                    String sid = msg.optString("swipeSessionId", null);
                    Log.d(TAG, "START from backend, swipeSessionId=" + sid);
                    goToSwipeScreen(sid);
                    break;
                }

                case "ERROR":
                    Toast.makeText(this, msg.optString("error"), Toast.LENGTH_LONG).show();
                    break;
            }
        } catch (Exception e) {
            Log.e(TAG, "JSON parse failure", e);
        }
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        chatAdapter.addMessage("❌ Disconnected: " + reason);
    }

    @Override
    public void onWebSocketError(Exception ex) {
        chatAdapter.addMessage("⚠️ Error: " + ex.getMessage());
    }

    // --------------------------------------------------------------------
    // LobbyState
    // --------------------------------------------------------------------
    private void handleLobbyState(JSONObject msg) {
        try {
            String swipeSessionId = msg.optString("swipeSessionId", null);
            if (swipeSessionId != null
                    && !swipeSessionId.isEmpty()
                    && !"null".equalsIgnoreCase(swipeSessionId)) {
                Log.d(TAG, "LOBBY_STATE shows active swipeSessionId=" + swipeSessionId + " -> going to swipe");
                goToSwipeScreen(swipeSessionId);
                return;
            }

            JSONArray arr = msg.getJSONArray("members");

            lobbyMembers.clear();
            isAdmin = false;
            isManager = false;
            isCurrentUserReady = false;

            for (int i = 0; i < arr.length(); i++) {
                JSONObject m = arr.getJSONObject(i);
                String uname = m.optString("username");
                boolean ready = m.optBoolean("ready");
                boolean admin = m.optBoolean("admin");
                boolean manager = m.optBoolean("manager");

                lobbyMembers.add(new LobbyMemberUi(uname, ready, admin, manager));

                if (uname.equals(username)) {
                    isAdmin = admin;
                    isManager = manager;
                    isCurrentUserReady = ready;
                }
            }

            updateActiveUserList();

            // Update button states + color
            updateReadyButtonStyle();

            startBtn.setEnabled(isAdmin);
            startBtn.setAlpha(isAdmin ? 1f : 0.5f);

        } catch (JSONException e) {
            Log.e(TAG, "Failed to parse LOBBY_STATE", e);
        }
    }

    private void updateActiveUserList() {
        LinearLayout usersList = findViewById(R.id.users_list);
        usersList.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);

        for (LobbyMemberUi m : lobbyMembers) {
            View row = inflater.inflate(R.layout.item_lobby_user, usersList, false);

            TextView nameView = row.findViewById(R.id.user_name);
            TextView iconView = row.findViewById(R.id.user_icon);

            String label = m.username;
            if (m.admin) {
                label += " (Admin)";
            } else if (m.manager) {
                label += " (Manager)";
            }
            label += m.ready ? " ✓" : " ✗";

            nameView.setText(label);
            iconView.setText(m.username.substring(0, 1).toUpperCase());

            usersList.addView(row);
        }
    }

    // --------------------------------------------------------------------
    // Navigation to swipe screen
    // --------------------------------------------------------------------
    private void goToSwipeScreen(String swipeSessionId) {
        if (swipeSessionId == null
                || swipeSessionId.isEmpty()
                || "null".equalsIgnoreCase(swipeSessionId)) {
            Log.w(TAG, "goToSwipeScreen called with NO valid swipeSessionId; proceeding using friendshipId only.");
            swipeSessionId = null;
        } else {
            Log.d(TAG, "goToSwipeScreen with lobby-provided swipeSessionId=" + swipeSessionId);
        }

        // Close lobby socket (primary WS currently points at /lobby/...)
        WebSocketManager.getInstance().disconnectWebSocket();
        WebSocketManager.getInstance().removeWebSocketListener();

        // Close chat socket as well
        if (chatSocket != null) {
            try {
                chatSocket.close();
            } catch (Exception ignored) { }
            chatSocket = null;
        }

        Intent intent = new Intent(this, SwipeMoviesActivity.class);
        intent.putExtra("SWIPE_SESSION_ID", swipeSessionId); // for logging only
        intent.putExtra("friendshipId", friendshipId);       // REAL driver for /swipe/start/{friendshipId}
        startActivity(intent);

        // Don’t keep lobby in the back stack
        finish();
    }

    // Methods to help with switching lobby tabs
    private void selectUsersTab() {
        usersView.setVisibility(View.VISIBLE);
        chatView.setVisibility(View.GONE);
        styleSelectedTab(btnUsers, btnChat);
    }

    private void selectChatTab() {
        usersView.setVisibility(View.GONE);
        chatView.setVisibility(View.VISIBLE);
        styleSelectedTab(btnChat, btnUsers);
    }

    private void styleSelectedTab(Button selected, Button other) {
        // Selected tab
        selected.setAlpha(1f);
        selected.setTypeface(Typeface.DEFAULT_BOLD);

        // Unselected tab
        other.setAlpha(0.6f);
        other.setTypeface(Typeface.DEFAULT);
    }

    // Readying up will make the button purple
    private void updateReadyButtonStyle() {
        if (isCurrentUserReady) {
            // User is READY -> purple button, white text, label "Unready"
            readyBtn.setText("Unready");
            readyBtn.setBackgroundTintList(
                    ColorStateList.valueOf(Color.parseColor("#5D1AD1")));
            readyBtn.setTextColor(Color.WHITE);
        } else {
            // User NOT ready -> grey button, black text, label "Ready"
            readyBtn.setText("Ready");
            readyBtn.setBackgroundTintList(
                    ColorStateList.valueOf(Color.parseColor("#E0E0E0")));
            readyBtn.setTextColor(Color.BLACK);
        }
    }
    // --------------------------------------------------------------------
// Chat commands (/clear chat)
// --------------------------------------------------------------------
    private boolean isClearChatCommand(String text) {
        if (text == null) return false;
        String trimmed = text.trim();
        return trimmed.equalsIgnoreCase("/clear chat")
                || trimmed.equalsIgnoreCase("/clearchat")
                || trimmed.equalsIgnoreCase("/clear");
    }

    private boolean canCurrentUserModerateChat() {
        // Right now this is effectively "admin-only"
        // Once backend sets 'manager', they'll also be allowed.
        return isAdmin || isManager;
    }

    private void clearChatLocally() {
        if (chatAdapter != null) {
            chatAdapter.clearMessages();
            chatAdapter.addMessage("🧹 Chat cleared (local only).");
        }
    }

    private void handleClearChatCommand() {
        if (!canCurrentUserModerateChat()) {
            Toast.makeText(this, "Only admins or managers can clear the chat.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Clear chat?")
                .setMessage("This will clear your view of the chat history on this device.")
                .setPositiveButton("Clear", (dialog, which) -> clearChatLocally())
                .setNegativeButton("Cancel", null)
                .show();
    }

}
