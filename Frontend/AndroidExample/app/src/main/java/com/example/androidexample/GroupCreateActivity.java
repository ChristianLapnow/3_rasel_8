package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class GroupCreateActivity extends AppCompatActivity implements WebSocketListener {

    private androidx.recyclerview.widget.RecyclerView rvFriends;
    private GroupSelectAdapter adapter;
    private Button startMatchBtn, backBtn;

    private long currentUserId;
    private List<FriendRow> allFriends = new ArrayList<>();
    private List<Long> selectedFriendIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_create);

        rvFriends = findViewById(R.id.rvFriendsSelect);
        startMatchBtn = findViewById(R.id.start_match_btn);
        backBtn = findViewById(R.id.back_btn);

        rvFriends.setLayoutManager(new LinearLayoutManager(this));
        rvFriends.setHasFixedSize(true);

        adapter = new GroupSelectAdapter(this::toggleSelection);
        rvFriends.setAdapter(adapter);

        // Load current user ID
        currentUserId = Long.parseLong(
                getSharedPreferences("UserPrefs", MODE_PRIVATE)
                        .getString("USER_ID", "1")
        );

        fetchFriends();

        startMatchBtn.setOnClickListener(v -> startSession());
        backBtn.setOnClickListener(v -> finish());
    }

    /** Fetch friends using the new /api/users/friends/{id} endpoint */
    private void fetchFriends() {
        String url = ApiConfig.GET_FRIENDS_BY_USER + currentUserId;
        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                resp -> {
                    List<FriendRow> friends = parseFriendRows(resp, currentUserId);
                    adapter.setItems(friends);
                },
                err -> {
                    err.printStackTrace();
                    Toast.makeText(this, "Failed to load friends", Toast.LENGTH_SHORT).show();
                }
        );
        VolleySingleton.getInstance(this).add(req);
    }

    /** Parse flat array of user objects into FriendRow objects */
    private List<FriendRow> parseFriendRows(JSONArray arr, long me) {
        List<FriendRow> out = new ArrayList<>();
        if (arr == null) return out;

        for (int i = 0; i < arr.length(); i++) {
            try {
                JSONObject u = arr.getJSONObject(i);
                long uid = u.optLong("id", 0);
                if (uid == me) continue; // Skip yourself
                String name = u.optString("name", "");
                out.add(new FriendRow(0, uid, name)); // 0 placeholder for friendshipId
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        allFriends = out;
        return out;
    }

    private void toggleSelection(FriendRow friend) {
        if (selectedFriendIds.contains(friend.userId)) {
            selectedFriendIds.remove(friend.userId);
        } else {
            selectedFriendIds.add(friend.userId);
        }
    }

    private void startSession() {
        if (selectedFriendIds.isEmpty()) {
            Toast.makeText(this, "Select at least one friend!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!selectedFriendIds.contains(currentUserId)) {
            selectedFriendIds.add(currentUserId);
        }

        // Establish WebSocket connection and set listener
        String friendshipId = "0";
        String username = "temp name";
        String serverUrl = "ws://coms-3090-053.class.las.iastate.edu:8080/chat/" + friendshipId + "/" + username; // if not working try switching ws to wss
        WebSocketManager.getInstance().connectWebSocket(serverUrl);
        WebSocketManager.getInstance().setWebSocketListener(GroupCreateActivity.this);


        ArrayList<Long> memberList = new ArrayList<>(selectedFriendIds);
        android.util.Log.d("GroupCreate", "Starting LobbyActivity with members=" + memberList);

        Intent intent = new Intent(GroupCreateActivity.this, LobbyActivity.class);
        intent.putExtra("groupMemberIds", memberList);
        startActivity(intent);
    }

    // Web socket listener functions
    @Override
    public void onWebSocketOpen(org.java_websocket.handshake.ServerHandshake handshakedata) {
        runOnUiThread(() ->
                Toast.makeText(this, "WebSocket connected!", Toast.LENGTH_SHORT).show()
        );
    }
    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() ->
                Toast.makeText(this, "Received: " + message, Toast.LENGTH_SHORT).show()
        );
    }
    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        runOnUiThread(() ->
                Toast.makeText(this, "WebSocket closed: " + reason, Toast.LENGTH_SHORT).show()
        );
    }
    @Override
    public void onWebSocketError(Exception ex) {
        ex.printStackTrace();
        runOnUiThread(() ->
                Toast.makeText(this, "WebSocket error: " + ex.getMessage(), Toast.LENGTH_LONG).show()
        );
    }

}