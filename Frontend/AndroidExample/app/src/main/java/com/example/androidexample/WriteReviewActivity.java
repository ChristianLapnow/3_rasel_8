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

    // Edit mode variables
    private long reviewId = -1;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_write_review);

        movieTitleText = findViewById(R.id.movie_title_text);
        ratingBar = findViewById(R.id.rating_bar);
        reviewInput = findViewById(R.id.review_input);
        submitButton = findViewById(R.id.submit_review_btn);

        // Get SharedPreferences user ID
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userIdStr = prefs.getString("USER_ID", null);
        if (userIdStr != null) userId = Long.parseLong(userIdStr);

        // Get data from Intent
        movieId = getIntent().getIntExtra("movieId", -1);
        movieTitle = getIntent().getStringExtra("movieTitle");
        reviewId = getIntent().getLongExtra("REVIEW_ID", -1);

        // Detect edit mode
        isEditMode = (reviewId != -1);

        // Set title text
        movieTitleText.setText(movieTitle != null ? movieTitle : "Movie");

        // Pre-fill fields if editing
        if (isEditMode) {
            int stars = getIntent().getIntExtra("STARS", 0);
            String comment = getIntent().getStringExtra("COMMENT");

            ratingBar.setRating(stars);
            reviewInput.setText(comment != null ? comment : "");
            submitButton.setText("Update Review");
        } else {
            submitButton.setText("Submit Review");
        }

        submitButton.setOnClickListener(v -> {
            if (isEditMode) {
                updateReview(reviewId);
            } else {
                submitReview();
            }
        });
    }

    /**
     * Create a new review (POST)
     */
    private void submitReview() {
        float rating = ratingBar.getRating();
        String reviewText = reviewInput.getText().toString().trim();

        if (rating == 0 || reviewText.isEmpty()) {
            Toast.makeText(this, "Please rate and write your review.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (movieId == -1 || userId == 0) {
            Toast.makeText(this, "Invalid movie or user ID.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiConfig.CREATE_REVIEW;
        Log.d("WRITE_REVIEW", "POST " + url);

        JSONObject body = new JSONObject();
        try {
            JSONObject userObj = new JSONObject().put("id", userId);
            JSONObject movieObj = new JSONObject().put("id", movieId);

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
                    finish();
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

    /**
     * Update existing review (PATCH stars + comment)
     */
    private void updateReview(long reviewId) {
        float rating = ratingBar.getRating();
        String reviewText = reviewInput.getText().toString().trim();

        if (rating == 0 || reviewText.isEmpty()) {
            Toast.makeText(this, "Please rate and write your review.", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d("EDIT_REVIEW", "Editing reviewId=" + reviewId);

        // PATCH 1: Update stars
        JSONObject starsBody = new JSONObject();
        JSONObject reviewRef = new JSONObject();
        try {
            reviewRef.put("id", reviewId);
            starsBody.put("review", reviewRef);
            starsBody.put("newStars", (int) rating);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest patchStars = new JsonObjectRequest(
                Request.Method.PATCH,
                ApiConfig.SET_REVIEW_STARS,
                starsBody,
                response -> Log.d("EDIT_REVIEW", "✅ Stars updated"),
                error -> {
                    error.printStackTrace();
                    Log.e("EDIT_REVIEW", "❌ Failed to update stars");
                }
        );

        // PATCH 2: Update comment
        JSONObject commentBody = new JSONObject();
        try {
            commentBody.put("review", reviewRef);
            commentBody.put("newComment", reviewText);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest patchComment = new JsonObjectRequest(
                Request.Method.PATCH,
                ApiConfig.SET_REVIEW_COMMENT,
                commentBody,
                response -> {
                    Toast.makeText(this, "✅ Review updated!", Toast.LENGTH_SHORT).show();
                    Log.d("EDIT_REVIEW", "✅ Comment updated");
                    finish();
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "❌ Failed to update review", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(patchStars);
        VolleySingleton.getInstance(this).addToRequestQueue(patchComment);
    }
}