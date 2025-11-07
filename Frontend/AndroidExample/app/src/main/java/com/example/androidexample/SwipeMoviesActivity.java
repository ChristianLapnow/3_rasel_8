package com.example.androidexample;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;

import com.example.androidexample.VolleySingleton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request.Builder;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

public class SwipeMoviesActivity extends AppCompatActivity {

    private TextView titleText, descriptionText;
    private Button likeBtn, dislikeBtn;
    private List<Movie> movies = new ArrayList<>();
    private int currentIndex = 0;

    private long currentUserId;
    private long currentSessionId = 1; // ✅ Replace with your real session ID from backend if needed
    private WebSocket swipeSocket;
    private final OkHttpClient client = new OkHttpClient();

    private final List<Movie> likedMovies = new ArrayList<>();
    private final List<Movie> dislikedMovies = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_swipe_movies);

        titleText = findViewById(R.id.movie_title);
        descriptionText = findViewById(R.id.movie_description);
        likeBtn = findViewById(R.id.like_btn);
        dislikeBtn = findViewById(R.id.dislike_btn);

        // ✅ Load current user ID from SharedPreferences
        currentUserId = Long.parseLong(
                getSharedPreferences("UserPrefs", MODE_PRIVATE)
                        .getString("USER_ID", "1")
        );

        // ✅ Connect to backend WebSocket and fetch movies
        connectWebSocket();
        fetchMoviesFromBackend();

        // ✅ Button actions
        likeBtn.setOnClickListener(v -> handleLike());
        dislikeBtn.setOnClickListener(v -> handleDislike());
    }

    // ✅ Connect to WebSocket backend
    private void connectWebSocket() {
        String socketUrl = "ws://10.0.2.2:8080/swipe/" + currentSessionId + "/" + currentUserId;
        okhttp3.Request request = new Builder().url(socketUrl).build();

        swipeSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                Log.d("SwipeSocket", "✅ Connected to WebSocket!");
                runOnUiThread(() -> Toast.makeText(
                        SwipeMoviesActivity.this,
                        "Connected to swipe session",
                        Toast.LENGTH_SHORT
                ).show());
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                Log.d("SwipeSocket", "📩 Message from server: " + text);
                runOnUiThread(() -> {
                    if (text.startsWith("LIKE_UPDATE")) {
                        Toast.makeText(SwipeMoviesActivity.this,
                                "👍 Someone liked a movie!", Toast.LENGTH_SHORT).show();
                    } else if (text.startsWith("SESSION_COMPLETED")) {
                        Toast.makeText(SwipeMoviesActivity.this,
                                "🎬 Session completed!", Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                Log.e("SwipeSocket", "❌ WebSocket error: " + t.getMessage());
                runOnUiThread(() -> Toast.makeText(
                        SwipeMoviesActivity.this,
                        "WebSocket connection failed",
                        Toast.LENGTH_SHORT
                ).show());
            }
        });
    }

    // ✅ Like button logic
    private void handleLike() {
        if (movies.isEmpty() || currentIndex >= movies.size()) return;
        Movie current = movies.get(currentIndex);
        likedMovies.add(current);

        if (swipeSocket != null) {
            swipeSocket.send("LIKE:" + current.getId());
            Log.d("SwipeSocket", "➡️ Sent LIKE for movie " + current.getId());
        }

        Toast.makeText(this, "❤️ Liked " + current.getTitle(), Toast.LENGTH_SHORT).show();
        nextMovie();
    }

    // ✅ Dislike button logic
    private void handleDislike() {
        if (movies.isEmpty() || currentIndex >= movies.size()) return;
        Movie current = movies.get(currentIndex);
        dislikedMovies.add(current);

        if (swipeSocket != null) {
            swipeSocket.send("DISLIKE:" + current.getId());
            Log.d("SwipeSocket", "➡️ Sent DISLIKE for movie " + current.getId());
        }

        nextMovie();
    }

    // ✅ Fetch movies from backend using Volley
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
                        Log.e("SwipeMovies", "❌ JSON parse error: " + e.getMessage());
                        Toast.makeText(this, "Error parsing movies", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("SwipeMovies", "❌ Failed to fetch movies: " + error.toString());
                    Toast.makeText(this, "Failed to fetch movies", Toast.LENGTH_SHORT).show();
                }
        );

        // ✅ Use your custom VolleySingleton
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
            if (swipeSocket != null) swipeSocket.send("DONE");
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
}
