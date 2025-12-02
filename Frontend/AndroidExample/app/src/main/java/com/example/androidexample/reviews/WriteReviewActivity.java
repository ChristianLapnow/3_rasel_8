package com.example.androidexample.reviews;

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
import com.example.androidexample.R;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.network.VolleySingleton;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * WriteReviewActivity allows a user to create a new movie review or edit an existing one.
 *
 * <p>This activity handles two modes:</p>
 * <ul>
 *     <li><b>Create Mode</b> – user submits a new review for a movie</li>
 *     <li><b>Edit Mode</b> – user updates the stars and comment of an existing review</li>
 * </ul>
 *
 * <p>Data sent to the backend includes:</p>
 * <ul>
 *     <li>User ID</li>
 *     <li>Movie ID</li>
 *     <li>Star rating (1–5)</li>
 *     <li>Review comment</li>
 * </ul>
 *
 * <p>The backend supports:</p>
 * <ul>
 *     <li>POST /review – for creating a review</li>
 *     <li>PATCH /review/stars – update only the star rating</li>
 *     <li>PATCH /review/comment – update only the comment text</li>
 * </ul>
 *
 * @author Henry
 */
public class WriteReviewActivity extends AppCompatActivity {

    private TextView movieTitleText;
    private RatingBar ratingBar;
    private EditText reviewInput;
    private Button submitButton;

    private int movieId;
    private String movieTitle;
    private long userId;

    // Edit mode fields
    private long reviewId = -1;
    private boolean isEditMode = false;

    /**
     * Initializes UI components, loads movie/user data, determines edit mode,
     * and sets appropriate click listeners.
     *
     * @param savedInstanceState previous state (unused)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_write_review);

        movieTitleText = findViewById(R.id.movie_title_text);
        ratingBar = findViewById(R.id.rating_bar);
        reviewInput = findViewById(R.id.review_input);
        submitButton = findViewById(R.id.submit_review_btn);

        // Load user ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userIdStr = prefs.getString("USER_ID", null);
        if (userIdStr != null) userId = Long.parseLong(userIdStr);

        // Load data passed from previous activity
        movieId = getIntent().getIntExtra("movieId", -1);
        movieTitle = getIntent().getStringExtra("movieTitle");
        reviewId = getIntent().getLongExtra("REVIEW_ID", -1);

        isEditMode = (reviewId != -1);

        movieTitleText.setText(movieTitle != null ? movieTitle : "Movie");

        // If editing, pre-fill UI fields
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
     * Sends a POST request to create a new movie review.
     *
     * <p>Validates that:</p>
     * <ul>
     *     <li>A star rating is selected</li>
     *     <li>A review comment is written</li>
     *     <li>User and movie IDs are valid</li>
     * </ul>
     *
     * <p>On success: closes activity</p>
     * <p>On error: logs backend response and shows a toast</p>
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
     * Sends two PATCH requests to update an existing review:
     * <ol>
     *     <li>PATCH stars</li>
     *     <li>PATCH comment</li>
     * </ol>
     *
     * <p>Both patches are queued separately so that each update succeeds independently.</p>
     *
     * @param reviewId the ID of the existing review to update
     */
    private void updateReview(long reviewId) {
        float rating = ratingBar.getRating();
        String reviewText = reviewInput.getText().toString().trim();

        if (rating == 0 || reviewText.isEmpty()) {
            Toast.makeText(this, "Please rate and write your review.", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d("EDIT_REVIEW", "Editing reviewId=" + reviewId);

        // PATCH request 1: update stars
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

        // PATCH request 2: update comment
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