package com.example.androidexample.movie;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.R;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.network.VolleySingleton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MovieListActivity extends AppCompatActivity {

    private ArrayList<Movie> movies;
    private MovieAdapter adapter;
    private ListView movieListView;
    private Button addMovieBtn;
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_list);

        movieListView = findViewById(R.id.movie_list_view);
        addMovieBtn = findViewById(R.id.add_movie_btn);
        backButton = findViewById(R.id.back_btn);

        movies = new ArrayList<>();
        adapter = new MovieAdapter(this, movies);
        movieListView.setAdapter(adapter);

        // 🚀 Fetch movies from backend
        fetchMovies();

        addMovieBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MovieListActivity.this, AddMovieActivity.class);
            startActivityForResult(intent, 1);
        });

        backButton.setOnClickListener(v -> finish());

        // 📜 On item click, show dropdown-style options dialog
        movieListView.setOnItemClickListener((parent, view, position, id) -> {
            Movie selectedMovie = movies.get(position);

            String[] options = {"View Details", "Remove Movie"};
            new AlertDialog.Builder(this)
                    .setTitle(selectedMovie.getTitle())
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            // 👀 Show movie details
                            showMovieDetails(selectedMovie);
                        } else if (which == 1) {
                            // 🗑 Remove movie from backend
                            confirmAndDeleteMovie(selectedMovie, position);
                        }
                    })
                    .show();
        });
    }

    /**
     * 📡 Fetch all movies from backend
     */
    private void fetchMovies() {
        String url = ApiConfig.GET_ALL_MOVIES;

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    movies.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject movieJson = response.getJSONObject(i);

                            int movieId = movieJson.optInt("id", -1);
                            String title = movieJson.optString("title", "Untitled");
                            String genre = movieJson.optString("genre", "Unknown Genre");
                            String description = movieJson.optString("description", "No description");

                            movies.add(new Movie(movieId, title, genre, description));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to fetch movies", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    /**
     * 📜 Show simple details about the movie
     */
    private void showMovieDetails(Movie movie) {
        new AlertDialog.Builder(this)
                .setTitle(movie.getTitle())
                .setMessage("Genre: " + movie.getGenre() + "\n\nDescription: " + movie.getDescription())
                .setPositiveButton("OK", null)
                .show();
    }

    /**
     * 🗑 Ask for confirmation before deleting
     */
    private void confirmAndDeleteMovie(Movie movie, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Movie")
                .setMessage("Are you sure you want to remove \"" + movie.getTitle() + "\"?")
                .setPositiveButton("Yes", (dialog, which) -> deleteMovieFromBackend(movie.getId(), position))
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * 🗑 Delete a movie from backend and UI
     */
    private void deleteMovieFromBackend(int movieId, int position) {
        if (movieId == -1) {
            Toast.makeText(this, "Invalid movie ID. Cannot delete.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiConfig.DELETE_MOVIE_BY_ID + movieId;

        JsonObjectRequest deleteRequest = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                response -> {
                    Toast.makeText(this, "Movie deleted successfully", Toast.LENGTH_SHORT).show();
                    movies.remove(position);
                    adapter.notifyDataSetChanged();
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to delete movie", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(deleteRequest);
    }

    // 📥 Refresh list when returning from AddMovieActivity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            new Handler(Looper.getMainLooper()).postDelayed(this::fetchMovies, 400);
        }
    }
}

