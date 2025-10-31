package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class LobbyActivity extends AppCompatActivity {

    private TextView lobbyInfo;
    private Button startBtn, leaveBtn;
    private ArrayList<Long> groupMemberIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lobby);

        // 🔍 Debug toast — this confirms we reached the lobby
        Toast.makeText(this, "✅ Entered LobbyActivity", Toast.LENGTH_SHORT).show();

        lobbyInfo = findViewById(R.id.lobby_info);
        startBtn = findViewById(R.id.start_btn);
        leaveBtn = findViewById(R.id.leave_btn);

        // Get group member list
        ArrayList<Long> passedList = (ArrayList<Long>) getIntent().getSerializableExtra("groupMemberIds");
        if (passedList != null) {
            groupMemberIds.addAll(passedList);
        }

        // Show members (for testing)
        lobbyInfo.setText("Waiting in lobby...\nMembers: " + groupMemberIds);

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
