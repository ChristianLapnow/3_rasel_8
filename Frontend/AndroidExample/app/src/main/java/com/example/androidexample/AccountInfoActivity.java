package com.example.androidexample;

import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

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

<<<<<<< HEAD
        usernameText.setText("Username: test");
        passwordText.setText("Password: ********");
        friendsText.setText("Friends: (none yet)");
=======
        // Get saved user info from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String savedUsername = prefs.getString("USERNAME", "N/A");
        String savedPassword = prefs.getString("PASSWORD", "N/A");

        // Display real values instead of placeholders
        usernameText.setText("Username: " + savedUsername);

        // Mask it with stars (like ********)
        passwordText.setText("Password: " + savedPassword.replaceAll(".", "*"));
>>>>>>> origin/Frontend-Friends

        backButton.setOnClickListener(v -> finish());

        loadFavoriteMovies();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavoriteMovies(); // Refresh favorites on page reopen
    }

    private void loadFavoriteMovies() {
        String url = ApiConfig.GET_FAVORITE_MOVIES;

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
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
                        } catch (JSONException e) {
                            e.printStackTrace();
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
        String title = movieObj.optString("title", "Untitled");
        String genre = movieObj.optString("genre", "Unknown");
        String description = movieObj.optString("description", "No description");
        int id = movieObj.optInt("id", -1);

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

        removeBtn.setOnClickListener(v -> removeFavoriteMovie(id));

        movieLayout.addView(titleView);
        movieLayout.addView(descView);
        movieLayout.addView(removeBtn);

        favoritesContainer.addView(movieLayout);
    }

    private void removeFavoriteMovie(int movieId) {
        String url = ApiConfig.DELETE_FAVORITE_MOVIE_BY_ID + movieId;

        JsonObjectRequest deleteRequest = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                response -> {
                    Toast.makeText(this, "Favorite removed!", Toast.LENGTH_SHORT).show();
                    loadFavoriteMovies();
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to remove favorite", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(deleteRequest);
    }
}
