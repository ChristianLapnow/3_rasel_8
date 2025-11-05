package com.example.androidexample;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

public class AccountInfoActivity extends AppCompatActivity {

    private LinearLayout favoritesContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_info);

        TextView usernameText = findViewById(R.id.usernameText);
        TextView passwordText = findViewById(R.id.passwordText);
        Button backButton = findViewById(R.id.back_btn);
        favoritesContainer = findViewById(R.id.favorites_container);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String savedUsername = prefs.getString("USERNAME", "N/A");
        String savedPassword = prefs.getString("PASSWORD", "N/A");

        usernameText.setText("Username: " + savedUsername);
        passwordText.setText("Password: " + savedPassword.replaceAll(".", "*"));

        backButton.setOnClickListener(v -> finish());

        loadFavoriteMovies();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavoriteMovies();
    }

    private void loadFavoriteMovies() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userId = prefs.getString("USER_ID", null);

        if (userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiConfig.GET_FAVORITE_MOVIES + userId;
        Log.d("GET_FAVORITES_URL", url);

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    Log.d("FAVORITE_RESPONSE", response.toString());

                    favoritesContainer.removeAllViews();

                    if (response.length() == 0) {
                        TextView empty = new TextView(this);
                        empty.setText("No favorite movies yet ❤️");
                        favoritesContainer.addView(empty);
                        return;
                    }

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject movieObj = response.getJSONObject(i);
                            addFavoriteMovieToView(movieObj);
                        } catch (Exception e) {
                            Log.e("FAV_PARSE_ERROR", "Error parsing movie JSON", e);
                        }
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to load favorites", Toast.LENGTH_SHORT).show();
                    if (error.networkResponse != null) {
                        Log.e("FAVORITE_API", "GET error code: " + error.networkResponse.statusCode);
                    }
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void addFavoriteMovieToView(JSONObject movieObj) throws JSONException {
        // ✅ Correctly extract favorite table ID (not movie ID)
        int favoriteId = movieObj.optInt("id", -1);
        if (movieObj.has("favoriteId")) {
            favoriteId = movieObj.optInt("favoriteId");
        }
        Log.d("FAV_ID_DEBUG", "Parsed favoriteId = " + favoriteId);

        JSONObject movieJson;
        if (movieObj.has("movie")) {
            movieJson = movieObj.getJSONObject("movie");
        } else {
            movieJson = movieObj;
        }

        String title = movieJson.optString("title", "Untitled");
        String genre = movieJson.optString("genre", "Unknown");
        String description = movieJson.optString("description", "No description");

        LinearLayout movieLayout = new LinearLayout(this);
        movieLayout.setOrientation(LinearLayout.VERTICAL);
        movieLayout.setPadding(12, 12, 12, 12);

        TextView titleView = new TextView(this);
        titleView.setText(title + " - " + genre);
        titleView.setTextSize(18f);

        TextView descView = new TextView(this);
        descView.setText(description);
        descView.setPadding(0, 4, 0, 8);

        Button removeBtn = new Button(this);
        removeBtn.setText("Remove Favorite");
        removeBtn.setBackgroundTintList(getResources().getColorStateList(android.R.color.holo_red_dark));
        removeBtn.setTextColor(getResources().getColor(android.R.color.white));

        // ✅ Correct favorite deletion
        int finalFavoriteId = favoriteId;
        removeBtn.setOnClickListener(v -> removeFavoriteMovie(finalFavoriteId));

        movieLayout.addView(titleView);
        movieLayout.addView(descView);
        movieLayout.addView(removeBtn);

        favoritesContainer.addView(movieLayout);
    }

    private void removeFavoriteMovie(int favoriteId) {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userId = prefs.getString("USER_ID", null);

        if (userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        if (favoriteId == -1) {
            Toast.makeText(this, "Invalid favorite ID", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiConfig.DELETE_FAVORITE_MOVIE + userId + "/remove/" + favoriteId;
        Log.d("DELETE_FAV_URL", url);

        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Toast.makeText(this, "Favorite removed!", Toast.LENGTH_SHORT).show();
                    loadFavoriteMovies();
                },
                error -> {
                    if (error.networkResponse != null) {
                        Log.e("DELETE_FAV", "Code: " + error.networkResponse.statusCode);
                        Log.e("DELETE_FAV", "Body: " + new String(error.networkResponse.data));
                    }
                    Toast.makeText(this, "Failed to remove favorite", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(deleteRequest);
    }
}
