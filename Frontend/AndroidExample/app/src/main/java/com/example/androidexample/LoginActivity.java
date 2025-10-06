package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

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

        // ✅ Login button logic with backend
        loginButton.setOnClickListener(v -> loginUser());

        // 🔙 Back button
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

        com.android.volley.toolbox.StringRequest request =
                new com.android.volley.toolbox.StringRequest(
                        Request.Method.GET,
                        url,
                        response -> {
                            // If your server returns a token string, save it:
                            getSharedPreferences("UserPrefs", MODE_PRIVATE)
                                    .edit()
                                    .putString("TOKEN", response)
                                    .putString("USERNAME", username)
                                    .apply();

                            Toast.makeText(this, "✅ Login successful!", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(LoginActivity.this, WelcomeActivity.class);
                            intent.putExtra("USERNAME", username);
                            startActivity(intent);
                            finish();
                        },
                        error -> {
                            Toast.makeText(this, "⚠️ Login failed. Check credentials or network.", Toast.LENGTH_LONG).show();
                            error.printStackTrace();
                        }
                );

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }
}
