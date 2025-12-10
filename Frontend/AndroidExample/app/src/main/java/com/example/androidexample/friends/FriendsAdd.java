package com.example.androidexample.friends;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.R;
import com.example.androidexample.userFunctionality.User;
import com.example.androidexample.network.VolleySingleton;
import com.example.androidexample.network.WebSocketManager;
import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class FriendsAdd extends AppCompatActivity {

    private MaterialToolbar topAppBar;
    private SearchView searchView;
    private androidx.recyclerview.widget.RecyclerView recycler;
    private TextView tvEmpty;

    private FriendsAdapter adapter;
    private final List<User> allUsers = new ArrayList<>();
    private Long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.friends_add);

        topAppBar = findViewById(R.id.topAppBar);
        searchView = findViewById(R.id.searchView);
        recycler   = findViewById(R.id.recyclerViewFriends);
        tvEmpty    = findViewById(R.id.tvEmpty);

        // Change the search icon color
        ImageView searchIcon = searchView.findViewById(androidx.appcompat.R.id.search_mag_icon);
        searchIcon.setImageResource(R.drawable.ic_search_white);

        // make hint text white
        EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        searchEditText.setHintTextColor(Color.WHITE);
        searchEditText.setTextColor(Color.WHITE);

        // tint close button
        ImageView closeButton = searchView.findViewById(androidx.appcompat.R.id.search_close_btn);
        closeButton.setColorFilter(Color.WHITE);



        // get id of current user
        String UserID = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                .getString("USER_ID", null);
        currentUserId = Long.parseLong(UserID);

        // Back arrow
        topAppBar.setOnClickListener(v -> finish());

        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FriendsAdapter(user -> sendFriendRequest(user));
        recycler.setAdapter(adapter);

        // Fetch users once, then filter locally as the user types
        fetchAllUsers();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) { filter(q); return true; }
            @Override public boolean onQueryTextChange(String q) { filter(q); return true; }
        });
    }

    /** GET /api/users/ -> List<User> */
    private void fetchAllUsers() {
        String url = ApiConfig.GET_USERS;
        Log.d("FRIENDS_ADD_DEBUG", "➡️ Fetching all users from: " + url);

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    Log.d("FRIENDS_ADD_DEBUG", "✅ Response length: " + response.length());
                    Log.d("FRIENDS_ADD_DEBUG", "Response: " + response.toString());

                    allUsers.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject o = response.getJSONObject(i);
                            long id = o.optLong("id");
                            String name = o.optString("name", "");
                            String email = o.optString("email", "");

                            if (id != currentUserId) {
                                allUsers.add(new User(id, name, email));
                            }
                        } catch (JSONException e) {
                            Log.e("FRIENDS_ADD_DEBUG", "JSON parse error at index " + i, e);
                        }
                    }

                    adapter.setItems(new ArrayList<>());
                    tvEmpty.setVisibility(View.VISIBLE);
                },
                error -> {
                    Log.e("FRIENDS_ADD_DEBUG", "❌ Failed to load users", error);
                    if (error.networkResponse != null) {
                        Log.e("FRIENDS_ADD_DEBUG", "Error code: " + error.networkResponse.statusCode);
                        Log.e("FRIENDS_ADD_DEBUG", "Body: " +
                                new String(error.networkResponse.data));
                    }
                    Toast.makeText(this, "Failed to load users", Toast.LENGTH_LONG).show();
                }
        );

        VolleySingleton.getInstance(this).add(req);
    }


    /** local filter on already-fetched list */
    private void filter(String query) {
        if (query == null) query = "";
        query = query.trim().toLowerCase();
        if (query.isEmpty()) {
            adapter.setItems(new ArrayList<>());
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }
        List<User> filtered = new ArrayList<>();
        for (User u : allUsers) {
            if (u.name.toLowerCase().contains(query)) filtered.add(u);
        }
        adapter.setItems(filtered);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        if (filtered.isEmpty()) tvEmpty.setText("No users match \"" + query + "\"");
        else tvEmpty.setText("");
    }

    /** Sends a friend request via POST /api/friends/requests/create */
    private void sendFriendRequest(User target) {
        try {
            JSONObject body = new JSONObject();
            body.put("friendshipId", -1);
            body.put("senderId", currentUserId);
            body.put("recipientId", target.id);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    ApiConfig.CREATE_FRIEND_REQUEST,
                    body,
                    response -> {
                        Toast.makeText(this, "Friend request sent to " + target.name, Toast.LENGTH_SHORT).show();

                        // send a WebSocket notification to the recipient
                        WebSocketManager.getInstance().sendNotification(target.name);
                    },
                    error -> {
                        String msg = (error.getMessage() != null)
                                ? error.getMessage()
                                : "Unknown error";
                        Toast.makeText(this, "Failed to send request: " + msg, Toast.LENGTH_LONG).show();
                    }
            ) {
                @Override
                public String getBodyContentType() {
                    return "application/json; charset=UTF-8";
                }
            };

            VolleySingleton.getInstance(this).add(request);

        } catch (JSONException e) {
            Toast.makeText(this, "JSON Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }


}