package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usernameEditText = findViewById(R.id.login_username_edt);
        passwordEditText = findViewById(R.id.login_password_edt);
        loginButton = findViewById(R.id.login_btn);
        backButton = findViewById(R.id.back_btn);

        // Login button logic
        loginButton.setOnClickListener(v -> loginUser());

        // Back button logic
        backButton.setOnClickListener(v -> finish());
    }

    private void loginUser() {
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter both fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Build URL: /api/users/login?username=...&password=...
        String url = android.net.Uri.parse(ApiConfig.LOGIN_URL)
                .buildUpon()
                .appendQueryParameter("username", username)
                .appendQueryParameter("password", password)
                .build()
                .toString();

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> handleLoginSuccess(response, password),
                error -> {
                    String msg;
                    if (error.networkResponse == null) {
                        msg = "⚠️ Cannot reach server. Please check your internet or try again later.";
                    } else {
                        int statusCode = error.networkResponse.statusCode;
                        if (statusCode >= 500) {
                            msg = "⚠️ Server error (" + statusCode + ")";
                        } else if (statusCode == 404) {
                            msg = "⚠️ Login service not found (404).";
                        } else {
                            msg = "⚠️ Login failed. Check credentials.";
                            if (error.networkResponse.data != null) {
                                msg += " " + new String(error.networkResponse.data);
                            }
                        }
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    error.printStackTrace();
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Accept", "application/json");
                return headers;
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(req);
    }

    private void handleLoginSuccess(JSONObject response, String password) {
        try {
            // Extract values safely
            long userId = response.optLong("id", -1);
            String name = response.optString("name", usernameEditText.getText().toString().trim());
            String email = response.optString("email", "");

            if (userId == -1) {
                Toast.makeText(this, "❌ Invalid user data from server", Toast.LENGTH_LONG).show();
                return;
            }

            // "Unified" Shared prefs was different from signup and others, so switching back to UserPrefs
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            prefs.edit().clear().apply();
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("USER_ID", String.valueOf(userId));
            editor.putString("USERNAME", name);
            editor.putString("EMAIL", email);
            editor.putString("PASSWORD", password);
            editor.apply();


            Toast.makeText(this, "✅ Login successful!", Toast.LENGTH_SHORT).show();

            // Move to Welcome screen
            Intent intent = new Intent(LoginActivity.this, WelcomeActivity.class);
            intent.putExtra("USERNAME", name);
            startActivity(intent);
            finish();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error parsing server response", Toast.LENGTH_SHORT).show();
        }
    }
}
