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

            if (description.isEmpty()) {
                description = "No description provided.";
            }

            addMovieToBackend(title, genre, description);
        });

        cancelButton.setOnClickListener(v -> finish());
    }

    private void addMovieToBackend(String title, String genre, String description) {
        String url = ApiConfig.ADD_MOVIE;

        JSONObject movieJson = new JSONObject();
        try {
            movieJson.put("title", title);
            movieJson.put("genre", genre);
            movieJson.put("description", description);
            movieJson.put("director", "Unknown");
        } catch (JSONException e) {
            e.printStackTrace();
        }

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
