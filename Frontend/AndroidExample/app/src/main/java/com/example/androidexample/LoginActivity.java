package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 🔗 Link UI elements
        usernameEditText = findViewById(R.id.login_username_edt);
        passwordEditText = findViewById(R.id.login_password_edt);
        loginButton = findViewById(R.id.login_btn);
        backButton = findViewById(R.id.back_btn);

        // ✅ Login button logic
        loginButton.setOnClickListener(v -> {
            String enteredUsername = usernameEditText.getText().toString().trim();
            String enteredPassword = passwordEditText.getText().toString().trim();

            // Get saved credentials (default to empty)
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            String savedUsername = prefs.getString("USERNAME", "");
            String savedPassword = prefs.getString("PASSWORD", "");

            // If nothing is saved yet
            if (savedUsername.isEmpty() || savedPassword.isEmpty()) {
                Toast.makeText(this, "No account found. Please sign up first.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check credentials
            if (enteredUsername.equals(savedUsername) && enteredPassword.equals(savedPassword)) {
                Toast.makeText(this, "✅ Login successful!", Toast.LENGTH_SHORT).show();

                // 👉 Go to a simple welcome page
                Intent intent = new Intent(LoginActivity.this, WelcomeActivity.class);
                intent.putExtra("USERNAME", enteredUsername);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "❌ Invalid username or password", Toast.LENGTH_SHORT).show();
            }
        });
        backButton.setOnClickListener(v -> {
            // Option 1: Simply finish() to go back to the previous screen
            finish();

            // Option 2: Explicitly go back to MainActivity (if you want)
            // startActivity(new Intent(LoginActivity.this, MainActivity.class));
        });
    }
}