package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class GroupCreateActivity extends AppCompatActivity implements WebSocketListener {

    private androidx.recyclerview.widget.RecyclerView rvFriends;
    private GroupSelectAdapter adapter;
    private Button startMatchBtn, joinGroupBtn, backBtn;

    private long currentUserId;
    private List<FriendRow> allFriends = new ArrayList<>();
    private List<Long> selectedFriendIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_create);

        rvFriends = findViewById(R.id.rvFriendsSelect);
        startMatchBtn = findViewById(R.id.start_match_btn);
        joinGroupBtn = findViewById(R.id.join_group_btn);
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
        joinGroupBtn.setOnClickListener(v -> showJoinGroupDialog());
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

    // for when users are selected and user wants to make a group
    private void startSession() {
        if (selectedFriendIds.isEmpty()) {
            Toast.makeText(this, "Select at least one friend!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!selectedFriendIds.contains(currentUserId)) {
            selectedFriendIds.add(currentUserId);
        }

        // Fetch all groups the current user is in
        String url = ApiConfig.GET_GROUPS_BY_USER + currentUserId;
        Log.d("startSession", "Api URL Called: " + url + " For user id: " + currentUserId);

        JsonArrayRequest getGroupsReq = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    long existingGroupId = findExistingGroup(response, selectedFriendIds);
                    if (existingGroupId != -1) {
                        // Use existing group
                        Toast.makeText(this, "Using existing group ID " + existingGroupId, Toast.LENGTH_SHORT).show();
                        openLobby(existingGroupId);
                    } else {
                        // Create a new group
                        createNewGroup(selectedFriendIds);
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to fetch existing groups", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(this).add(getGroupsReq);
    }

    private long findExistingGroup(JSONArray groupsArray, List<Long> selectedIds) {
        try {
            for (int i = 0; i < groupsArray.length(); i++) {
                JSONObject groupObj = groupsArray.getJSONObject(i);
                JSONArray usersArray = groupObj.getJSONArray("users");

                List<Long> groupMemberIds = new ArrayList<>();
                for (int j = 0; j < usersArray.length(); j++) {
                    JSONObject userObj = usersArray.getJSONObject(j);
                    groupMemberIds.add(userObj.getLong("id"));
                }

                // Compare lists
                if (groupMemberIds.size() == selectedIds.size()
                        && groupMemberIds.containsAll(selectedIds)
                        && selectedIds.containsAll(groupMemberIds)) {
                    return groupObj.getLong("id"); // Matching group found
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1; // No match
    }

    private void createNewGroup(List<Long> userIds) {
        JSONArray usersArray = new JSONArray();
        try {
            for (Long id : userIds) {
                JSONObject userObj = new JSONObject();
                userObj.put("id", id);
                usersArray.put(userObj);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error creating request body", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiConfig.CREATE_FRIEND;

        JsonObjectRequest createReq = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,
                resp -> {
                    long friendshipId = resp.optLong("id", -1);
                    Toast.makeText(this, "✅ New group created (ID " + friendshipId + ")", Toast.LENGTH_SHORT).show();
                    openLobby(friendshipId);
                },
                err -> {
                    err.printStackTrace();
                    Toast.makeText(this, "❌ Failed to create group", Toast.LENGTH_LONG).show();
                    if (err.networkResponse != null)
                        Log.e("CREATE_GROUP", "Error body: " + new String(err.networkResponse.data));
                }
        ) {
            @Override
            public byte[] getBody() {
                return usersArray.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=UTF-8";
            }
        };

        VolleySingleton.getInstance(this).add(createReq);
    }

    private void openLobby(long friendshipId) {
        ArrayList<Long> memberList = new ArrayList<>(selectedFriendIds);
        String username = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                .getString("USERNAME", "Unknown");

        String serverUrl = "ws://coms-3090-053.class.las.iastate.edu:8080/chat/"
                + friendshipId + "/" + username;

        WebSocketManager.getInstance().connectWebSocket(serverUrl);
        WebSocketManager.getInstance().setWebSocketListener(GroupCreateActivity.this);

        Intent intent = new Intent(GroupCreateActivity.this, LobbyActivity.class);
        intent.putExtra("groupMemberIds", memberList);
        intent.putExtra("friendshipId", friendshipId);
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

    /**
     * for joining a group with a group code
     */
    private void showJoinGroupDialog() {
        // Create an EditText input field inside an AlertDialog
        android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Enter Group ID");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setGravity(Gravity.CENTER);
        input.setHintTextColor(Color.parseColor("#9C27B0"));
        input.setTextColor(Color.BLACK);


        new android.app.AlertDialog.Builder(this)
                .setTitle("Join Group")
                .setMessage("Enter the group code:")
                .setView(input)
                .setPositiveButton("Join", (dialog, which) -> {
                    String groupIdStr = input.getText().toString().trim();
                    if (groupIdStr.isEmpty()) {
                        Toast.makeText(this, "Please enter a group code", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        long groupId = Long.parseLong(groupIdStr);
                        joinExistingGroup(groupId);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid group code", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void joinExistingGroup(long groupId) {
        long userId = Long.parseLong(
                getSharedPreferences("UserPrefs", MODE_PRIVATE)
                        .getString("USER_ID", "1")
        );
        String username = "User" + userId;

        // Connect WebSocket directly
        String serverUrl = "ws://coms-3090-053.class.las.iastate.edu:8080/chat/" + groupId + "/" + username;
        WebSocketManager.getInstance().connectWebSocket(serverUrl);
        WebSocketManager.getInstance().setWebSocketListener(GroupCreateActivity.this);

        // Go to the lobby
        Intent intent = new Intent(this, LobbyActivity.class);
        intent.putExtra("FRIENDSHIP_ID", groupId);
        startActivity(intent);
    }
}