package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.*;

import com.example.androidexample.network.SwipeWebSocketManager;

public class SwipeMoviesActivity extends AppCompatActivity {

    private TextView titleText, descriptionText;
    private Button likeBtn, dislikeBtn;
    private List<Movie> movies = new ArrayList<>();
    private int currentIndex = 0;

    private long currentUserId = 1;
    private List<Long> groupMembers = new ArrayList<>();
    private String currentSessionId = "test_group_1";

    private LocalSessionManager sessionManager;
    private SwipeWebSocketManager webSocketManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_swipe_movies);

        titleText = findViewById(R.id.movie_title);
        descriptionText = findViewById(R.id.movie_description);
        likeBtn = findViewById(R.id.like_btn);
        dislikeBtn = findViewById(R.id.dislike_btn);

        // Retrieve group members from intent or fallback
        try {
            List<Long> extras = (List<Long>) getIntent().getSerializableExtra("groupMemberIds");
            if (extras != null && !extras.isEmpty()) groupMembers = new ArrayList<>(extras);
            else groupMembers = Arrays.asList(1L, 2L, 3L);
        } catch (Exception e) {
            groupMembers = Arrays.asList(1L, 2L, 3L);
        }

        sessionManager = new LocalSessionManager();
        sessionManager.createSession(currentSessionId, groupMembers);

        Toast.makeText(this, "✅ SwipeMoviesActivity started", Toast.LENGTH_SHORT).show();

        fetchMoviesFromBackend();
        setupWebSocket();

        likeBtn.setOnClickListener(v -> handleLike());
        dislikeBtn.setOnClickListener(v -> handleDislike());
    }

    // WebSocket setup
    private void setupWebSocket() {
        webSocketManager = new SwipeWebSocketManager(new SwipeWebSocketManager.Listener() {
            @Override
            public void onMessage(String message) {
                runOnUiThread(() -> handleWebSocketMessage(message));
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() ->
                        Toast.makeText(SwipeMoviesActivity.this, "WebSocket error: " + error, Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onClosed() {
                runOnUiThread(() ->
                        Toast.makeText(SwipeMoviesActivity.this, "Connection closed", Toast.LENGTH_SHORT).show());
            }
        });

        webSocketManager.connect(currentSessionId, currentUserId);
    }

    // Like a movie
    private void handleLike() {
        if (movies.isEmpty() || currentIndex >= movies.size()) return;
        Movie current = movies.get(currentIndex);
        sessionManager.addVote(currentSessionId, currentUserId, current.getId());
        webSocketManager.sendLike(current.getId());
        nextMovie();
    }

    // Dislike a movie
    private void handleDislike() {
        if (movies.isEmpty() || currentIndex >= movies.size()) return;
        Movie current = movies.get(currentIndex);
        webSocketManager.sendDislike(current.getId());
        nextMovie();
    }

    // Handle messages from WebSocket
    private void handleWebSocketMessage(String message) {
        Log.d("WebSocketMsg", message);
        if (message.startsWith("LIKE_UPDATE")) {
            String[] parts = message.split(":");
            if (parts.length >= 3) {
                int movieId = Integer.parseInt(parts[1]);
                int count = Integer.parseInt(parts[2]);
                Toast.makeText(this, "Movie " + movieId + " now has " + count + " likes!", Toast.LENGTH_SHORT).show();
            }
        } else if (message.equals("DISLIKE_ACK")) {
            Log.d("Swipe", "Dislike acknowledged");
        } else if (message.startsWith("USER_DONE")) {
            Toast.makeText(this, "Another user finished swiping!", Toast.LENGTH_SHORT).show();
        } else if (message.equals("SESSION_COMPLETED")) {
            new AlertDialog.Builder(this)
                    .setTitle("🎉 Session Complete!")
                    .setMessage("Everyone finished swiping!")
                    .setPositiveButton("OK", (d, w) -> {
                        // ✅ Return to LobbyActivity
                        Intent intent = new Intent(SwipeMoviesActivity.this, LobbyActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    })
                    .show();
        }
    }

    // Move to next movie
    private void nextMovie() {
        currentIndex++;
        if (currentIndex < movies.size()) {
            showCurrentMovie();
        } else {
            titleText.setText("🎬 All movies swiped!");
            descriptionText.setText("");
            webSocketManager.sendDone();

            // ✅ Go back to LobbyActivity after short delay
            titleText.postDelayed(() -> {
                Intent intent = new Intent(SwipeMoviesActivity.this, LobbyActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }, 2000); // 2-second delay for feedback
        }
    }

    // Load movies from backend
    private void fetchMoviesFromBackend() {
        String url = ApiConfig.GET_ALL_MOVIES;

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    movies.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject movieJson = response.getJSONObject(i);
                            int movieId = movieJson.optInt("id", -1);
                            String title = movieJson.optString("title", "Untitled");
                            String genre = movieJson.optString("genre", "Unknown");
                            String description = movieJson.optString("description", "No description");
                            movies.add(new Movie(movieId, title, genre, description));
                        }

                        // ✅ Select 10 random movies
                        if (movies.size() > 10) {
                            Collections.shuffle(movies);
                            movies = movies.subList(0, 10);
                        }

                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parsing movies", Toast.LENGTH_SHORT).show();
                    }

                    if (!movies.isEmpty()) showCurrentMovie();
                    else loadFallbackMovies();
                },
                error -> {
                    error.printStackTrace();
                    loadFallbackMovies();
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void loadFallbackMovies() {
        movies = Arrays.asList(
                new Movie(1, "Inception", "Sci-Fi", "Dream within a dream"),
                new Movie(2, "Interstellar", "Sci-Fi", "Through space and time"),
                new Movie(3, "The Dark Knight", "Action", "Gotham’s silent guardian")
        );
        showCurrentMovie();
    }

    private void showCurrentMovie() {
        if (currentIndex < movies.size()) {
            Movie m = movies.get(currentIndex);
            titleText.setText(m.getTitle());
            descriptionText.setText(m.getDescription());
        } else {
            titleText.setText("🎬 All movies swiped!");
            descriptionText.setText("");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webSocketManager != null) webSocketManager.close();
    }
}
