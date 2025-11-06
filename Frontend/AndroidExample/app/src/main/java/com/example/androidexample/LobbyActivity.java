package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import org.java_websocket.handshake.ServerHandshake;

import java.util.ArrayList;

public class LobbyActivity extends AppCompatActivity implements WebSocketListener {

    private View usersView, chatView;
    private Button btnUsers, btnChat, startBtn, leaveBtn;
    private ImageButton sendBtn;
    private androidx.recyclerview.widget.RecyclerView chatRecycler;
    private EditText chatInput;
    private TextView groupCode;
    private ChatAdapter chatAdapter;

    private ArrayList<Long> groupMemberIds = new ArrayList<>();
    private long friendshipId;
    private String username;

    private static final String TAG = "LobbyActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lobby);

        // Debugging toast (delete later)
        Toast.makeText(this, "✅ Entered LobbyActivity", Toast.LENGTH_SHORT).show();

        // Initialize views
        btnUsers = findViewById(R.id.btn_users);
        btnChat = findViewById(R.id.btn_chat);
        startBtn = findViewById(R.id.start_btn);
        leaveBtn = findViewById(R.id.leave_btn);
        usersView = findViewById(R.id.users_view);
        chatView = findViewById(R.id.chat_view);
        groupCode = findViewById(R.id.lobby_group_code);

        // Inside chatView, RecyclerView and input box:
        chatRecycler = findViewById(R.id.chat_recycler);
        chatInput = findViewById(R.id.chat_input);
        sendBtn = findViewById(R.id.send_btn);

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

        // Load user info
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        username = prefs.getString("USERNAME", "Unknown");

        // Get friendship/group ID and members from Intent
        friendshipId = getIntent().getLongExtra("friendshipId", 0);
        groupMemberIds = (ArrayList<Long>) getIntent().getSerializableExtra("groupMemberIds");

        // set group code being displayed
        groupCode.setText("Group Code: " + friendshipId);

        if (friendshipId == 0) {
            Toast.makeText(this, "❌ Missing friendshipId", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Connect WebSocket
        String wsUrl = "ws://coms-3090-053.class.las.iastate.edu:8080/chat/" + friendshipId + "/" + username;
        WebSocketManager.getInstance().setWebSocketListener(this);
        WebSocketManager.getInstance().connectWebSocket(wsUrl);

        // Send button logic
        sendBtn.setOnClickListener(v -> {
            String text = chatInput.getText().toString().trim();
            if (!text.isEmpty()) {
                WebSocketManager.getInstance().sendMessage(text);
                chatInput.setText("");
            }
        });

        // Start button (only for host/admin)
        startBtn.setOnClickListener(v -> {
            Intent swipeIntent = new Intent(LobbyActivity.this, SwipeMoviesActivity.class);
            swipeIntent.putExtra("groupMemberIds", groupMemberIds);
            startActivity(swipeIntent);
        });

        // Leave button
        leaveBtn.setOnClickListener(v -> {
            WebSocketManager.getInstance().disconnectWebSocket();
            finish();
        });
    }

    // WebSocketListener methods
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