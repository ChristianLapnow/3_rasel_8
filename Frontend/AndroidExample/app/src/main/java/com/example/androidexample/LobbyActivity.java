package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class LobbyActivity extends AppCompatActivity {

    private View usersView, chatView;
    private Button btnUsers, btnChat, startBtn, leaveBtn;
    private ArrayList<Long> groupMemberIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lobby);

        // Debug toast — this confirms we reached the lobby
        Toast.makeText(this, "✅ Entered LobbyActivity", Toast.LENGTH_SHORT).show();

        btnUsers = findViewById(R.id.btn_users);
        btnChat = findViewById(R.id.btn_chat);
        startBtn = findViewById(R.id.start_btn);
        leaveBtn = findViewById(R.id.leave_btn);
        usersView = findViewById(R.id.users_view);
        chatView = findViewById(R.id.chat_view);

        btnUsers.setOnClickListener(v -> {
            usersView.setVisibility(View.VISIBLE);
            chatView.setVisibility(View.GONE);
        });

        btnChat.setOnClickListener(v -> {
            usersView.setVisibility(View.GONE);
            chatView.setVisibility(View.VISIBLE);
        });

        // Go to SwipeMoviesActivity when host starts
        startBtn.setOnClickListener(v -> {
            Intent swipeIntent = new Intent(LobbyActivity.this, SwipeMoviesActivity.class);
            swipeIntent.putExtra("groupMemberIds", groupMemberIds);
            startActivity(swipeIntent);
        });

        // Leave button — just close this screen
        leaveBtn.setOnClickListener(v -> finish());
    }
}