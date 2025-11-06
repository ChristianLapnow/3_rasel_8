package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class UserReviewsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ReviewAdapter adapter;
    private Button backBtn;
    private List<ReviewItem> reviews = new ArrayList<>();
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_reviews);

        recyclerView = findViewById(R.id.reviews_recycler);
        backBtn = findViewById(R.id.back_btn);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReviewAdapter(reviews);
        recyclerView.setAdapter(adapter);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = Long.parseLong(prefs.getString("USER_ID", "0"));

        fetchUserReviews();

        backBtn.setOnClickListener(v -> finish());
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
                JSONObject movieObj = reviewObj.getJSONObject("movie");

                String movieTitle = movieObj.optString("title", "Unknown Movie");
                int stars = reviewObj.optInt("stars", 0);
                String comment = reviewObj.optString("comment", "");

                reviews.add(new ReviewItem(movieTitle, stars, comment));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
