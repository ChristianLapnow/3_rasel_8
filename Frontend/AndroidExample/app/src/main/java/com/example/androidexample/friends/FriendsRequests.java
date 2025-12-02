package com.example.androidexample.friends;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.R;
import com.example.androidexample.network.VolleySingleton;
import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class FriendsRequests extends AppCompatActivity {
    private long currentUserId;
    private static final String TAG = "FriendsRequests";
    private androidx.recyclerview.widget.RecyclerView rvReceived, rvSent;
    private FriendRequestAdapter receivedAdapter, sentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.friends_requests);

        // get id of current user
        String UserID = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                .getString("USER_ID", null);
        currentUserId = Long.parseLong(UserID);

        // toolbar back
        MaterialToolbar bar = findViewById(R.id.topAppBar);
        bar.setNavigationOnClickListener(v -> finish());


        rvReceived = findViewById(R.id.rvReceived);
        rvSent     = findViewById(R.id.rvSent);

        rvReceived.setLayoutManager(new LinearLayoutManager(this));
        rvSent.setLayoutManager(new LinearLayoutManager(this));

        // for received requests
        receivedAdapter = new FriendRequestAdapter(
                FriendRequestAdapter.Mode.RECEIVED, currentUserId,
                new FriendRequestAdapter.Listener() {
                    @Override public void onAccept(RequestItem item) {
                        acceptFriendRequest(item);
                        deleteFriendRequest(item.requestId, false);  // backend doesn't delete the request if accepted to deleting here
                    }
                    @Override public void onDecline(RequestItem item) {
                        deleteFriendRequest(item.requestId, true);
                    }
                });

        // for sent requests
        sentAdapter = new FriendRequestAdapter(
                FriendRequestAdapter.Mode.SENT, currentUserId,
                new FriendRequestAdapter.Listener() {
                    @Override public void onAccept(RequestItem item) { /* not used */ }
                    @Override public void onDecline(RequestItem item) {
                        // cancel your own outgoing request
                        deleteFriendRequest(item.requestId, true);
                    }
                });

        rvReceived.setAdapter(receivedAdapter);
        rvSent.setAdapter(sentAdapter);

        fetchReceived();
        fetchSent();
    }

    /** GET /api/friends/requests/recieved/{userId} */
    private void fetchReceived() {
        String url = ApiConfig.GET_REQUESTS_RECEIVED + currentUserId;
        Log.d(TAG, "Fetching RECEIVED requests from: " + url);

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET, url, null,
                resp -> {
                    Log.d(TAG, "Received RECEIVED JSON: " + resp.toString());
                    List<RequestItem> items = parseRequestsArray(resp);
                    Log.d(TAG, "Parsed RECEIVED requests: " + items.size());
                    for (RequestItem item : items) {
                        Log.d(TAG, "Received Request → from: " + item.senderName +
                                " to: " + item.recipientName +
                                " (id=" + item.friendshipId + ")");
                    }
                    receivedAdapter.setItems(items);
                },
                err -> {
                    Log.e(TAG, "Error fetching RECEIVED: " + safeMsg(err), err);
                    Toast.makeText(this, "Failed to load received: " + safeMsg(err), Toast.LENGTH_LONG).show();
                }
        );
        VolleySingleton.getInstance(this).add(req);
    }

    /** GET /api/friends/requests/sent/{userId} */
    private void fetchSent() {
        String url = ApiConfig.GET_REQUESTS_SENT + currentUserId;
        Log.d(TAG, "Fetching SENT requests from: " + url);

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET, url, null,
                resp -> {
                    Log.d(TAG, "Received SENT JSON: " + resp.toString());
                    List<RequestItem> items = parseRequestsArray(resp);
                    Log.d(TAG, "Parsed SENT requests: " + items.size());
                    for (RequestItem item : items) {
                        Log.d(TAG, "Sent Request -> from: " + item.senderName +
                                " to: " + item.recipientName +
                                " (id=" + item.friendshipId + ")");
                    }
                    sentAdapter.setItems(items);
                },
                err -> {
                    Log.e(TAG, "Error fetching SENT: " + safeMsg(err), err);
                    Toast.makeText(this, "Failed to load sent: " + safeMsg(err), Toast.LENGTH_LONG).show();
                }
        );
        VolleySingleton.getInstance(this).add(req);
    }


    /** Parse array -> List<RequestItem>. Designed to be tolerant of fields. */
    private List<RequestItem> parseRequestsArray(JSONArray arr) {
        List<RequestItem> list = new ArrayList<>();
        if (arr == null) return list;

        for (int i = 0; i < arr.length(); i++) {
            try {
                JSONObject o = arr.getJSONObject(i);

                long requestId = o.optLong("id", 0);  // this friendshipId is needed for delete
                long friendshipId = 0;
                JSONObject fr = o.optJSONObject("friendship");
                if (fr != null) friendshipId = fr.optLong("id", 0);
                else friendshipId = o.optLong("friendshipId", 0);

                JSONObject s = o.optJSONObject("sender");
                long senderId = s != null ? s.optLong("id", 0) : o.optLong("senderId", 0);
                String senderName = s != null ? s.optString("name", "") : o.optString("senderName", "");

                JSONObject r = o.optJSONObject("recipient");
                long recipientId = r != null ? r.optLong("id", 0) : o.optLong("recipientId", 0);
                String recipientName = r != null ? r.optString("name", "") : o.optString("recipientName", "");

                list.add(new RequestItem(requestId, friendshipId, senderId, senderName, recipientId, recipientName));
            } catch (Exception ignored) {}
        }
        return list;
    }

    private String safeMsg(com.android.volley.VolleyError e) {
        return e != null && e.getMessage() != null ? e.getMessage() : "Unknown error";
    }

    /** Accept a pending request by creating a friendship between the two users. */
    private void acceptFriendRequest(RequestItem item) {
        try {
            long otherUserId = (item.senderId == currentUserId) ? item.recipientId : item.senderId;

            // Build top-level array: [ {"id": currentUserId}, {"id": otherUserId} ]
            org.json.JSONArray bodyArray = new org.json.JSONArray();
            bodyArray.put(new org.json.JSONObject().put("id", currentUserId));
            bodyArray.put(new org.json.JSONObject().put("id", otherUserId));

            Log.d(TAG, "Accepting request; POST " + ApiConfig.CREATE_FRIEND + " body=" + bodyArray);

            com.android.volley.toolbox.JsonObjectRequest post =
                    new com.android.volley.toolbox.JsonObjectRequest(
                            com.android.volley.Request.Method.POST,
                            ApiConfig.CREATE_FRIEND,
                            /* jsonRequest = */ null,
                            resp -> {
                                Log.d(TAG, "Accept success: " + resp);
                                Toast.makeText(this, "Friend added!", Toast.LENGTH_SHORT).show();
                                fetchReceived();
                                fetchSent();
                            },
                            err -> {
                                Toast.makeText(this, "Failed to accept", Toast.LENGTH_LONG).show();
                            }
                    ) {
                        @Override
                        public byte[] getBody() { // send the array as raw body
                            return bodyArray.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
                        }
                        @Override
                        public String getBodyContentType() {
                            return "application/json; charset=UTF-8";
                        }
                    };

            VolleySingleton.getInstance(this).add(post);

        } catch (Exception e) {
            Log.e(TAG, "acceptFriendRequest JSON error: " + e.getMessage(), e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /** DELETE /api/friends/requests/delete/{friendRequestId} */
    private void deleteFriendRequest(long requestId, boolean realDelete) {
        String url = ApiConfig.DELETE_FRIEND_REQUEST + requestId;
        Log.d(TAG, "Deleting friend request: " + url);

        com.android.volley.toolbox.StringRequest del =
                new com.android.volley.toolbox.StringRequest(
                        com.android.volley.Request.Method.DELETE,
                        url,
                        resp -> {
                            Log.d(TAG, "Delete friend request OK: " + resp);
                            if (realDelete)
                                Toast.makeText(this, "Request deleted", Toast.LENGTH_SHORT).show();
                            // need to update list here
                            fetchReceived();
                            fetchSent();
                        },
                        err -> {
                            int code = (err != null && err.networkResponse != null) ? err.networkResponse.statusCode : -1;
                            String body = (err != null && err.networkResponse != null && err.networkResponse.data != null)
                                    ? new String(err.networkResponse.data) : "(no body)";
                            Log.e(TAG, "Delete friend request error status=" + code + " body=" + body, err);
                            Toast.makeText(this, "Failed to delete", Toast.LENGTH_LONG).show();
                        }
                );
        VolleySingleton.getInstance(this).add(del);
    }
}