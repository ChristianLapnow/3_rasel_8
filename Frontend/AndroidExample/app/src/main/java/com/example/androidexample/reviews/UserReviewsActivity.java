package com.example.androidexample.reviews;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.example.androidexample.R;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.network.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class UserReviewsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ReviewAdapter adapter;
    private Button backBtn;
    private ArrayList<ReviewItem> reviews = new ArrayList<>();

    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_reviews);

        recyclerView = findViewById(R.id.reviews_recycler);
        backBtn = findViewById(R.id.back_btn);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReviewAdapter(
                this, // context
                reviews, // ArrayList<ReviewItem>
                new ReviewAdapter.ReviewClickListener() {
                    @Override
                    public void onEditReview(ReviewItem review) {
                        Intent editIntent = new Intent(UserReviewsActivity.this, WriteReviewActivity.class);
                        editIntent.putExtra("REVIEW_ID", review.getReviewId());
                        editIntent.putExtra("movieTitle", review.getMovieTitle());
                        editIntent.putExtra("STARS", review.getStars());
                        editIntent.putExtra("COMMENT", review.getComment());
                        startActivity(editIntent);
                    }

                    @Override
                    public void onDeleteReview(ReviewItem review) {
                        deleteReview(review.getReviewId());
                    }
                }
        );
        recyclerView.setAdapter(adapter);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = Long.parseLong(prefs.getString("USER_ID", "0"));

        fetchUserReviews();

        backBtn.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchUserReviews();
    }

    private void fetchUserReviews() {
        String url = ApiConfig.GET_REVIEWS_BY_USER + userId;
        Log.d("REVIEWS", "Fetching from: " + url);

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    reviews.clear();
                    parseReviews(response);
                    adapter.notifyDataSetChanged();
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to load reviews", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(req);
    }

    private void parseReviews(JSONArray arr) {
        for (int i = 0; i < arr.length(); i++) {
            try {
                JSONObject reviewObj = arr.getJSONObject(i);

                long reviewId = reviewObj.optLong("id", 0);
                JSONObject movieObj = reviewObj.optJSONObject("movie");

                String movieTitle = (movieObj != null)
                        ? movieObj.optString("title", "Unknown Movie")
                        : "Unknown Movie";

                int stars = reviewObj.optInt("stars", 0);
                String comment = reviewObj.optString("comment", "");

                reviews.add(new ReviewItem(reviewId, movieTitle, stars, comment));

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void deleteReview(long reviewId) {
        String url = ApiConfig.DELETE_REVIEW_BY_ID + reviewId;

        com.android.volley.toolbox.JsonObjectRequest req = new com.android.volley.toolbox.JsonObjectRequest(
                com.android.volley.Request.Method.DELETE,
                url,
                null,
                resp -> {
                    Toast.makeText(this, "Review deleted", Toast.LENGTH_SHORT).show();
                    fetchUserReviews(); // refresh list
                },
                err -> {
                    err.printStackTrace();
                    Toast.makeText(this, "Failed to delete review", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(req);
    }
}