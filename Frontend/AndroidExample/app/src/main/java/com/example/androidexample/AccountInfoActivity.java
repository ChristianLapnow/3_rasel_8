package com.example.androidexample;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class AccountInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_info);

        TextView usernameText = findViewById(R.id.usernameText);
        TextView passwordText = findViewById(R.id.passwordText);
        TextView friendsText = findViewById(R.id.friendsText);
        Button backButton = findViewById(R.id.back_btn);

        // 🔑 Get saved user info from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String savedUsername = prefs.getString("USERNAME", "N/A");
        String savedPassword = prefs.getString("PASSWORD", "N/A");

        // 🖼️ Display real values instead of placeholders
        usernameText.setText("Username: " + savedUsername);

        // Don’t show raw password in plain text!
        // Option 1: Mask it with stars (like ********)
        passwordText.setText("Password: " + savedPassword.replaceAll(".", "*"));
        /* Option 2: show actual password
        passwordText.setText("Password: " + savedPassword);
         */

        // If you want to store & show friends later, pull them from SharedPreferences or a database
        friendsText.setText("Friends: (none yet)");
        backButton.setOnClickListener(v -> finish());
    }
}
