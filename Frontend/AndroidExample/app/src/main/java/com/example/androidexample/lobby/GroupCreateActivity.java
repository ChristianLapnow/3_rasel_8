package com.example.androidexample.lobby;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.R;
import com.example.androidexample.friends.FriendRow;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.network.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class GroupCreateActivity extends AppCompatActivity {

    private static final String TAG = "GroupCreate";

    private androidx.recyclerview.widget.RecyclerView rvFriends;
    private GroupSelectAdapter adapter;
    private Button startMatchBtn, joinGroupBtn, backBtn;

    private long currentUserId;
    private List<FriendRow> allFriends = new ArrayList<>();
    private final List<Long> selectedFriendIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_create);

        Log.d(TAG, "onCreate called");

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
        Log.d(TAG, "Loaded currentUserId = " + currentUserId);

        fetchFriends();

        startMatchBtn.setOnClickListener(v -> {
            Log.d(TAG, "Start Group Match button clicked");
            Toast.makeText(this, "Start group match clicked", Toast.LENGTH_SHORT).show();
            startSession();
        });

        joinGroupBtn.setOnClickListener(v -> {
            Log.d(TAG, "Join Existing Group button clicked");
            Toast.makeText(this, "Join existing group clicked", Toast.LENGTH_SHORT).show();
            showJoinGroupDialog();
        });

        backBtn.setOnClickListener(v -> {
            Log.d(TAG, "Back button clicked");
            finish();
        });
    }

    /** Fetch friends using /api/users/friends/{id} */
    private void fetchFriends() {
        String url = ApiConfig.GET_FRIENDS_BY_USER + currentUserId;
        Log.d(TAG, "fetchFriends -> " + url);

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                resp -> {
                    Log.d(TAG, "fetchFriends success, length=" + resp.length());
                    List<FriendRow> friends = parseFriendRows(resp, currentUserId);
                    Log.d(TAG, "Parsed " + friends.size() + " friends");
                    adapter.setItems(friends);

                    if (friends.isEmpty()) {
                        Toast.makeText(this,
                                "No friends found. You must add friends first.",
                                Toast.LENGTH_LONG).show();
                    }
                },
                err -> {
                    Log.e(TAG, "fetchFriends error", err);
                    if (err.networkResponse != null) {
                        Log.e(TAG, "Code: " + err.networkResponse.statusCode);
                        Log.e(TAG, "Body: " + new String(err.networkResponse.data));
                    } else {
                        Log.e(TAG, "No network response (server unreachable)");
                    }
                    Toast.makeText(this, "Failed to load friends", Toast.LENGTH_SHORT).show();
                }
        );
        VolleySingleton.getInstance(this).add(req);
    }

    private List<FriendRow> parseFriendRows(JSONArray arr, long me) {
        List<FriendRow> out = new ArrayList<>();
        if (arr == null) return out;

        for (int i = 0; i < arr.length(); i++) {
            try {
                JSONObject u = arr.getJSONObject(i);
                long uid = u.optLong("id", 0);
                if (uid == me) continue; // Skip yourself
                String name = u.optString("name", "");
                out.add(new FriendRow(0, uid, name));
            } catch (Exception e) {
                Log.e(TAG, "parseFriendRows error", e);
            }
        }
        allFriends = out;
        return out;
    }

    private void toggleSelection(FriendRow friend) {
        if (selectedFriendIds.contains(friend.userId)) {
            Log.d(TAG, "Unselecting friend id=" + friend.userId);
            selectedFriendIds.remove(friend.userId);
        } else {
            Log.d(TAG, "Selecting friend id=" + friend.userId);
            selectedFriendIds.add(friend.userId);
        }
        Log.d(TAG, "Currently selected IDs: " + selectedFriendIds);
    }

    /** Starts or reuses a group session */
    private void startSession() {
        if (selectedFriendIds.isEmpty()) {
            Log.d(TAG, "startSession: no friends selected");
            Toast.makeText(this, "Select at least one friend!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!selectedFriendIds.contains(currentUserId)) {
            selectedFriendIds.add(currentUserId);
        }
        Log.d(TAG, "startSession with IDs: " + selectedFriendIds);

        // Use the all-friendships endpoint
        String url = ApiConfig.GET_ALL_FRIENDSHIPS + currentUserId;
        Log.d(TAG, "Fetching all friendships from: " + url);

        JsonArrayRequest getGroupsReq = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        Log.d("FETCH_GROUPS", "Response length: " + response.length());
                        Log.d("FETCH_GROUPS", "Raw JSON: " + response.toString(2));
                    } catch (Exception e) {
                        Log.e("FETCH_GROUPS", "Error logging response", e);
                    }

                    long existingGroupId = findExistingGroup(response, selectedFriendIds);
                    if (existingGroupId != -1) {
                        Toast.makeText(this,
                                "Using existing group ID " + existingGroupId,
                                Toast.LENGTH_SHORT).show();
                        openLobby(existingGroupId);
                    } else {
                        Toast.makeText(this,
                                "No existing group found — creating new one",
                                Toast.LENGTH_SHORT).show();
                        createNewGroup(selectedFriendIds);
                    }
                },
                error -> {
                    Log.e("FETCH_GROUPS", "Error fetching groups", error);
                    if (error.networkResponse != null) {
                        Log.e("FETCH_GROUPS", "Code: " + error.networkResponse.statusCode);
                        Log.e("FETCH_GROUPS", "Body: " + new String(error.networkResponse.data));
                    } else {
                        Log.e("FETCH_GROUPS", "No network response (server unreachable)");
                    }
                    Toast.makeText(this,
                            "Failed to fetch existing groups",
                            Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(this).add(getGroupsReq);
    }

    /** Find if a group with the same members already exists (client-side filter for groups only) */
    private long findExistingGroup(JSONArray groupsArray, List<Long> selectedIds) {
        try {
            for (int i = 0; i < groupsArray.length(); i++) {
                JSONObject groupObj = groupsArray.getJSONObject(i);
                long groupId = groupObj.optLong("id", -1);
                JSONArray usersArray = groupObj.optJSONArray("users");

                if (usersArray == null || usersArray.length() < selectedIds.size()) continue;

                List<Long> groupMemberIds = new ArrayList<>();
                for (int j = 0; j < usersArray.length(); j++) {
                    JSONObject userObj = usersArray.getJSONObject(j);
                    groupMemberIds.add(userObj.optLong("id"));
                }

                Log.d("GROUP_CHECK", "Group ID " + groupId + " has members: " + groupMemberIds);
                Log.d("GROUP_CHECK", "Selected IDs: " + selectedIds);

                if (groupMemberIds.size() == selectedIds.size()
                        && groupMemberIds.containsAll(selectedIds)
                        && selectedIds.containsAll(groupMemberIds)) {
                    Log.d("GROUP_CHECK", "✅ Match found for group " + groupId);
                    return groupId;
                }
            }
        } catch (Exception e) {
            Log.e("GROUP_CHECK", "Error parsing groups: " + e.getMessage(), e);
        }

        Log.d("GROUP_CHECK", "❌ No matching group found");
        return -1;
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
            Log.e(TAG, "Error building usersArray", e);
            Toast.makeText(this, "Error creating request body", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiConfig.CREATE_FRIEND;
        Log.d(TAG, "createNewGroup -> " + url + ", body=" + usersArray);

        JsonObjectRequest createReq = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,
                resp -> {
                    long friendshipId = resp.optLong("id", -1);
                    Log.d("CREATE_GROUP", "Success, new group id=" + friendshipId
                            + " response=" + resp.toString());
                    Toast.makeText(this,
                            "New group created (ID " + friendshipId + ")",
                            Toast.LENGTH_SHORT).show();
                    openLobby(friendshipId);
                },
                err -> {
                    Log.e("CREATE_GROUP", "Failed to create group", err);
                    Toast.makeText(this,
                            "Failed to create group",
                            Toast.LENGTH_LONG).show();
                    if (err.networkResponse != null) {
                        Log.e("CREATE_GROUP", "Body: " + new String(err.networkResponse.data));
                    }
                }
        ) {
            @Override
            public byte[] getBody() {
                return usersArray.toString()
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8);
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=UTF-8";
            }
        };

        VolleySingleton.getInstance(this).add(createReq);
    }

    /** Opens lobby screen */
    private void openLobby(long friendshipId) {
        ArrayList<Long> memberList = new ArrayList<>(selectedFriendIds);
        Log.d(TAG, "Opening LobbyActivity with friendshipId=" + friendshipId
                + " members=" + memberList);

        Intent intent = new Intent(GroupCreateActivity.this, LobbyActivity.class);
        intent.putExtra("groupMemberIds", memberList);
        intent.putExtra("friendshipId", friendshipId);

        // Give backend time to initialize the Chat object before connecting
        new Handler().postDelayed(() -> startActivity(intent), 800);
    }

    /** Join existing group by code */
    private void showJoinGroupDialog() {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Enter Group Code");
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
                    Log.d(TAG, "Join dialog -> entered code: " + groupIdStr);

                    if (groupIdStr.isEmpty()) {
                        Toast.makeText(this,
                                "Please enter a group code",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        long groupId = Long.parseLong(groupIdStr);
                        joinExistingGroup(groupId);
                    } catch (NumberFormatException e) {
                        Log.e(TAG, "Invalid group code: " + groupIdStr, e);
                        Toast.makeText(this,
                                "Invalid group code",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (d, w) -> {
                    Log.d(TAG, "Join dialog cancelled");
                })
                .show();
    }

    private void joinExistingGroup(long groupId) {
        Log.d(TAG, "joinExistingGroup -> " + groupId);
        Intent intent = new Intent(this, LobbyActivity.class);
        intent.putExtra("friendshipId", groupId);
        startActivity(intent);
    }
}
