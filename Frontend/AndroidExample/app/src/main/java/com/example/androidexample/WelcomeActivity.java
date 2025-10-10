package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class WelcomeActivity extends AppCompatActivity {

    private TextView welcomeText;
    private Button FriendsBtn;
    private Button addMoviesBtn;
    private Button deleteAccountBtn;
    private Button viewAccountBtn;
    private Button updateInfoBtn;
    private Button logoutBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        // Link views from XML
        welcomeText   = findViewById(R.id.welcome_text);
        FriendsBtn = findViewById(R.id.friends_btn);
        addMoviesBtn  = findViewById(R.id.add_movies_btn);
        deleteAccountBtn = findViewById(R.id.delete_account_btn);
        viewAccountBtn = findViewById(R.id.view_account_btn);
        updateInfoBtn = findViewById(R.id.update_info_btn);
        logoutBtn = findViewById(R.id.logout_btn);

        // Show username on welcome
        String username = getIntent().getStringExtra("USERNAME");
        if (username != null && !username.isEmpty()) {
            welcomeText.setText("Welcome, " + username + " 👋");
        }

        // Go to Friends Home page
        FriendsBtn.setOnClickListener(v -> {
            startActivity(new Intent(WelcomeActivity.this, FriendsHome.class));
        });

        // Go to MovieListActivity
        addMoviesBtn.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, MovieListActivity.class);
            startActivity(intent);
        });

        // delete account button prompts user for confirmation before deleting the account
        deleteAccountBtn.setOnClickListener(v -> {
            showDeleteDialog();
        });
        // viewing the account gets the username
        viewAccountBtn.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, AccountInfoActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });
        // update info button
        updateInfoBtn.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, UpdateInfoActivity.class);
            startActivity(intent);
        });
        // logging out of account logs out of user and goes back to the main homepage
        logoutBtn.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();  // removes all keys and values in this SharedPreferences file
            editor.apply();

            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            startActivity(intent); // goes back to main homepage
        });
    }

    // For updating the username when returning to screen
    @Override
    protected void onResume() {
        super.onResume();
        // Always refresh when returning from UpdateInfoActivity
        updateWelcomeFromPrefsOrIntent();
    }

    private void updateWelcomeFromPrefsOrIntent() {
        String name = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                .getString("USERNAME", null);
        if (name == null || name.isEmpty()) {
            // Fallback once if prefs not set yet
            name = getIntent().getStringExtra("USERNAME");
        }
        if (name != null && !name.isEmpty()) {
            welcomeText.setText("Welcome, " + name + " 👋");
        }
    }

    //Gives a popup that requires the user to confirm that they want to delete their account
    private void showDeleteDialog() {
        //user ID for deleting account, this is temp solution till connect to backend
        String userID = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                .getString("USER_ID", null);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete account?")
                .setMessage("This action cannot be undone")
                .setPositiveButton("Delete", (dialog, which) -> deleteAccount(userID))
                .setNegativeButton("Cancel", null)
                .show();
    }

    // API call to delete account
    private void deleteAccount(String userID) {
        if (userID == null || userID.isEmpty()) {
            Toast.makeText(this, "UserID not found", Toast.LENGTH_LONG).show();
            return;
        }

        String url = ApiConfig.DELETE_USER + userID;

        //log for debugging
        android.util.Log.d("Delete", "Deleting userId=" + userID + " url=" + url);

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                response -> {
                    Toast.makeText(this, "Account deleted", Toast.LENGTH_SHORT).show();
                    //clear local session
                    getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().clear().apply();
                    //navagate back to main page
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                },
                error -> Toast.makeText(this, "Delete failed", Toast.LENGTH_LONG).show()
        );

        VolleySingleton.getInstance(this).addToRequestQueue(req);
    }
}
