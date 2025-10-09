package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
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

        receivedAdapter = new FriendRequestAdapter(
                FriendRequestAdapter.Mode.RECEIVED, currentUserId,
                new FriendRequestAdapter.Listener() {
                    @Override public void onAccept(RequestItem item) {
                        // TODO: hide the row
                        // then make the API call
                        acceptFriendRequest(item);
                    }
                    @Override public void onDecline(RequestItem item) {
                        Toast.makeText(FriendsRequests.this, "Decline not implemented yet", Toast.LENGTH_SHORT).show();
                    }
                });

        sentAdapter = new FriendRequestAdapter(
                FriendRequestAdapter.Mode.SENT, currentUserId,
                new FriendRequestAdapter.Listener() {
                    @Override public void onAccept(RequestItem item) { /* not used in SENT */ }
                    @Override public void onDecline(RequestItem item) {
                        // TODO: call CANCEL endpoint, then refresh lists
                        Toast.makeText(FriendsRequests.this, "Canceled request to " + item.recipientName, Toast.LENGTH_SHORT).show();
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
                        Log.d(TAG, "Sent Request → from: " + item.senderName +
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
        if (arr == null) {
            Log.w(TAG, "parseRequestsArray: response array is null");
            return list;
        }

        Log.d(TAG, "parseRequestsArray: parsing " + arr.length() + " items");

        for (int i = 0; i < arr.length(); i++) {
            try {
                JSONObject o = arr.getJSONObject(i);

                long friendshipId = o.optLong("friendshipId", o.optLong("id", 0));
                JSONObject sender = o.optJSONObject("sender");
                long senderId = sender != null ? sender.optLong("id", 0) : o.optLong("senderId", 0);
                String senderName = sender != null ? sender.optString("name", "") : o.optString("senderName", "");
                JSONObject recipient = o.optJSONObject("recipient");
                long recipientId = recipient != null ? recipient.optLong("id", 0) : o.optLong("recipientId", 0);
                String recipientName = recipient != null ? recipient.optString("name", "") : o.optString("recipientName", "");

                Log.d(TAG, "Parsed item " + i + ": friendshipId=" + friendshipId +
                        ", sender=" + senderName + " (" + senderId + ")" +
                        ", recipient=" + recipientName + " (" + recipientId + ")");

                list.add(new RequestItem(friendshipId, senderId, senderName, recipientId, recipientName));

            } catch (Exception e) {
                Log.e(TAG, "Error parsing item at index " + i + ": " + e.getMessage(), e);
            }
        }

        Log.d(TAG, "parseRequestsArray: returning " + list.size() + " items");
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


}