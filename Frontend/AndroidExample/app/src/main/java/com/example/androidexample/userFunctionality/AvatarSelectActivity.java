package com.example.androidexample.userFunctionality;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.R;
import com.example.androidexample.network.ApiConfig;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class AvatarSelectActivity extends AppCompatActivity {

    private static final String TAG = "AVATAR_DEBUG";

    ImageView avatar1, avatar2, avatar3, avatar4;
    Button continueBtn;
    String selectedAvatar = "";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.avatar_select);

        avatar1 = findViewById(R.id.avatar_1);
        avatar2 = findViewById(R.id.avatar_2);
        avatar3 = findViewById(R.id.avatar_3);
        avatar4 = findViewById(R.id.avatar_4);
        continueBtn = findViewById(R.id.continue_btn);

        avatar1.setOnClickListener(v -> select("avatar1", avatar1));
        avatar2.setOnClickListener(v -> select("avatar2", avatar2));
        avatar3.setOnClickListener(v -> select("avatar3", avatar3));
        avatar4.setOnClickListener(v -> select("avatar4", avatar4));

        continueBtn.setOnClickListener(v -> {
            if (selectedAvatar.isEmpty()) {
                show("Select an avatar first!");
                return;
            }
            saveAndSendToBackend();
        });
    }

    private void select(String avatar, ImageView iv) {
        selectedAvatar = avatar;
        Log.d(TAG, "🎨 Avatar selected: " + avatar);

        // Reset all highlights
        avatar1.setBackgroundColor(Color.TRANSPARENT);
        avatar2.setBackgroundColor(Color.TRANSPARENT);
        avatar3.setBackgroundColor(Color.TRANSPARENT);
        avatar4.setBackgroundColor(Color.TRANSPARENT);

        // Highlight selected
        iv.setBackgroundColor(Color.parseColor("#FFB300"));
        show("Avatar selected!");
    }

    private void saveAndSendToBackend() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userId = prefs.getString("USER_ID", null);
        String username = prefs.getString("USERNAME", "Unknown");
        String email = prefs.getString("EMAIL", "placeholder@email.com");

        if (userId == null) {
            show("User ID not found. Login again.");
            Log.e(TAG, "❌ No USER_ID found in SharedPreferences");
            return;
        }

        try {
            JSONObject userObj = new JSONObject();
            userObj.put("id", Integer.parseInt(userId));
            userObj.put("name", username);
            userObj.put("email", email);
            userObj.put("admin", false);
            userObj.put("manager", false);
            userObj.put("password", "");
            userObj.put("avatarUrl", selectedAvatar);

            JSONObject payload = new JSONObject();
            payload.put("user", userObj);
            payload.put("newAvatarUrl", selectedAvatar); // ✅ correct key per Swagger

            String url = ApiConfig.SET_AVATAR_URL;
            Log.d(TAG, "➡️ PATCH " + url);
            Log.d(TAG, "Payload: " + payload.toString());

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.PATCH,
                    url,
                    payload,
                    response -> {
                        Log.d(TAG, "✅ Avatar update success: " + response);
                        prefs.edit().putString("USER_AVATAR", selectedAvatar).apply();
                        show("Avatar updated successfully!");

                        Intent intent = new Intent(this, WelcomeActivity.class);
                        intent.putExtra("USERNAME", username);
                        startActivity(intent);
                        finish();
                    },
                    error -> {
                        Log.e(TAG, "❌ Avatar update failed", error);
                        if (error.networkResponse != null) {
                            int statusCode = error.networkResponse.statusCode;
                            String data = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                            Log.e(TAG, "Error Code: " + statusCode);
                            Log.e(TAG, "Error Body: " + data);
                        } else {
                            Log.e(TAG, "Network error: " + error.getMessage());
                        }
                        show("Failed to update avatar — backend unreachable or invalid request.");
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json; charset=UTF-8");
                    return headers;
                }
            };

            Volley.newRequestQueue(this).add(request);

        } catch (Exception e) {
            Log.e(TAG, "💥 Exception in saveAndSendToBackend", e);
            show("Error: " + e.getMessage());
        }
    }

    private void show(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        Log.d(TAG, "TOAST: " + msg);
    }
}
