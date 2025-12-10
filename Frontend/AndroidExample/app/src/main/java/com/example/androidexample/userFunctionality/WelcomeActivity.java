package com.example.androidexample.userFunctionality;

import android.app.AlertDialog;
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

import com.example.androidexample.R;
import com.example.androidexample.friends.FriendsHome;
import com.example.androidexample.likedMovies.LikedMoviesActivity;
import com.example.androidexample.lobby.GroupCreateActivity;
import com.example.androidexample.movie.MovieListActivity;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.network.VolleySingleton;
import com.example.androidexample.network.WebSocketManager;
import com.example.androidexample.reviews.UserReviewsActivity;

import java.util.ArrayList;
import java.util.List;

public class WelcomeActivity extends AppCompatActivity {

    private static final String TAG = "WELCOME_DEBUG";

    private TextView welcomeText;
    private Button friendsBtn, addMoviesBtn, createGroupBtn;
    private ImageView avatarImage;
    private ImageButton notifBtn, profileMenuBtn;
    private PopupWindow notifPopup;
    private PopupWindow profilePopup;
    private View blurBg;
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

        profileMenuBtn = findViewById(R.id.btn_profile_menu);
        avatarImage = findViewById(R.id.welcome_avatar);
        notifBtn = findViewById(R.id.btn_notifications);

        // Load avatar from SharedPreferences
        String avatarPref = prefs.getString("USER_AVATAR", "avatar1");
        Log.d(TAG, "Loaded from SharedPreferences: USER_AVATAR = " + avatarPref);
        setAvatarImage(avatarPref);

        Animation floatAnim = AnimationUtils.loadAnimation(this, R.anim.avatar_float);
        avatarImage.startAnimation(floatAnim);

        // Username setup
        String usernameIntent = getIntent().getStringExtra("USERNAME");
        String finalName = (usernameIntent != null && !usernameIntent.isEmpty())
                ? usernameIntent
                : username;

        if (finalName != null && !finalName.isEmpty()) {
            welcomeText.setText("Welcome, " + finalName + " 👋");
        } else {
            welcomeText.setText("Welcome 👋");
        }

        // MAIN BUTTONS
        createGroupBtn.setOnClickListener(v ->
                startActivity(new Intent(WelcomeActivity.this, GroupCreateActivity.class)));

        friendsBtn.setOnClickListener(v ->
                startActivity(new Intent(WelcomeActivity.this, FriendsHome.class)));

        addMoviesBtn.setOnClickListener(v ->
                startActivity(new Intent(WelcomeActivity.this, MovieListActivity.class)));

        // PROFILE DROPDOWN
        profileMenuBtn.setOnClickListener(this::showProfileDropdown);

        // Notifications
        notifBtn.setOnClickListener(v -> {
            if (notifPopup != null && notifPopup.isShowing()) {
                notifPopup.dismiss();
            } else {
                showNotificationPopup(v);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String avatarKey = prefs.getString("USER_AVATAR", "avatar1");
        setAvatarImage(avatarKey);

        String username = prefs.getString("USERNAME", null);
        if (username != null && !username.isEmpty()) {

            WebSocketManager.getInstance().disconnectNotificationSocket();
            String notifUrl = "ws://coms-3090-053.class.las.iastate.edu:8080/notification/" + username;

            WebSocketManager wsManager = WebSocketManager.getInstance();
            wsManager.setNotificationListener(this::handleNotification);
            wsManager.connectNotificationSocket(notifUrl);
        }
    }

    // PROFILE DROPDOWN LOGIC
    private void showProfileDropdown(View anchor) {

        if (profilePopup != null && profilePopup.isShowing()) {
            profilePopup.dismiss();
            blurBg.setVisibility(View.GONE);
            return;
        }

        blurBg = findViewById(R.id.blur_background);
        blurBg.setVisibility(View.VISIBLE);

        View popupView = getLayoutInflater().inflate(R.layout.profile_dropdown, null);

        profilePopup = new PopupWindow(
                popupView,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                true
        );

        profilePopup.setElevation(20);
        profilePopup.showAsDropDown(anchor, -40, 12);

        popupView.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.profile_dropdown_anim)
        );

        blurBg.setOnClickListener(v -> {
            profilePopup.dismiss();
            blurBg.setVisibility(View.GONE);
        });

        profilePopup.setOnDismissListener(() -> blurBg.setVisibility(View.GONE));

        popupView.findViewById(R.id.drop_view_info).setOnClickListener(v -> {
            startActivity(new Intent(this, AccountInfoActivity.class));
            profilePopup.dismiss();
        });

        popupView.findViewById(R.id.drop_view_reviews).setOnClickListener(v -> {
            startActivity(new Intent(this, UserReviewsActivity.class));
            profilePopup.dismiss();
        });

        popupView.findViewById(R.id.drop_liked_movies).setOnClickListener(v -> {
            startActivity(new Intent(this, LikedMoviesActivity.class));
            profilePopup.dismiss();
        });

        popupView.findViewById(R.id.drop_update_info).setOnClickListener(v -> {
            startActivity(new Intent(this, UpdateInfoActivity.class));
            profilePopup.dismiss();
        });

        popupView.findViewById(R.id.drop_logout).setOnClickListener(v -> {
            logoutUser();
            profilePopup.dismiss();
        });

        popupView.findViewById(R.id.drop_delete_account).setOnClickListener(v -> {
            deleteAccount();
            profilePopup.dismiss();
        });
    }

    // LOGOUT + DELETE
    private void logoutUser() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        prefs.edit().clear().apply();

        // Optionally disconnect any sockets
        WebSocketManager.getInstance().disconnectNotificationSocket();

        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Show confirm dialog and call backend to delete the account.
     */
    private void deleteAccount() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userId = prefs.getString("USER_ID", null);

        if (userId == null) {
            Toast.makeText(this, "No user ID found for deletion.", Toast.LENGTH_LONG).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete account?")
                .setMessage("This will permanently delete your account, liked movies, and reviews. This cannot be undone.")
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Delete", (dialog, which) -> performAccountDelete(userId))
                .show();
    }

    /**
     * Actually sends the DELETE request to the server.
     */
    private void performAccountDelete(String userId) {
        String url = ApiConfig.DELETE_USER  + userId;

        Log.d(TAG, "Deleting account with URL: " + url);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                response -> {
                    Log.d(TAG, "Account deletion response: " + response);

                    // Clear local session
                    SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                    prefs.edit().clear().apply();

                    // Disconnect any sockets
                    WebSocketManager.getInstance().disconnectNotificationSocket();

                    Toast.makeText(this, "Account deleted.", Toast.LENGTH_LONG).show();

                    // Kick back to login
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                },
                error -> {
                    Log.e(TAG, "Account deletion failed", error);
                    Toast.makeText(this, "Failed to delete account. Please try again.", Toast.LENGTH_LONG).show();
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    // AVATAR + NOTIFICATION LOGIC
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
                break;
        }
    }

    private void handleNotification(String msg) {
        runOnUiThread(() ->  {
            notifList.add(msg);
            Toast.makeText(this, "📨 New friend request from " + msg, Toast.LENGTH_LONG).show();

            if (notifPopup != null && notifPopup.isShowing()) {
                updateNotificationPopup();
            }
        });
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
    }
}