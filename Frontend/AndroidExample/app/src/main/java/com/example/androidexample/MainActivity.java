package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    // Declare button variables
    private Button signupBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Set the UI layout for the activity

        // Initialize buttons by finding them using their IDs from XML layout
        signupBtn = findViewById(R.id.btnSignup);

        /* Set click listeners for each button */
        signupBtn.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId(); // Get the ID of the clicked button

        // Check which button was clicked and start the corresponding activity
        if (id == R.id.btnSignup) {
            startActivity(new Intent(MainActivity.this, SignupPage.class));
        }
    }
}
