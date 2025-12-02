package com.example.androidexample.userFunctionality;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.R;
import com.example.androidexample.likedMovies.LikedMoviesActivity;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.network.VolleySingleton;
import com.example.androidexample.reviews.UserReviewsActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ProfileActivity extends AppCompatActivity {

    private Button viewAccountBtn;
    private Button updateInfoBtn;
    private Button logoutBtn;
    private Button deleteAccountBtn;
    private Button viewReviewsBtn;
    private Button likedMoviesBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // 🧭 Enable back arrow in the ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Profile");
        }

        // 🔗 Link UI elements
        viewAccountBtn = findViewById(R.id.view_account_btn);
        viewReviewsBtn = findViewById(R.id.view_reviews_btn);
        updateInfoBtn = findViewById(R.id.update_info_btn);
        logoutBtn = findViewById(R.id.logout_btn);
        deleteAccountBtn = findViewById(R.id.delete_account_btn);
        likedMoviesBtn = findViewById(R.id.btn_liked_movies);

        // 🧠 Retrieve stored user info
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String username = prefs.getString("USERNAME", "");
        String userId = prefs.getString("USER_ID", null);

        // ✅ Safety fallback (for local testing)
        if (userId == null || userId.isEmpty()) {
            prefs.edit().putString("USER_ID", "1").apply();
            userId = "1";
            Toast.makeText(this, "⚙️ No user session found — using local test user.", Toast.LENGTH_SHORT).show();
        }

        // Make final copy for inner lambdas
        final String currentUserId = userId;

        // 👤 View Account Info
        viewAccountBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, AccountInfoActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        // ⭐ View Reviews
        viewReviewsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, UserReviewsActivity.class);
            startActivity(intent);
        });

        // 🎬 View Liked Movies (new feature)
        likedMoviesBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, LikedMoviesActivity.class);
            intent.putExtra("userId", Long.parseLong(currentUserId)); // pass user ID to fetch liked movies
            startActivity(intent);
        });

        // ✏️ Update Info
        updateInfoBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, UpdateInfoActivity.class);
            startActivity(intent);
        });

        // 🚪 Logout
        logoutBtn.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        // 🗑 Delete Account (uses API)
        deleteAccountBtn.setOnClickListener(v -> showDeleteDialog(currentUserId));
    }

    // 🧭 Handle ActionBar back arrow behavior
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed(); // Go back to WelcomeActivity
        return true;
    }

    // ⚠️ Confirm account deletion
    private void showDeleteDialog(String userId) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete account?")
                .setMessage("This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteAccount(userId))
                .setNegativeButton("Cancel", null)
                .show();
    }

    // 🗑 API call for deleting account
    private void deleteAccount(String userId) {
        if (userId == null || userId.isEmpty()) {
            Toast.makeText(this, "UserID not found", Toast.LENGTH_LONG).show();
            return;
        }

        String url = ApiConfig.DELETE_USER + userId;
        android.util.Log.d("DeleteAccount", "Deleting user with ID=" + userId + ", URL=" + url);

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                response -> {
                    Toast.makeText(this, "Account deleted successfully", Toast.LENGTH_SHORT).show();
                    getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().clear().apply();
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                },
                error -> {
                    Toast.makeText(this, "Delete failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    android.util.Log.e("DeleteAccount", "Error deleting account", error);
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(req);
    }

    public void goBack(View v) {
        finish(); // closes ProfileActivity and returns to WelcomeActivity
    }
}
