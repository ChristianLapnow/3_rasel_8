package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

public class WriteReviewActivity extends AppCompatActivity {

    private TextView movieTitleText;
    private RatingBar ratingBar;
    private EditText reviewInput;
    private Button submitButton;

    private int movieId;
    private String movieTitle;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_write_review);

        movieTitleText = findViewById(R.id.movie_title_text);
        ratingBar = findViewById(R.id.rating_bar);
        reviewInput = findViewById(R.id.review_input);
        submitButton = findViewById(R.id.submit_review_btn);

        // Get movie info from intent
        movieId = getIntent().getIntExtra("movieId", -1);
        movieTitle = getIntent().getStringExtra("movieTitle");
        movieTitleText.setText(movieTitle != null ? movieTitle : "Movie");

        // Get user ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userIdStr = prefs.getString("USER_ID", null);
        if (userIdStr != null) userId = Long.parseLong(userIdStr);

        submitButton.setOnClickListener(v -> submitReview());
    }

    private void submitReview() {
        float rating = ratingBar.getRating();
        String reviewText = reviewInput.getText().toString().trim();

        if (rating == 0) {
            Toast.makeText(this, "Please select a star rating.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (reviewText.isEmpty()) {
            Toast.makeText(this, "Please write a review.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (movieId == -1 || userId == 0) {
            Toast.makeText(this, "Invalid movie or user ID.", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Correct backend endpoint
        String url = ApiConfig.CREATE_REVIEW; // BASE_URL + "/api/reviews/create"
        Log.d("WRITE_REVIEW", "POST " + url);

        // ✅ Correct JSON structure expected by backend
        JSONObject body = new JSONObject();
        try {
            JSONObject userObj = new JSONObject();
            userObj.put("id", userId);

            JSONObject movieObj = new JSONObject();
            movieObj.put("id", movieId);

            body.put("user", userObj);
            body.put("movie", movieObj);
            body.put("stars", (int) rating);
            body.put("comment", reviewText);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.POST,
                url,
                body,
                resp -> {
                    Toast.makeText(this, "✅ Review submitted successfully!", Toast.LENGTH_SHORT).show();
                    Log.d("WRITE_REVIEW", "Response: " + resp);
                    finish(); // return to movie list
                },
                err -> {
                    err.printStackTrace();
                    Toast.makeText(this, "❌ Failed to submit review.", Toast.LENGTH_SHORT).show();
                    if (err.networkResponse != null) {
                        Log.e("WRITE_REVIEW", "Code: " + err.networkResponse.statusCode);
                        Log.e("WRITE_REVIEW", "Body: " + new String(err.networkResponse.data));
                    }
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(req);
    }
}