package com.example.androidexample;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    private TextView welcomeText;
    private Button friendsBtn;
    private Button addMoviesBtn;
    private Button createGroupBtn;
    private Button profileBtn;
    private ImageView avatarImage; // ✅ avatar view reference

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        // ✅ Ensure user is logged in before continuing
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userId = prefs.getString("USER_ID", null);

        if (userId == null) {
            // Fallback for local testing
            prefs.edit().putString("USER_ID", "1").apply();
            userId = "1";
            Toast.makeText(this, "⚙️ No user session found — using local test user.", Toast.LENGTH_SHORT).show();
        }

        // Link views from XML
        welcomeText = findViewById(R.id.welcome_text);
        friendsBtn = findViewById(R.id.friends_btn);
        addMoviesBtn = findViewById(R.id.add_movies_btn);
        createGroupBtn = findViewById(R.id.create_group_btn);
        profileBtn = findViewById(R.id.profile_btn);
        avatarImage = findViewById(R.id.welcome_avatar); // ✅ link avatar ImageView

        // ✅ Load avatar from SharedPreferences as STRING
        String avatarKey = prefs.getString("USER_AVATAR", "avatar1");
        setAvatarImage(avatarKey);

        // ✅ Show username
        String username = getIntent().getStringExtra("USERNAME");
        if (username != null && !username.isEmpty()) {
            welcomeText.setText("Welcome, " + username + " 👋");
        } else {
            String name = prefs.getString("USERNAME", null);
            if (name != null && !name.isEmpty()) {
                welcomeText.setText("Welcome, " + name + " 👋");
            } else {
                welcomeText.setText("Welcome 👋");
            }
        }

        // 🎬 Create Group button
        createGroupBtn.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, GroupCreateActivity.class);
            startActivity(intent);
        });

        // 👥 Friends Home
        friendsBtn.setOnClickListener(v -> {
            startActivity(new Intent(WelcomeActivity.this, FriendsHome.class));
        });

        // 🎞 Add Movies
        addMoviesBtn.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, MovieListActivity.class);
            startActivity(intent);
        });

        // 👤 Profile Page
        profileBtn.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateWelcomeFromPrefsOrIntent();

        // ✅ also reload avatar in case user changes it later
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String avatarKey = prefs.getString("USER_AVATAR", "avatar1");
        setAvatarImage(avatarKey);
    }

    private void updateWelcomeFromPrefsOrIntent() {
        String name = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                .getString("USERNAME", null);

        if (name == null || name.isEmpty()) {
            name = getIntent().getStringExtra("USERNAME");
        }

        if (name != null && !name.isEmpty()) {
            welcomeText.setText("Welcome, " + name + " 👋");
        }
    }

    // ✅ Convert avatar string to drawable
    private void setAvatarImage(String avatar) {
        switch (avatar) {
            case "avatar2":
                avatarImage.setImageResource(R.drawable.avatar2);
                break;
            case "avatar3":
                avatarImage.setImageResource(R.drawable.avatar3);
                break;
            case "avatar4":
                avatarImage.setImageResource(R.drawable.avatar4);
                break;
            default:
                avatarImage.setImageResource(R.drawable.avatar1);
        }
    }
}
