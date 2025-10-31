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

public class GroupCreateActivity extends AppCompatActivity {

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

        adapter = new GroupSelectAdapter(friend -> toggleSelection(friend));
        rvFriends.setAdapter(adapter);

        currentUserId = Long.parseLong(getSharedPreferences("UserPrefs", MODE_PRIVATE)
                .getString("USER_ID", "1"));

        fetchFriends();

        startMatchBtn.setOnClickListener(v -> startSession());
        backBtn.setOnClickListener(v -> finish());
    }

    private void fetchFriends() {
        String url = ApiConfig.GET_FRIENDS_BY_USER + currentUserId;
        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                resp -> adapter.setItems(parseFriendRows(resp, currentUserId)),
                err -> {
                    err.printStackTrace();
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
                JSONObject item = arr.getJSONObject(i);
                long friendshipId = item.optLong("id", item.optLong("friendshipId", 0));
                JSONArray users = item.optJSONArray("users");
                if (users == null) continue;

                for (int j = 0; j < users.length(); j++) {
                    JSONObject u = users.optJSONObject(j);
                    if (u == null) continue;
                    long uid = u.optLong("id");
                    if (uid != me) {
                        String name = u.optString("name", "");
                        out.add(new FriendRow(friendshipId, uid, name));
                    }
                }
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

        ArrayList<Long> memberList = new ArrayList<>(selectedFriendIds);
        android.util.Log.d("GroupCreate", "➡️ Starting LobbyActivity with members=" + memberList);

        Intent intent = new Intent(GroupCreateActivity.this, LobbyActivity.class);
        intent.putExtra("groupMemberIds", memberList);
        startActivity(intent);
        // ⚠️ DO NOT call finish() here
    }



}
