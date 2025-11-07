package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class LobbyActivity extends AppCompatActivity implements WebSocketListener {

    private View usersView, chatView;
    private Button btnUsers, btnChat, startBtn, leaveBtn;
    private ImageButton sendBtn;
    private androidx.recyclerview.widget.RecyclerView chatRecycler;
    private EditText chatInput;
    private TextView groupCode;
    private ChatAdapter chatAdapter;

    private long friendshipId;
    private String username;
    private final Set<String> activeUsers = new HashSet<>();

    private static final String TAG = "LobbyActivity";
    private final Handler handler = new Handler();
    private Runnable refreshTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lobby);

        btnUsers = findViewById(R.id.btn_users);
        btnChat = findViewById(R.id.btn_chat);
        startBtn = findViewById(R.id.start_btn);
        leaveBtn = findViewById(R.id.leave_btn);
        usersView = findViewById(R.id.users_view);
        chatView = findViewById(R.id.chat_view);
        groupCode = findViewById(R.id.lobby_group_code);

        chatRecycler = findViewById(R.id.chat_recycler);
        chatInput = findViewById(R.id.chat_input);
        sendBtn = findViewById(R.id.send_btn);

        chatAdapter = new ChatAdapter();
        chatRecycler.setLayoutManager(new LinearLayoutManager(this));
        chatRecycler.setAdapter(chatAdapter);

        // Toggle buttons
        btnUsers.setOnClickListener(v -> {
            usersView.setVisibility(View.VISIBLE);
            chatView.setVisibility(View.GONE);
        });
        btnChat.setOnClickListener(v -> {
            usersView.setVisibility(View.GONE);
            chatView.setVisibility(View.VISIBLE);
        });

        // Load user info
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        username = prefs.getString("USERNAME", "Unknown");
        friendshipId = getIntent().getLongExtra("friendshipId", 0);
        Log.d(TAG, "Username: " + username);
        Log.d(TAG, "FriendshipId: " + friendshipId);

        if (friendshipId == 0) {
            Toast.makeText(this, "❌ Missing friendshipId", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        groupCode.setText("Group Code: " + friendshipId);

        // Load initial members and start periodic updates
        loadGroupUsers(friendshipId);

        // Connect to WebSocket (for chat only)
        String wsUrl = "ws://coms-3090-053.class.las.iastate.edu:8080/chat/" + friendshipId + "/" + username;
        Log.d(TAG, "Connecting websocket for user: " + username);
        Log.d(TAG, "Connecting to: " + wsUrl);


        WebSocketManager socketManager = WebSocketManager.getInstance();
        socketManager.disconnectWebSocket(); // force any previous websocket to close before reconnecting
        socketManager.setWebSocketListener(this);
        socketManager.connectWebSocket(wsUrl);


        sendBtn.setOnClickListener(v -> {
            String text = chatInput.getText().toString().trim();
            if (!text.isEmpty()) {
                socketManager.sendMessage(text);
                chatInput.setText("");
            }
        });

        startBtn.setOnClickListener(v -> {
            Intent swipeIntent = new Intent(LobbyActivity.this, SwipeMoviesActivity.class);
            startActivity(swipeIntent);
        });

        leaveBtn.setOnClickListener(v -> {
            WebSocketManager.getInstance().disconnectWebSocket();
            finish();
        });
    }

    /** Load all members of this group from backend */
    private void loadGroupUsers(long friendshipId) {
        long currentUserId = Long.parseLong(
                getSharedPreferences("UserPrefs", MODE_PRIVATE)
                        .getString("USER_ID", "1")
        );

        String url = ApiConfig.GET_ALL_FRIENDSHIPS + currentUserId;
        Log.d("LobbyUsers", "Fetching friendships from: " + url);

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject friendship = response.getJSONObject(i);
                            if (friendship.optLong("id") == friendshipId) {
                                JSONArray usersArray = friendship.getJSONArray("users");

                                activeUsers.clear();
                                for (int j = 0; j < usersArray.length(); j++) {
                                    String name = usersArray.getJSONObject(j).optString("name", "Unknown");
                                    activeUsers.add(name);
                                }

                                updateActiveUserList();
                                Log.d("LobbyUsers", "Users refreshed: " + activeUsers);
                                return;
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing group users.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to load group users", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(this).add(req);
    }

    /** Refreshes the user list in the lobby */
    private void updateActiveUserList() {
        LinearLayout usersList = findViewById(R.id.users_list);
        usersList.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);
        for (String name : activeUsers) {
            View userView = inflater.inflate(R.layout.item_lobby_user, usersList, false);
            TextView nameView = userView.findViewById(R.id.user_name);
            TextView iconView = userView.findViewById(R.id.user_icon);

            nameView.setText(name);
            iconView.setText(name.substring(0, 1).toUpperCase());
            usersList.addView(userView);
        }
    }

    // ---------------- WebSocket callbacks ----------------
    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        runOnUiThread(() -> chatAdapter.addMessage("✅ Connected to chat"));
    }

    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> {
            chatAdapter.addMessage(message);
            chatRecycler.scrollToPosition(chatAdapter.getItemCount() - 1);
        });
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        runOnUiThread(() -> chatAdapter.addMessage("❌ Disconnected: " + reason));
    }

    @Override
    public void onWebSocketError(Exception ex) {
        Log.e(TAG, "WebSocket Error", ex);
        runOnUiThread(() -> chatAdapter.addMessage("⚠️ Error: " + ex.getMessage()));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        WebSocketManager.getInstance().disconnectWebSocket();
        WebSocketManager.getInstance().removeWebSocketListener();
    }
}