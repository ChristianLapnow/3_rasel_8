package com.example.androidexample;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AccountInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_info);

        // Example of displaying static user info
        TextView usernameText = findViewById(R.id.usernameText);
        TextView passwordText = findViewById(R.id.passwordText);
        TextView friendsText = findViewById(R.id.friendsText);

        // In a real app, you’d pull this from a database or SharedPreferences
        usernameText.setText("Username: JohnDoe123");
        passwordText.setText("Password: ********");
        friendsText.setText("Friends: Alice, Bob, Charlie");
    }
}
