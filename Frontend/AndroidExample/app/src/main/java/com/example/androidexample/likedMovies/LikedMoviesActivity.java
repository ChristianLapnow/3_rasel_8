package com.example.androidexample.likedMovies;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.example.androidexample.R;
import com.example.androidexample.movie.Movie;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.network.VolleySingleton;
import com.example.androidexample.userFunctionality.UserSessionManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class LikedMoviesActivity extends AppCompatActivity {

    private static final String TAG = "LikedMoviesActivity";

    private ListView likedMoviesList;
    private List<Movie> likedMovies = new ArrayList<>();
    private LikedMoviesAdapter adapter;
    private long userId;
    private Button backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liked_movies);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Liked Movies");
        }

        likedMoviesList = findViewById(R.id.liked_movies_list);
        backBtn = findViewById(R.id.btn_back);

        adapter = new LikedMoviesAdapter(this, likedMovies);
        likedMoviesList.setAdapter(adapter);

        // ✅ Load userId using centralized session manager
        userId = UserSessionManager.getUserId(this);

        Toast.makeText(this, "📱 Logged in as user " + userId, Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Using userId=" + userId);

        backBtn.setOnClickListener(v -> finish());

        if (userId == -1) {
            Toast.makeText(this, "No logged-in user ID found. Please log in again.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "Cannot fetch liked movies: invalid userId (-1)");
            return;
        }

        fetchLikedMovies();
    }

    private void fetchLikedMovies() {
        String url = ApiConfig.GET_LIKED_MOVIES + userId;
        Log.d(TAG, "Fetching from URL: " + url);
        Toast.makeText(this, "🔄 Fetching liked movies...", Toast.LENGTH_SHORT).show();

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                this::handleSuccess,
                this::handleError
        );

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void handleSuccess(JSONArray response) {
        likedMovies.clear();

        try {
            Log.d(TAG, "Response JSON: " + response.toString());

            if (response.length() == 0) {
                Toast.makeText(this, "You haven't liked any movies yet!", Toast.LENGTH_SHORT).show();
                return;
            }

            for (int i = 0; i < response.length(); i++) {
                JSONObject likedObj = response.getJSONObject(i);

                // ✅ Handle nested "movie" object (matches backend)
                JSONObject movieObj;
                if (likedObj.has("movie")) {
                    movieObj = likedObj.getJSONObject("movie");
                } else {
                    // fallback if API returns flat movie JSON directly
                    movieObj = likedObj;
                }

                int movieId = movieObj.optInt("id", -1);
                if (movieId == -1) {
                    Log.w(TAG, "Skipping liked movie with missing id: " + movieObj);
                    continue;
                }

                Movie movie = new Movie();
                movie.setId(movieId);
                movie.setTitle(movieObj.optString("title", "Untitled"));
                movie.setGenre(movieObj.optString("genre", "Unknown"));
                movie.setDescription(movieObj.optString("description", "No description"));

                likedMovies.add(movie);
            }

            adapter.notifyDataSetChanged();
            Toast.makeText(this, "✅ Loaded " + likedMovies.size() + " liked movies", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Loaded " + likedMovies.size() + " liked movies");

        } catch (JSONException e) {
            Log.e(TAG, "JSON parse error: " + e.getMessage(), e);
            Toast.makeText(this, "Error parsing movie data", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleError(VolleyError error) {
        String message;
        if (error.networkResponse != null && error.networkResponse.data != null) {
            String data = new String(error.networkResponse.data);
            message = "Error " + error.networkResponse.statusCode + ": " + data;
        } else {
            message = "Network error: " + error.toString();
        }

        Log.e(TAG, message);
        Toast.makeText(this, "❌ Failed to fetch liked movies\n" + message, Toast.LENGTH_LONG).show();
    }
}
