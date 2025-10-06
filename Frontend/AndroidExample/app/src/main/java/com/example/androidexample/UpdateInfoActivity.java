package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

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

        saveButton.setOnClickListener(v -> {
            String newUsername = newUsernameEditText.getText().toString().trim();
            String newPassword = newPasswordEditText.getText().toString().trim();

            if (newUsername.isEmpty() || newPassword.isEmpty()) {
                Toast.makeText(this, "Please fill out both fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ Save new credentials
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            prefs.edit()
                    .putString("USERNAME", newUsername)
                    .putString("PASSWORD", newPassword)
                    .apply();

            Toast.makeText(this, "Information updated!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(UpdateInfoActivity.this, WelcomeActivity.class));
            finish();
        });

        cancelButton.setOnClickListener(v -> finish());
    }
}


