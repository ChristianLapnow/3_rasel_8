package com.example.androidexample.userFunctionality;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.R;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.network.VolleySingleton;

import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class UpdateInfoActivity extends AppCompatActivity {

    private EditText newUsernameEditText, newPasswordEditText;
    private Button saveButton, cancelButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_info);

        newUsernameEditText = findViewById(R.id.update_username_edt);
        newPasswordEditText = findViewById(R.id.update_password_edt);
        saveButton = findViewById(R.id.save_info_btn);
        cancelButton = findViewById(R.id.cancel_btn);

        saveButton.setOnClickListener(v -> updateUserInfo());
        cancelButton.setOnClickListener(v -> finish());
    }

    private void updateUserInfo() {
        String newUsername = newUsernameEditText.getText().toString().trim();
        String newPassword = newPasswordEditText.getText().toString().trim();

        if (newUsername.isEmpty() || newPassword.isEmpty()) {
            Toast.makeText(this, "Please fill out both fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String token = prefs.getString("TOKEN", "");
        String userId = prefs.getString("USER_ID", ""); // <-- store this at login

        if (userId.isEmpty()) {
            Toast.makeText(this, "Missing user id. Log in again.", Toast.LENGTH_LONG).show();
            return;
        }

        // API call is a PUT at url: /api/users/updateInfo/{id}
        String url = ApiConfig.UPDATE_USER + userId;

        // Build JSON body to send for request
        JSONObject body = new JSONObject();
        try {
            body.put("name", newUsername);
            body.put("password", newPassword);
        } catch (Exception ignored) {}

        // Locks the save button from being pressed again until the request is processed or an error occurs
        saveButton.setEnabled(false);

        // API request
        StringRequest req = new StringRequest(
                Request.Method.PUT,
                url,
                response -> {
                    // Update local cache only after success
                    prefs.edit()
                            .putString("USERNAME", newUsername)
                            .apply();

                    Toast.makeText(this, "✅ Info updated", Toast.LENGTH_SHORT).show();
                    // Brings user back to welcome page
                    startActivity(new Intent(UpdateInfoActivity.this, WelcomeActivity.class));
                    finish();
                },
                error -> {
                    saveButton.setEnabled(true);
                    String msg = "⚠️ Update failed";
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        msg += ": " + new String(error.networkResponse.data, StandardCharsets.UTF_8);
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    error.printStackTrace();
                }
        ) {
            @Override
            public byte[] getBody() throws AuthFailureError {
                return body.toString().getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=UTF-8";
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Accept", "*/*");
                headers.put("Content-Type", "application/json; charset=UTF-8");
                if (token != null && !token.isEmpty()) {
                    headers.put("Authorization", "Bearer " + token);
                }
                return headers;
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(req);
    }
}


