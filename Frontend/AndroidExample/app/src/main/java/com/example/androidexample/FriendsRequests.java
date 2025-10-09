package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class FriendsRequests extends AppCompatActivity implements View.OnClickListener {

    // Declare button variables
    private Button AddFriendsBtn;
    private Button FriendRequestsBtn;
    private Button backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.friends_requests); // Set the UI layout for the activity

        // Initialize buttons by finding them using their IDs from XML layout
        AddFriendsBtn = findViewById(R.id.add_friends_btn);
        FriendRequestsBtn = findViewById(R.id.friend_requests_btn);
        backBtn = findViewById(R.id.back_btn);

        /* Set click listeners for each button */
        AddFriendsBtn.setOnClickListener(this);
        FriendRequestsBtn.setOnClickListener(this);
        backBtn.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId(); // Get the ID of the clicked button

        // Check which button was clicked and start the corresponding activity
        if (id == R.id.add_friends_btn) {
            startActivity(new Intent(FriendsRequests.this, FriendsAdd.class));
        }
        else if (id == R.id.friend_requests_btn) {
            startActivity(new Intent(FriendsRequests.this, FriendsRequests.class));
        }
        else if (id == R.id.back_btn) {
            startActivity(new Intent(FriendsRequests.this, FriendsHome.class));
        }
    }
}
