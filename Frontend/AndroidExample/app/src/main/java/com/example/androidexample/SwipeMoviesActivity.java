package com.example.androidexample;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;
import org.java_websocket.handshake.ServerHandshake;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SwipeMoviesActivity extends AppCompatActivity implements WebSocketListener {

    private TextView titleText, descriptionText;
    private Button likeBtn, dislikeBtn;
    private List<Movie> movies = new ArrayList<>();
    private int currentIndex = 0;

    private long currentUserId;
    private long currentSessionId = -1; // Assigned after session start
    private long currentFriendshipId = 1; // TEMP – can make dynamic later

    private final List<Movie> likedMovies = new ArrayList<>();
    private final List<Movie> dislikedMovies = new ArrayList<>();

    private static final String TAG = "SwipeMoviesActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_swipe_movies);

        titleText = findViewById(R.id.movie_title);
        descriptionText = findViewById(R.id.movie_description);
        likeBtn = findViewById(R.id.like_btn);
        dislikeBtn = findViewById(R.id.dislike_btn);

        // ✅ Load user ID
        currentUserId = Long.parseLong(
                getSharedPreferences("UserPrefs", MODE_PRIVATE)
                        .getString("USER_ID", "1")
        );

        Log.d(TAG, "Logged in as userId=" + currentUserId);
        Toast.makeText(this, "🎬 Logged in as user " + currentUserId, Toast.LENGTH_SHORT).show();

        // ✅ Start new session before connecting WebSocket
        startSwipeSession(currentFriendshipId);

        // ✅ Fetch movie list
        fetchMoviesFromBackend();

        likeBtn.setOnClickListener(v -> handleLike());
        dislikeBtn.setOnClickListener(v -> handleDislike());
    }

    // ✅ Start swipe session
    private void startSwipeSession(long friendshipId) {
        String url = ApiConfig.BASE_URL + "swipe/start/" + friendshipId;
        Log.d(TAG, "🎬 Starting swipe session: " + url);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,
                response -> {
                    currentSessionId = response.optLong("id", -1);
                    Log.d(TAG, "✅ Swipe session started: ID=" + currentSessionId);

                    if (currentSessionId != -1) {
                        connectWebSocket();
                    } else {
                        Log.e(TAG, "❌ No session ID returned from backend");
                    }
                },
                error -> {
                    Log.e(TAG, "❌ Failed to start swipe session", error);
                    Toast.makeText(this, "Failed to start swipe session", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    // ✅ Finish swipe session (StringRequest instead of JsonObjectRequest)
    private void finishSwipeSession() {
        if (currentSessionId == -1) {
            Log.w(TAG, "⚠️ No active swipe session to finish.");
            return;
        }

        String url = ApiConfig.BASE_URL + "swipe/finish/" + currentSessionId;
        Log.d(TAG, "🏁 Finishing swipe session: " + url);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                url,
                response -> Log.d(TAG, "✅ Swipe session finished successfully: " + response),
                error -> {
                    Log.e(TAG, "❌ Failed to finish swipe session", error);
                    if (error.networkResponse != null) {
                        Log.e(TAG, "Error code: " + error.networkResponse.statusCode);
                        if (error.networkResponse.data != null) {
                            Log.e(TAG, "Error body: " + new String(error.networkResponse.data));
                        }
                    }
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    // ✅ Connect WebSocket
    private void connectWebSocket() {
        WebSocketManager manager = WebSocketManager.getInstance();
        manager.setWebSocketListener(this);

        String baseHost;
        if (ApiConfig.BASE_URL.contains("10.0.2.2")) {
            baseHost = "10.0.2.2";
        } else {
            baseHost = ApiConfig.BASE_URL
                    .replace("http://", "")
                    .replace("https://", "")
                    .split(":")[0];
        }

        String socketUrl = "ws://" + baseHost + ":8080/swipe/" + currentSessionId + "/" + currentUserId;
        Log.d(TAG, "🌐 Connecting to WebSocket: " + socketUrl);

        manager.connectWebSocket(socketUrl);
    }

    // ✅ Handle Like
    private void handleLike() {
        if (movies.isEmpty() || currentIndex >= movies.size()) return;
        Movie current = movies.get(currentIndex);
        likedMovies.add(current);

        WebSocketManager.getInstance().sendMessage("LIKE:" + current.getId());
        Log.d(TAG, "➡️ Sent LIKE for movie " + current.getId());

        persistLikedMovie(currentUserId, current.getId());

        Toast.makeText(this, "❤️ Liked " + current.getTitle(), Toast.LENGTH_SHORT).show();
        nextMovie();
    }

    // ✅ Handle Dislike
    private void handleDislike() {
        if (movies.isEmpty() || currentIndex >= movies.size()) return;
        Movie current = movies.get(currentIndex);
        dislikedMovies.add(current);

        WebSocketManager.getInstance().sendMessage("DISLIKE:" + current.getId());
        Log.d(TAG, "➡️ Sent DISLIKE for movie " + current.getId());

        nextMovie();
    }

    // ✅ Persist liked movie
    private void persistLikedMovie(long userId, long movieId) {
        String url = ApiConfig.ADD_LIKED_MOVIE + userId + "/add/" + movieId;
        Log.d(TAG, "📡 Saving liked movie: " + url);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,
                response -> Log.d(TAG, "✅ Saved liked movie " + movieId + ": " + response),
                error -> {
                    String msg = (error.networkResponse != null)
                            ? "Error " + error.networkResponse.statusCode + ": " + new String(error.networkResponse.data)
                            : "Network error: " + error.toString();
                    Log.e(TAG, "❌ Failed to save liked movie: " + msg);
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    // ✅ Fetch movies
    private void fetchMoviesFromBackend() {
        String url = ApiConfig.GET_ALL_MOVIES;

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    movies.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject movieJson = response.getJSONObject(i);
                            int id = movieJson.optInt("id", -1);
                            String title = movieJson.optString("title", "Untitled");
                            String genre = movieJson.optString("genre", "Unknown");
                            String description = movieJson.optString("description", "No description");
                            movies.add(new Movie(id, title, genre, description));
                        }

                        Collections.shuffle(movies);
                        if (!movies.isEmpty()) showCurrentMovie();

                    } catch (JSONException e) {
                        Log.e(TAG, "❌ JSON parse error: " + e.getMessage());
                        Toast.makeText(this, "Error parsing movies", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e(TAG, "❌ Failed to fetch movies: " + error.toString());
                    Toast.makeText(this, "Failed to fetch movies", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void showCurrentMovie() {
        if (currentIndex < movies.size()) {
            Movie m = movies.get(currentIndex);
            titleText.setText(m.getTitle());
            descriptionText.setText(m.getDescription());
        } else {
            showSummaryDialog();
        }
    }

    private void nextMovie() {
        currentIndex++;
        if (currentIndex < movies.size()) {
            showCurrentMovie();
        } else {
            WebSocketManager.getInstance().sendMessage("DONE");
            finishSwipeSession(); // ✅ Now correctly handled
            showSummaryDialog();
        }
    }

    private void showSummaryDialog() {
        StringBuilder summary = new StringBuilder();
        summary.append("👍 Liked Movies:\n");
        if (likedMovies.isEmpty()) summary.append("None\n");
        else for (Movie m : likedMovies) summary.append("• ").append(m.getTitle()).append("\n");

        summary.append("\n👎 Disliked Movies:\n");
        if (dislikedMovies.isEmpty()) summary.append("None\n");
        else for (Movie m : dislikedMovies) summary.append("• ").append(m.getTitle()).append("\n");

        new AlertDialog.Builder(this)
                .setTitle("🎬 Swipe Summary")
                .setMessage(summary.toString())
                .setPositiveButton("OK", (d, w) -> finish())
                .show();
    }

    // ✅ WebSocketListener implementation
    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        Log.d(TAG, "✅ WebSocket connected");
    }

    @Override
    public void onWebSocketMessage(String message) {
        Log.d(TAG, "📩 WS message: " + message);
        runOnUiThread(() -> {
            if (message.startsWith("LIKE_UPDATE")) {
                Toast.makeText(this, "👍 Someone liked a movie!", Toast.LENGTH_SHORT).show();
            } else if (message.startsWith("SESSION_COMPLETED")) {
                Toast.makeText(this, "🎬 Session completed!", Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        Log.w(TAG, "⚠️ WebSocket closed: " + reason);
    }

    @Override
    public void onWebSocketError(Exception ex) {
        Log.e(TAG, "❌ WebSocket error", ex);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        WebSocketManager.getInstance().removeWebSocketListener();
        WebSocketManager.getInstance().disconnectWebSocket();
    }
}
