package com.example.androidexample.friends;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.R;
import com.example.androidexample.network.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class FriendsList extends AppCompatActivity {

    private static final String TAG = "FriendsList";
    private androidx.recyclerview.widget.RecyclerView rvFriends;
    private FriendsListAdapter adapter;
    private long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.friends_list);

        rvFriends = findViewById(R.id.rvFriends);
        Button backButton = findViewById(R.id.back_btn);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userIdStr = prefs.getString("USER_ID", null);
        currentUserId = Long.parseLong(userIdStr);

        rvFriends.setLayoutManager(new LinearLayoutManager(this));
        rvFriends.setHasFixedSize(true);
        adapter = new FriendsListAdapter(this::deleteFriend);
        rvFriends.setAdapter(adapter);

        fetchFriends();

        backButton.setOnClickListener(v -> finish());
    }

    private void fetchFriends() {
        String url = ApiConfig.GET_FRIENDS_BY_USER + currentUserId;

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                resp -> adapter.setItems(parseFriendRows(resp, currentUserId)),
                err  -> Log.e(TAG, "friends GET error: " +
                        (err.getMessage() == null ? "" : err.getMessage()), err)
        );

        VolleySingleton.getInstance(this).add(req);
    }

    // Build rows with friendshipId + other user's name/id + avatarUrl
    private List<FriendRow> parseFriendRows(JSONArray arr, long me) {
        List<FriendRow> out = new ArrayList<>();
        if (arr == null) return out;

        for (int i = 0; i < arr.length(); i++) {
            try {
                JSONObject u = arr.getJSONObject(i);

                long uid = u.optLong("id", 0);
                if (uid == me) continue; // skip yourself

                String name = u.optString("name", "");

                // IMPORTANT: backend field name is "avatarUrl"
                // no default here – we want exactly what's stored
                String avatar = u.optString("avatarUrl", null);

                long friendshipId = u.optLong("friendshipId", 0);

                Log.d(TAG, "Friend parsed JSON = " + u.toString());
                Log.d(TAG, "Friend parsed -> id=" + uid +
                        ", name=" + name +
                        ", avatar=" + avatar);

                out.add(new FriendRow(friendshipId, uid, name, avatar));

            } catch (Exception e) {
                Log.e(TAG, "parseFriendRows error idx=" + i + " " + e.getMessage(), e);
            }
        }

        return out;
    }

    /** DELETE /api/friends/delete/{friendshipId} */
    private void deleteFriend(FriendRow row, int position) {
        long friendshipId = row.friendshipId;
        long friendUserId = row.userId;

        Log.d(TAG, "Requesting delete -> friendshipId=" + friendshipId +
                ", friendUserId=" + friendUserId + ", me=" + currentUserId);

        String url = ApiConfig.DELETE_FRIEND + friendshipId;
        tryDelete(row, position, url);
    }

    private void tryDelete(FriendRow row, int position, String url) {
        Log.d(TAG, "Trying DELETE: " + url);

        com.android.volley.toolbox.StringRequest del =
                new com.android.volley.toolbox.StringRequest(
                        com.android.volley.Request.Method.DELETE,
                        url,
                        resp -> {
                            Log.d(TAG, "Delete OK at: " + url + " resp=" + resp);
                            Toast.makeText(this, "Deleted Friend!", Toast.LENGTH_LONG).show();
                            adapter.removeAt(position);
                        },
                        err -> {
                            int code = (err != null && err.networkResponse != null)
                                    ? err.networkResponse.statusCode : -1;
                            Log.e(TAG, "Delete failed at: " + url +
                                    "  status=" + code + "  error=" + err);
                        }
                ) {
                    @Override
                    public String getBodyContentType() {
                        return "application/json; charset=UTF-8";
                    }

                    @Override
                    public java.util.Map<String, String> getHeaders() {
                        java.util.Map<String, String> h = new java.util.HashMap<>();
                        h.put("Accept", "*/*");
                        return h;
                    }
                };

        del.setRetryPolicy(new com.android.volley.DefaultRetryPolicy(8000, 0, 1f));
        VolleySingleton.getInstance(this).add(del);
    }
}
