package com.example.androidexample.lobby;

import androidx.appcompat.app.AppCompatActivity;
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

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * FINAL LOBBY IMPLEMENTATION — MATCHES BACKEND LOBBY SPEC
 *
 * Handles:
 *  - Connecting to /lobby/{lobbyId}/{username}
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
    private boolean isCurrentUserReady = false;

    private static class LobbyMemberUi {
        String username;
        boolean ready;
        boolean admin;

        LobbyMemberUi(String username, boolean ready, boolean admin) {
            this.username = username;
            this.ready = ready;
            this.admin = admin;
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
        readyBtn   = findViewById(R.id.ready_btn); // ✅ FIX: separate Ready button
        usersView  = findViewById(R.id.users_view);
        chatView   = findViewById(R.id.chat_view);
        groupCode  = findViewById(R.id.lobby_group_code);

        chatRecycler = findViewById(R.id.chat_recycler);
        chatInput    = findViewById(R.id.chat_input);
        sendBtn      = findViewById(R.id.send_btn);

        chatAdapter = new ChatAdapter();
        chatRecycler.setLayoutManager(new LinearLayoutManager(this));
        chatRecycler.setAdapter(chatAdapter);

        // Toggle views
        btnUsers.setOnClickListener(v -> {
            usersView.setVisibility(View.VISIBLE);
            chatView.setVisibility(View.GONE);
        });
        btnChat.setOnClickListener(v -> {
            usersView.setVisibility(View.GONE);
            chatView.setVisibility(View.VISIBLE);
        });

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

        // Connect to WebSocket
        String wsUrl = "ws://coms-3090-053.class.las.iastate.edu:8080/lobby/"
                + Uri.encode(lobbyId) + "/" + Uri.encode(username);

        Log.d(TAG, "Connecting to Lobby WebSocket: " + wsUrl);
        chatAdapter.addMessage("Connecting to lobby: " + wsUrl);

        WebSocketManager socketManager = WebSocketManager.getInstance();
        socketManager.disconnectWebSocket();
        socketManager.setWebSocketListener(this);
        socketManager.connectWebSocket(wsUrl);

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

        // Leave button
        leaveBtn.setOnClickListener(v -> {
            sendLeave();
            WebSocketManager.getInstance().disconnectWebSocket();
            WebSocketManager.getInstance().removeWebSocketListener();
            finish();
        });

        // Chat debug send (local only)
        sendBtn.setOnClickListener(v -> {
            String t = chatInput.getText().toString().trim();
            if (!t.isEmpty()) {
                chatAdapter.addMessage("⚠️ Debug message: " + t);
                chatInput.setText("");
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        WebSocketManager.getInstance().disconnectWebSocket();
        WebSocketManager.getInstance().removeWebSocketListener();
    }

    // --------------------------------------------------------------------
    // Sending commands
    // --------------------------------------------------------------------
    private void sendLobbyCommand(String type) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("type", type);

            String payload = obj.toString();

            Log.d(TAG, "SEND: " + payload);
            chatAdapter.addMessage("➡️ SEND: " + payload);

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
    // WebSocketListener callbacks
    // --------------------------------------------------------------------
    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        chatAdapter.addMessage("✅ Connected to lobby");
    }

    @Override
    public void onWebSocketMessage(String message) {
        Log.d(TAG, "RECV: " + message);
        chatAdapter.addMessage("⬅️ RECV: " + message);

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
            // If backend already put a swipeSessionId in state, auto-go to swipe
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
            isCurrentUserReady = false;

            for (int i = 0; i < arr.length(); i++) {
                JSONObject m = arr.getJSONObject(i);
                String uname = m.optString("username");
                boolean ready = m.optBoolean("ready");
                boolean admin = m.optBoolean("admin");

                lobbyMembers.add(new LobbyMemberUi(uname, ready, admin));

                if (uname.equals(username)) {
                    isAdmin = admin;
                    isCurrentUserReady = ready;
                }
            }

            updateActiveUserList();

            // Update button states
            readyBtn.setText(isCurrentUserReady ? "Unready" : "Ready");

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
            if (m.admin) label += " (Admin)";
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
            Toast.makeText(this, "Missing swipe session id from server", Toast.LENGTH_SHORT).show();
            return;
        }

        // Close lobby socket
        WebSocketManager.getInstance().disconnectWebSocket();
        WebSocketManager.getInstance().removeWebSocketListener();

        Intent intent = new Intent(this, SwipeMoviesActivity.class);
        intent.putExtra("SWIPE_SESSION_ID", swipeSessionId);
        intent.putExtra("friendshipId", friendshipId);
        startActivity(intent);

        // Optional: don't come back to lobby on back press
        finish();
    }
}
