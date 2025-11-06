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
import com.android.volley.toolbox.JsonObjectRequest;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.*;

public class SwipeMoviesActivity extends AppCompatActivity {

    private TextView titleText, descriptionText;
    private Button likeBtn, dislikeBtn;
    private List<Movie> movies = new ArrayList<>();
    private int currentIndex = 0;

    private long currentUserId;
    private List<Long> groupMembers = new ArrayList<>();
    private String currentSessionId = "test_group_1";

    private LocalSessionManager sessionManager;
    private List<Movie> likedMovies = new ArrayList<>();
    private List<Movie> dislikedMovies = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_swipe_movies);

        titleText = findViewById(R.id.movie_title);
        descriptionText = findViewById(R.id.movie_description);
        likeBtn = findViewById(R.id.like_btn);
        dislikeBtn = findViewById(R.id.dislike_btn);

        // ✅ Load logged-in user ID
        currentUserId = Long.parseLong(
                getSharedPreferences("UserPrefs", MODE_PRIVATE)
                        .getString("USER_ID", "1")
        );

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

        sessionManager = new LocalSessionManager();
        sessionManager.createSession(currentSessionId, groupMembers);

        fetchMoviesFromBackend();

        likeBtn.setOnClickListener(v -> handleLike());
        dislikeBtn.setOnClickListener(v -> handleDislike());
    }

    // ✅ When user presses Like
    private void handleLike() {
        if (movies.isEmpty() || currentIndex >= movies.size()) return;

        Movie current = movies.get(currentIndex);
        likedMovies.add(current);

        // ✅ NEW — Save like in backend
        sendLikeToBackend(currentUserId, current.getId(), current.getTitle());

        sessionManager.addVote(currentSessionId, currentUserId, current.getId());
        checkForMatch();
        nextMovie();
    }

    // ✅ Save the liked movie to the server
    private void sendLikeToBackend(long userId, int movieId, String movieTitle) {
        String url = ApiConfig.ADD_LIKED_MOVIE + userId + "/add/" + movieId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,
                response -> {
                    Log.d("Swipe", "✅ Saved like for movie ID " + movieId);
                    Toast.makeText(this, "❤️ Liked " + movieTitle, Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Log.e("Swipe", "❌ Failed to save like: " + error.toString());
                    Toast.makeText(this, "⚠️ Couldn't save like", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void handleDislike() {
        if (movies.isEmpty() || currentIndex >= movies.size()) return;
        Movie current = movies.get(currentIndex);
        dislikedMovies.add(current);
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
                            int id = movieJson.optInt("id", -1);
                            String title = movieJson.optString("title", "Untitled");
                            String genre = movieJson.optString("genre", "Unknown");
                            String description = movieJson.optString("description", "No description");
                            movies.add(new Movie(id, title, genre, description));
                        }
                        Collections.shuffle(movies);
                        if (movies.size() > 10)
                            movies = movies.subList(0, 10);
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parsing movies", Toast.LENGTH_SHORT).show();
                    }

                    if (!movies.isEmpty()) showCurrentMovie();
                    else Toast.makeText(this, "No movies found", Toast.LENGTH_SHORT).show();
                },
                error -> Toast.makeText(this, "Failed to fetch movies", Toast.LENGTH_SHORT).show()
        );

        VolleySingleton.getInstance(this).addToRequestQueue(request);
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
            showSummaryDialog();
        }
    }

    private void checkForMatch() {
        Integer matched = sessionManager.getMatchedMovie(currentSessionId);
        if (matched == null) return;

        Movie matchedMovie = movies.stream().filter(m -> m.getId() == matched).findFirst().orElse(null);
        if (matchedMovie == null) return;

        new AlertDialog.Builder(this)
                .setTitle("🎉 Movie Matched!")
                .setMessage("Everyone liked \"" + matchedMovie.getTitle() + "\"!")
                .setPositiveButton("OK", (d, w) -> finish())
                .show();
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
