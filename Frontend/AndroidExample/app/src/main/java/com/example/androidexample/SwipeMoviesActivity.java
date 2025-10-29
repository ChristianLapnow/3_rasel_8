package com.example.androidexample;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.*;

public class SwipeMoviesActivity extends AppCompatActivity {

    private TextView titleText, descriptionText;
    private Button likeBtn, dislikeBtn;
    private List<Movie> movies = new ArrayList<>();
    private int currentIndex = 0;

    private long currentUserId = 1;
    private List<Long> groupMembers = new ArrayList<>();
    private String currentSessionId = "test_group_1";

    private LocalSessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_swipe_movies);

        titleText = findViewById(R.id.movie_title);
        descriptionText = findViewById(R.id.movie_description);
        likeBtn = findViewById(R.id.like_btn);
        dislikeBtn = findViewById(R.id.dislike_btn);

        // ✅ Retrieve members safely
        try {
            List<Long> extras = (List<Long>) getIntent().getSerializableExtra("groupMemberIds");
            if (extras != null && !extras.isEmpty()) {
                groupMembers = new ArrayList<>(extras);
            } else {
                groupMembers = Arrays.asList(1L, 2L, 3L);
            }
        } catch (Exception e) {
            groupMembers = Arrays.asList(1L, 2L, 3L);
        }

        // ✅ Initialize Session Manager safely
        sessionManager = new LocalSessionManager();
        sessionManager.createSession(currentSessionId, groupMembers);

        Toast.makeText(this, "✅ SwipeMoviesActivity loaded", Toast.LENGTH_SHORT).show();

        // ✅ Load movies from backend (with fallback)
        fetchMoviesFromBackend();

        likeBtn.setOnClickListener(v -> handleLike());
        dislikeBtn.setOnClickListener(v -> nextMovie());
    }

    private void handleLike() {
        if (movies == null || movies.isEmpty()) {
            Toast.makeText(this, "No movies available!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentIndex >= movies.size()) {
            Toast.makeText(this, "End of list!", Toast.LENGTH_SHORT).show();
            return;
        }

        Movie current = movies.get(currentIndex);
        if (sessionManager == null) {
            Toast.makeText(this, "Session manager not ready!", Toast.LENGTH_SHORT).show();
            return;
        }

        sessionManager.addVote(currentSessionId, currentUserId, current.getId());
        checkForMatch();
        nextMovie();
    }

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
                            int movieId = movieJson.optInt("id", -1);
                            String title = movieJson.optString("title", "Untitled");
                            String genre = movieJson.optString("genre", "Unknown");
                            String description = movieJson.optString("description", "No description");
                            movies.add(new Movie(movieId, title, genre, description));
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parsing movies", Toast.LENGTH_SHORT).show();
                    }

                    if (!movies.isEmpty()) showCurrentMovie();
                    else loadFallbackMovies("Empty response");
                },
                error -> {
                    error.printStackTrace();
                    loadFallbackMovies("Network failed");
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void loadFallbackMovies(String reason) {
        Toast.makeText(this, "Using fallback movies (" + reason + ")", Toast.LENGTH_SHORT).show();
        movies = Arrays.asList(
                new Movie(1, "Inception", "Sci-Fi", "Dream within a dream"),
                new Movie(2, "Interstellar", "Sci-Fi", "Through space and time"),
                new Movie(3, "The Dark Knight", "Action", "Gotham’s silent guardian")
        );
        showCurrentMovie();
    }

    private void showCurrentMovie() {
        if (movies == null || movies.isEmpty()) {
            titleText.setText("No movies found!");
            descriptionText.setText("");
            return;
        }

        if (currentIndex < movies.size()) {
            Movie m = movies.get(currentIndex);
            titleText.setText(m.getTitle());
            descriptionText.setText(m.getDescription());
        } else {
            titleText.setText("🎬 All movies swiped!");
            descriptionText.setText("");
        }
    }

    private void nextMovie() {
        currentIndex++;
        if (currentIndex < movies.size()) {
            showCurrentMovie();
        } else {
            titleText.setText("🎬 All movies swiped!");
            descriptionText.setText("");
        }
    }

    private void checkForMatch() {
        if (sessionManager == null) return;

        Integer matched = sessionManager.getMatchedMovie(currentSessionId);
        if (matched == null) return;

        Movie matchedMovie = null;
        for (Movie m : movies) {
            if (m.getId() == matched) {
                matchedMovie = m;
                break;
            }
        }

        if (matchedMovie == null) return;

        new AlertDialog.Builder(this)
                .setTitle("🎉 Movie Matched!")
                .setMessage("Everyone liked \"" + matchedMovie.getTitle() + "\"!")
                .setPositiveButton("OK", (d, w) -> finish())
                .show();
    }
}
