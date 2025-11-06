package com.example.androidexample;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.VolleyError;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class LikedMoviesActivity extends AppCompatActivity {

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

        // ✅ FIXED: use the same SharedPreferences as SwipeMoviesActivity
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = Long.parseLong(prefs.getString("USER_ID", "1"));

        Toast.makeText(this, "📱 Logged in as user " + userId, Toast.LENGTH_SHORT).show();
        Log.d("LikedMovies", "Using userId=" + userId);

        backBtn.setOnClickListener(v -> finish());

        fetchLikedMovies();
    }

    private void fetchLikedMovies() {
        String url = ApiConfig.GET_LIKED_MOVIES + userId;
        Log.d("LikedMovies", "Fetching from URL: " + url);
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
            Log.d("LikedMovies", "Response JSON: " + response.toString());

            if (response.length() == 0) {
                Toast.makeText(this, "You haven't liked any movies yet!", Toast.LENGTH_SHORT).show();
                return;
            }

            for (int i = 0; i < response.length(); i++) {
                JSONObject movieObj = response.getJSONObject(i);

                Movie movie = new Movie();
                movie.setId(movieObj.optInt("id"));
                movie.setTitle(movieObj.optString("title", "Untitled"));
                movie.setGenre(movieObj.optString("genre", "Unknown"));
                movie.setDescription(movieObj.optString("description", "No description"));

                likedMovies.add(movie);
            }

            adapter.notifyDataSetChanged();
            Toast.makeText(this, "✅ Loaded " + likedMovies.size() + " liked movies", Toast.LENGTH_SHORT).show();
            Log.d("LikedMovies", "Loaded " + likedMovies.size() + " liked movies");

        } catch (JSONException e) {
            Log.e("LikedMovies", "JSON parse error: " + e.getMessage());
            Toast.makeText(this, "Error parsing movie data", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleError(VolleyError error) {
        if (error.networkResponse != null) {
            Log.e("LikedMovies", "Error " + error.networkResponse.statusCode + ": " + new String(error.networkResponse.data));
        } else {
            Log.e("LikedMovies", "Network error: " + error.toString());
        }
        Toast.makeText(this, "❌ Failed to fetch liked movies", Toast.LENGTH_SHORT).show();
    }
}
