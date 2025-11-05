package com.example.androidexample;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AvatarSelectActivity extends AppCompatActivity {

    ImageView avatar1, avatar2, avatar3, avatar4;
    Button continueBtn;
    String selectedAvatar = "";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.avatar_select);

        avatar1 = findViewById(R.id.avatar_1);
        avatar2 = findViewById(R.id.avatar_2);
        avatar3 = findViewById(R.id.avatar_3);
        avatar3 = findViewById(R.id.avatar_4);
        continueBtn = findViewById(R.id.continue_btn);

        avatar1.setOnClickListener(v -> select("avatar1", avatar1));
        avatar2.setOnClickListener(v -> select("avatar2", avatar2));
        avatar3.setOnClickListener(v -> select("avatar3", avatar3));
        avatar3.setOnClickListener(v -> select("avatar3", avatar4));

        continueBtn.setOnClickListener(v -> {
            if (selectedAvatar.isEmpty()) {
                Toast.makeText(this, "Select an avatar first!", Toast.LENGTH_SHORT).show();
                return;
            }
            saveAndGo();
        });
    }

    private void select(String avatar, ImageView iv) {
        selectedAvatar = avatar;

        avatar1.setBackgroundColor(Color.TRANSPARENT);
        avatar2.setBackgroundColor(Color.TRANSPARENT);
        avatar3.setBackgroundColor(Color.TRANSPARENT);
        avatar4.setBackgroundColor(Color.TRANSPARENT);

        iv.setBackgroundColor(Color.parseColor("#FFB300"));
        Toast.makeText(this, "Avatar selected!", Toast.LENGTH_SHORT).show();
    }

    private void saveAndGo() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        prefs.edit().putString("USER_AVATAR", selectedAvatar).apply();

        startActivity(new Intent(this, WelcomeActivity.class));
        finish();
    }
}
