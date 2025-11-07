package com.example.androidexample;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    private static final String TAG = "WELCOME_DEBUG";

    private TextView welcomeText;
    private Button friendsBtn, addMoviesBtn, createGroupBtn, profileBtn;
    private ImageView avatarImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        Log.d(TAG, "➡️ Entered WelcomeActivity");

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userId = prefs.getString("USER_ID", null);
        String username = prefs.getString("USERNAME", null);

        if (userId == null) {
            prefs.edit().putString("USER_ID", "1").apply();
            userId = "1";
            Toast.makeText(this, "⚙️ No user session found — using local test user.", Toast.LENGTH_SHORT).show();
            Log.w(TAG, "⚠️ No USER_ID found — defaulting to local test user (ID=1)");
        }

        // connecting to notification websocket
        //if (username != null && !username.isEmpty()) {
          //  String notifUrl = "ws://coms-3090-053.class.las.iastate.edu:8080/notification/" + username;

         //   WebSocketManager wsManager = WebSocketManager.getInstance();
         //   wsManager.setNotificationListener(msg -> runOnUiThread(() -> handleNotification(msg)));
         //   wsManager.connectNotificationSocket(notifUrl);

         //   Log.d("Notification", "Connected to notification socket for " + username);
        //}


        // Link views
        welcomeText = findViewById(R.id.welcome_text);
        friendsBtn = findViewById(R.id.friends_btn);
        addMoviesBtn = findViewById(R.id.movies_btn);
        createGroupBtn = findViewById(R.id.movie_group_btn);
        profileBtn = findViewById(R.id.profile_btn);
        avatarImage = findViewById(R.id.welcome_avatar);

        // Log user info from SharedPreferences
        String usernamePref = prefs.getString("USERNAME", "(not set)");
        String avatarPref = prefs.getString("USER_AVATAR", "avatar1");
        Log.d(TAG, "Loaded from SharedPreferences:");
        Log.d(TAG, "  USER_ID = " + userId);
        Log.d(TAG, "  USERNAME = " + usernamePref);
        Log.d(TAG, "  USER_AVATAR = " + avatarPref);

        // Load avatar
        setAvatarImage(avatarPref);

        // Determine displayed username (Intent overrides SharedPreferences)
        String usernameIntent = getIntent().getStringExtra("USERNAME");
        String finalName = (usernameIntent != null && !usernameIntent.isEmpty())
                ? usernameIntent
                : usernamePref;

        if (finalName != null && !finalName.isEmpty()) {
            welcomeText.setText("Welcome, " + finalName + " 👋");
            Log.d(TAG, "✅ Displaying welcome text for user: " + finalName);
        } else {
            welcomeText.setText("Welcome 👋");
            Log.w(TAG, "⚠️ No username found — showing generic welcome message");
        }

        // Buttons
        createGroupBtn.setOnClickListener(v -> {
            Log.d(TAG, "🧑‍🤝‍🧑 Create Group button clicked");
            startActivity(new Intent(WelcomeActivity.this, GroupCreateActivity.class));
        });

        friendsBtn.setOnClickListener(v -> {
            Log.d(TAG, "👥 Friends button clicked");
            startActivity(new Intent(WelcomeActivity.this, FriendsHome.class));
        });

        addMoviesBtn.setOnClickListener(v -> {
            Log.d(TAG, "🎬 Add Movies button clicked");
            startActivity(new Intent(WelcomeActivity.this, MovieListActivity.class));
        });

        profileBtn.setOnClickListener(v -> {
            Log.d(TAG, "👤 Profile button clicked");
            startActivity(new Intent(WelcomeActivity.this, ProfileActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "🔄 WelcomeActivity resumed — refreshing UI");

        updateWelcomeFromPrefsOrIntent();

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String username = prefs.getString("USERNAME", null);
        String avatarKey = prefs.getString("USER_AVATAR", "avatar1");
        Log.d(TAG, "🔁 Reloading avatar from prefs: " + avatarKey);
        setAvatarImage(avatarKey);

        // connect notification websocket
        if (username != null && !username.isEmpty()) {
            String notifUrl = "ws://coms-3090-053.class.las.iastate.edu:8080/notification/" + username;

            WebSocketManager wsManager = WebSocketManager.getInstance();
            wsManager.setNotificationListener(this::handleNotification);
            wsManager.connectNotificationSocket(notifUrl);

            Log.d("NotificationWS", "🔄 Ensured notification socket connected for " + username);
        }
    }

    private void updateWelcomeFromPrefsOrIntent() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String name = prefs.getString("USERNAME", null);
        Log.d("DEBUG_PREFS", "USERNAME = " + prefs.getString("USERNAME", "none"));
        Log.d("DEBUG_PREFS", "USER_ID  = " + prefs.getString("USER_ID", "none"));


        if (name == null || name.isEmpty()) {
            name = getIntent().getStringExtra("USERNAME");
        }

        if (name != null && !name.isEmpty()) {
            welcomeText.setText("Welcome, " + name + " 👋");
            Log.d(TAG, "✅ Updated welcome text from " +
                    (getIntent().hasExtra("USERNAME") ? "Intent" : "SharedPreferences") +
                    ": " + name);
        } else {
            Log.w(TAG, "⚠️ No username available in prefs or intent");
        }
    }

    private void setAvatarImage(String avatar) {
        Log.d(TAG, "🖼️ Setting avatar image for key: " + avatar);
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
                break;
        }
    }

    private void handleNotification(String msg) {
        Log.d("NotificationDebug", "🔥 Received notification message: " + msg);
        runOnUiThread(() -> {
            Toast.makeText(this, "📨 New friend request from " + msg, Toast.LENGTH_LONG).show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        WebSocketManager.getInstance().disconnectNotificationSocket();
    }


}