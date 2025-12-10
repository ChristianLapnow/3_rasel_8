package com.example.androidexample.friends;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.example.androidexample.R;


public class FriendsHome extends AppCompatActivity implements View.OnClickListener {

    // Declare button variables
    private Button AddFriendsBtn, FriendRequestsBtn, FriendsListBtn, backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.friends_home); // Set the UI layout for the activity

        // Initialize buttons by finding them using their IDs from XML layout
        AddFriendsBtn = findViewById(R.id.add_friends_btn);
        FriendRequestsBtn = findViewById(R.id.friend_requests_btn);
        FriendsListBtn = findViewById(R.id.friends_list_btn);
        backBtn = findViewById(R.id.back_btn);

        /* Set click listeners for each button */
        AddFriendsBtn.setOnClickListener(this);
        FriendRequestsBtn.setOnClickListener(this);
        FriendsListBtn.setOnClickListener(this);
        backBtn.setOnClickListener(Lv -> finish());
    }

    @Override
    public void onClick(View v) {
        int id = v.getId(); // Get the ID of the clicked button

        // Check which button was clicked and start the corresponding activity
        if (id == R.id.add_friends_btn) {
            startActivity(new Intent(FriendsHome.this, FriendsAdd.class));
        }
        else if (id == R.id.friend_requests_btn) {
            startActivity(new Intent(FriendsHome.this, FriendsRequests.class));
        }
        else if (id == R.id.friends_list_btn) {
            startActivity(new Intent(FriendsHome.this, FriendsList.class));
        }
    }
}
