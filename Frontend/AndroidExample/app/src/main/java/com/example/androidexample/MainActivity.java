package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private Button signupBtn;
    private Button loginBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        signupBtn = findViewById(R.id.btnSignup);
        loginBtn = findViewById(R.id.btnLogin);

        signupBtn.setOnClickListener(this);
        loginBtn.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btnSignup) {
            startActivity(new Intent(MainActivity.this, SignupPage.class));
        } else if (id == R.id.btnLogin) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
        }
    }
}
