package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;

public class WelcomeActivity extends AppCompatActivity {

    private TextView welcomeText;
    private Button addFriendsBtn;
    private Button addMoviesBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        // Link views (IDs must match the XML above)
        welcomeText   = findViewById(R.id.welcome_text);
        addFriendsBtn = findViewById(R.id.add_friends_btn);
        addMoviesBtn  = findViewById(R.id.add_movies_btn);

        // Optional: personalize
        String username = getIntent().getStringExtra("USERNAME");
        if (username != null && !username.isEmpty()) {
            welcomeText.setText("Welcome, " + username + " 👋");
        }

        // Placeholder
        addFriendsBtn.setOnClickListener(v -> {
            // TODO: implement later
        });

        // ✅ Go to MovieListActivity
        addMoviesBtn.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, MovieListActivity.class);
            startActivity(intent);
        });
    }
}
