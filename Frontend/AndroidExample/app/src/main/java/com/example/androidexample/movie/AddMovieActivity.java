package com.example.androidexample.movie;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.R;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.network.VolleySingleton;

import org.json.JSONException;
import org.json.JSONObject;


public class AddMovieActivity extends AppCompatActivity {

    private EditText titleEditText, genreEditText, descriptionEditText;
    private Button saveButton, cancelButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_movie);

        titleEditText = findViewById(R.id.movie_title_edt);
        genreEditText = findViewById(R.id.movie_genre_edt);
        descriptionEditText = findViewById(R.id.movie_description_edt);
        saveButton = findViewById(R.id.save_movie_btn);
        cancelButton = findViewById(R.id.cancel_btn);

        saveButton.setOnClickListener(v -> {
            String title = titleEditText.getText().toString().trim();
            String genre = genreEditText.getText().toString().trim();
            String description = descriptionEditText.getText().toString().trim();

            if (title.isEmpty() || genre.isEmpty()) {
                Toast.makeText(this, "Please fill in title and genre", Toast.LENGTH_SHORT).show();
                return;
            }

            // Make sure we never send empty strings that could become null
            if (description.isEmpty()) {
                description = "No description provided.";
            }

            addMovieToBackend(title, genre, description);
        });

        cancelButton.setOnClickListener(v -> finish());
    }

    /**
     * Sends a POST request to the backend to save a new movie *persistently*.
     *
     * This method takes the movie details entered by the user and builds a JSON object
     * that matches the backend's expected format. It then sends a POST request to the
     * `/api/movie/` endpoint, which stores the movie in the backend database.
     *
     * Notes:
     * - This does NOT just update the local list — it saves the movie permanently in the backend.
     * - Once saved, the movie will still exist even if the app restarts or the user navigates away.
     * - The backend handles storage, so future GET requests will include this new movie.
     */
    private void addMovieToBackend(String title, String genre, String description) {
        String url = ApiConfig.ADD_MOVIE;

        // Ensure description is never empty
        if (description.isEmpty()) {
            description = "No description provided.";
        }

        JSONObject movieJson = new JSONObject();
        try {
            movieJson.put("title", title);
            movieJson.put("genre", genre);
            movieJson.put("description", description);
            movieJson.put("director", "Unknown");
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Debug: See exactly what is being sent
        Log.d("MOVIE_POST", movieJson.toString());

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                movieJson,
                response -> {
                    Toast.makeText(AddMovieActivity.this, "Movie added successfully!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK, new Intent());
                    finish();
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(AddMovieActivity.this, "Failed to add movie", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }
}
