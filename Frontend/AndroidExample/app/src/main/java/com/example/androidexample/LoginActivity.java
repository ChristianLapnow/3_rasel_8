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

    // Called when the user presses the login button and tried to login with an entered username and password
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

        // GET + query params; expect full user JSON back
        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null, // no body for GET
                response -> {
                    // Get userId from the response
                    String userId = response.optString("id", null);
                    // checks if the response for id is actually an int (we should remove this later)
                    if (userId == null) {
                        int idInt = response.optInt("id", -1);
                        if (idInt != -1) userId = String.valueOf(idInt);
                    }

                    String name = response.optString("name", username);
                    String email = response.optString("email", ""); // right now the email isn't used anywhere

                    if (userId == null) {
                        Toast.makeText(this, "No user id in response", Toast.LENGTH_LONG).show();
                        return;
                    }

                    // Save to prefs - ✅ ALSO SAVE PASSWORD HERE
                    getSharedPreferences("UserPrefs", MODE_PRIVATE)
                            .edit()
                            .putString("USER_ID", userId)
                            .putString("USERNAME", name)
                            .putString("PASSWORD", password) // ✅ Added this so it shows in AccountInfo
                            .putString("EMAIL", email)
                            .apply();

                    Toast.makeText(this, "✅ Login successful!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, WelcomeActivity.class);
                    intent.putExtra("USERNAME", name);
                    startActivity(intent);
                    finish();
                },
                error -> {
                    String msg;

                    if (error.networkResponse == null) {
                        // No response = server unreachable or network problem
                        msg = "⚠️ Cannot reach server. Please check your internet or try again later.";
                    } else {
                        int statusCode = error.networkResponse.statusCode;
                        if (statusCode >= 500) {
                            // Server returned a 5xx error
                            msg = "⚠️ Server is currently down or not responding. Please try again later.";
                        } else if (statusCode == 404) {
                            msg = "⚠️ Login service not found (404). Please contact support.";
                        } else {
                            msg = "⚠️ Login failed. Check credentials or network.";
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
}