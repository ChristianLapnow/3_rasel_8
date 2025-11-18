package com.example.androidexample;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import java.util.ArrayList;
import java.util.List;

public class WelcomeActivity extends AppCompatActivity {

    private static final String TAG = "WELCOME_DEBUG";

    private TextView welcomeText;
    private Button friendsBtn, addMoviesBtn, createGroupBtn, profileBtn;
    private ImageView avatarImage;
    private ImageButton notifBtn;
    private PopupWindow notifPopup;
    private List<String> notifList = new ArrayList<>();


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

        // Link UI Elements
        welcomeText = findViewById(R.id.welcome_text);
        friendsBtn = findViewById(R.id.friends_btn);
        addMoviesBtn = findViewById(R.id.movies_btn);
        createGroupBtn = findViewById(R.id.movie_group_btn);
        profileBtn = findViewById(R.id.profile_btn);
        avatarImage = findViewById(R.id.welcome_avatar);
        notifBtn = findViewById(R.id.btn_notifications);

        // Load avatar from SharedPreferences (this is the fix)
        String avatarPref = prefs.getString("USER_AVATAR", "avatar1");
        Log.d(TAG, "Loaded from SharedPreferences: USER_AVATAR = " + avatarPref);
        setAvatarImage(avatarPref);

        Animation floatAnim = AnimationUtils.loadAnimation(this, R.anim.avatar_float);
        avatarImage.startAnimation(floatAnim);

        // Determine displayed username (Intent overrides SharedPreferences)
        String usernameIntent = getIntent().getStringExtra("USERNAME");
        String finalName = (usernameIntent != null && !usernameIntent.isEmpty())
                ? usernameIntent
                : username;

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

        notifBtn.setOnClickListener(v -> {
            // for showing notifications
            if (notifPopup != null && notifPopup.isShowing()) {
                notifPopup.dismiss();
            } else {
                showNotificationPopup(v); // always rebuilds fresh
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "🔄 WelcomeActivity resumed — refreshing UI");

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String avatarKey = prefs.getString("USER_AVATAR", "avatar1");
        Log.d(TAG, "🔁 Reloading avatar from prefs: " + avatarKey);
        setAvatarImage(avatarKey);

        String username = prefs.getString("USERNAME", null);
        if (username != null && !username.isEmpty()) {
            WebSocketManager.getInstance().disconnectNotificationSocket(); // disconnect from previous websocket if one
            String notifUrl = "ws://coms-3090-053.class.las.iastate.edu:8080/notification/" + username;

            WebSocketManager wsManager = WebSocketManager.getInstance();
            wsManager.setNotificationListener(this::handleNotification);
            wsManager.connectNotificationSocket(notifUrl);

            Log.d("NotificationWS", "🔄 Reconnected notification socket connected for " + username);
        }
    }
    private void fetchUserFromBackend(String userId) {
        String url = ApiConfig.GET_USERS + userId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    String avatar = response.optString("avatarUrl", "avatar1");
                    Log.d(TAG, "✅ Fetched avatar from backend: " + avatar);

                    SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                    prefs.edit().putString("USER_AVATAR", avatar).apply();
                    setAvatarImage(avatar);
                },
                error -> {
                    Log.e(TAG, "❌ Failed to fetch user info", error);
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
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
        runOnUiThread(() ->  {
            notifList.add(msg);
            Toast.makeText(this, "📨 New friend request from " + msg, Toast.LENGTH_LONG).show();

            // update notification popup if showing
            if (notifPopup != null && notifPopup.isShowing()) {
                updateNotificationPopup();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        WebSocketManager.getInstance().disconnectNotificationSocket();
    }

    private void showNotificationPopup(View anchor) {

        View popupView = getLayoutInflater().inflate(R.layout.popup_notifications, null);
        LinearLayout notifContainer = popupView.findViewById(R.id.notifications_list);

        notifContainer.removeAllViews();
        for (String n : notifList) {
            TextView tv = new TextView(this);
            tv.setText("• " + n);
            tv.setTextSize(15);
            tv.setPadding(4, 6, 4, 6);
            notifContainer.addView(tv);
        }

        notifPopup = new PopupWindow(
                popupView,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                true
        );

        notifPopup.setElevation(10);
        notifPopup.showAsDropDown(anchor, 0, 20);
    }

    private void updateNotificationPopup() {
        runOnUiThread(() -> {
            if (notifPopup == null || !notifPopup.isShowing()) return;

            View popupView = notifPopup.getContentView();
            LinearLayout notifContainer = popupView.findViewById(R.id.notifications_list);

            notifContainer.removeAllViews();

            for (String n : notifList) {
                TextView tv = new TextView(this);
                tv.setText("• " + n);
                tv.setTextSize(15);
                tv.setPadding(4, 6, 4, 6);
                notifContainer.addView(tv);
            }
        });
    }

}

