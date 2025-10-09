package com.example.androidexample;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class AccountInfoActivity extends AppCompatActivity {

    private long currentUserId;
    private static final String TAG = "AccountInfo";
    private TextView usernameText, passwordText, friendsText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_info);

        usernameText = findViewById(R.id.usernameText);
        passwordText = findViewById(R.id.passwordText);
        friendsText = findViewById(R.id.friendsText);
        Button backButton = findViewById(R.id.back_btn);

        // Get saved user info from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String savedUsername = prefs.getString("USERNAME", "N/A");
        String savedPassword = prefs.getString("PASSWORD", "N/A");
        String UserID = prefs.getString("USER_ID", null);

        currentUserId = Long.parseLong(UserID);

        // Display real values instead of placeholders
        usernameText.setText("Username: " + savedUsername);

        // Mask it with stars (like ********)
        passwordText.setText("Password: " + savedPassword.replaceAll(".", "*"));

        // Temp text for friends
        friendsText.setText("Friends: loading…");
        fetchFriends();

        backButton.setOnClickListener(v -> finish());
    }

    /** GET /api/friends/user/{id} -> show names in the TextView */
    private void fetchFriends() {
        String url = ApiConfig.GET_FRIENDS_BY_USER + currentUserId;
        Log.d(TAG, "Fetching friends from: " + url);

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET, url, null,
                resp -> {
                    Log.d(TAG, "Friends JSON: " + resp);
                    List<String> names = parseFriendNames(resp, currentUserId);
                    if (names.isEmpty()) {
                        friendsText.setText("Friends: (none yet)");
                    } else {
                        // simple newline list
                        StringBuilder sb = new StringBuilder("Friends:\n");
                        for (int i = 0; i < names.size(); i++) {
                            sb.append("• ").append(names.get(i));
                            if (i < names.size() - 1) sb.append("\n");
                        }
                        friendsText.setText(sb.toString());
                    }
                },
                err -> {
                    int code = err != null && err.networkResponse != null ? err.networkResponse.statusCode : -1;
                    String body = (err != null && err.networkResponse != null && err.networkResponse.data != null)
                            ? new String(err.networkResponse.data) : "(no body)";
                    Log.e(TAG, "Friends fetch error status=" + code + " body=" + body, err);
                    friendsText.setText("Friends: error loading");
                }
        );

        VolleySingleton.getInstance(this).add(req);
    }

    /**
     * Be tolerant to backend shape:
     * - If array items are user objects: [{id,name,email,...}] -> use name
     * - If array items are friendship objects with 'users':[userA,userB] -> pick the other user's name
     */
    private List<String> parseFriendNames(JSONArray arr, long me) {
        List<String> out = new ArrayList<>();
        if (arr == null) return out;

        for (int i = 0; i < arr.length(); i++) {
            try {
                JSONObject item = arr.getJSONObject(i);

                // Case A: item IS a user
                if (item.has("name") && item.has("id") && !item.has("users")) {
                    long id = item.optLong("id");
                    if (id != me) out.add(item.optString("name", ""));
                    continue;
                }

                // Case B: item is a friendship { users:[{id..},{id..}], ... }
                if (item.has("users")) {
                    JSONArray users = item.optJSONArray("users");
                    if (users != null) {
                        for (int j = 0; j < users.length(); j++) {
                            JSONObject u = users.optJSONObject(j);
                            if (u == null) continue;
                            long uid = u.optLong("id");
                            if (uid != me) {
                                out.add(u.optString("name", ""));
                            }
                        }
                    }
                }

                // Case C: item has nested friend fields (sender/recipient) — fallback
                if (item.has("sender") && item.has("recipient")) {
                    JSONObject sender = item.optJSONObject("sender");
                    JSONObject recipient = item.optJSONObject("recipient");
                    if (sender != null && sender.optLong("id") != me) {
                        out.add(sender.optString("name", ""));
                    } else if (recipient != null && recipient.optLong("id") != me) {
                        out.add(recipient.optString("name", ""));
                    }
                }
            } catch (Exception e) {
                Log.w(TAG, "parseFriendNames: skip item " + i + " due to " + e.getMessage());
            }
        }
        return out;
    }
}
