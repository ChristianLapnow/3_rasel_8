package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private EditText serverEdt, unameEdt, serverEdt2, unameEdt2;
    private Button connectBtn, backBtn, connectBtn2, backBtn2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI
        serverEdt = findViewById(R.id.serverEdt);
        unameEdt = findViewById(R.id.unameEdt);
        connectBtn = findViewById(R.id.connectBtn);
        backBtn = findViewById(R.id.backBtn);

        serverEdt2 = findViewById(R.id.serverEdt2);
        unameEdt2 = findViewById(R.id.unameEdt2);
        connectBtn2 = findViewById(R.id.connectBtn2);
        backBtn2 = findViewById(R.id.backBtn2);

        // Server 1 connect button
        connectBtn.setOnClickListener(v -> {
            String serverUrl = serverEdt.getText().toString().trim();
            String username = unameEdt.getText().toString().trim();

            if (username.isEmpty()) {
                Toast.makeText(this, "Please enter username for Server 1", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, ChatActivity1.class);
            intent.putExtra("serverUrl", serverUrl);
            intent.putExtra("username", username);
            startActivity(intent);
        });

        // Server 1 back button
        backBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Back to Chat Server 1", Toast.LENGTH_SHORT).show();
        });

        // Server 2 connect button
        connectBtn2.setOnClickListener(v -> {
            String serverUrl = serverEdt2.getText().toString().trim();
            String username = unameEdt2.getText().toString().trim();

            if (username.isEmpty()) {
                Toast.makeText(this, "Please enter username for Server 2", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, ChatActivity2.class);
            intent.putExtra("serverUrl", serverUrl);
            intent.putExtra("username", username);
            startActivity(intent);
        });

        // Server 2 back button
        backBtn2.setOnClickListener(v -> {
            Toast.makeText(this, "Back to Chat Server 2", Toast.LENGTH_SHORT).show();
        });
    }
}
