package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class SignupPage extends AppCompatActivity {

    private EditText usernameEditText, passwordEditText, confirmEditText, emailEditText;
    private Button signupButton, backButton;
    private TextView usernameTxt, emailTxt, passwordTxt, confirmPasswordTxt;

    String URL_SIGNUP = ApiConfig.CREATE_USER;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.page_signup);

        usernameEditText = findViewById(R.id.signup_username_edt);
        passwordEditText = findViewById(R.id.signup_password_edt);
        confirmEditText = findViewById(R.id.signup_confirm_edt);
        emailEditText = findViewById(R.id.signup_email_edt);
        signupButton = findViewById(R.id.signup_signup_btn);
        backButton = findViewById(R.id.signup_back_btn);
        usernameTxt = findViewById(R.id.username_text);
        emailTxt = findViewById(R.id.email_text);
        passwordTxt = findViewById(R.id.password_text);
        confirmPasswordTxt = findViewById(R.id.confirm_password_text);

        backButton.setOnClickListener(v -> finish());

        usernameEditText.setOnKeyListener((v, i, ev) -> { animate(usernameTxt); return false; });
        emailEditText.setOnKeyListener((v, i, ev) -> { animate(emailTxt); return false; });
        passwordEditText.setOnKeyListener((v, i, ev) -> { animate(passwordTxt); return false; });
        confirmEditText.setOnKeyListener((v, i, ev) -> { animate(confirmPasswordTxt); return false; });

        signupButton.setOnClickListener(v -> validateSignup());
    }

    private void validateSignup() {
        String username = usernameEditText.getText().toString();
        String email = emailEditText.getText().toString();
        String password = passwordEditText.getText().toString();
        String confirm = confirmEditText.getText().toString();

        if (username.isEmpty()) { show("Enter username"); return; }
        if (password.length() < 6) { show("Password must be at least 6 characters"); return; }
        if (!password.matches(".*\\d.*")) { show("Password must contain a number"); return; }
        if (!password.matches(".*[A-Z].*")) { show("Password must contain uppercase letter"); return; }
        if (!password.equals(confirm)) { show("Passwords do not match"); return; }

        show("Signing up...");
        createUser(username, email, password);
    }

    private void createUser(String username, String email, String password) {
        try {
            JSONObject body = new JSONObject();
            body.put("name", username);
            body.put("email", email);
            body.put("password", password);

            JsonObjectRequest req = new JsonObjectRequest(
                    Request.Method.POST,
                    URL_SIGNUP,
                    body,
                    response -> {
                        String userId = response.optString("id", "LOCAL_TEST_USER");

                        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                        prefs.edit()
                                .putString("USERNAME", username)
                                .putString("USER_ID", userId)
                                .apply();

                        show("Account created!");

                        Intent i = new Intent(SignupPage.this, AvatarSelectActivity.class);
                        startActivity(i);
                        finish();
                    },
                    error -> {
                        Log.e("Signup", "Error: ", error);
                        show("Backend offline — using test user");

                        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                        prefs.edit()
                                .putString("USERNAME", usernameEditText.getText().toString())
                                .putString("USER_ID", "LOCAL_TEST_USER")
                                .apply();

                        Intent i = new Intent(SignupPage.this, AvatarSelectActivity.class);
                        startActivity(i);
                        finish();
                    }
            ) {
                @Override public Map<String, String> getHeaders() {
                    return new HashMap<>();
                }
            };

            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);

        } catch (Exception e) {
            Log.e("Signup", "JSON error", e);
            show("Internal error");
        }
    }

    private void animate(TextView t) {
        ScaleAnimation anim = new ScaleAnimation(1f,1.05f,1f,1.05f,
                Animation.RELATIVE_TO_SELF,0.5f,
                Animation.RELATIVE_TO_SELF,0.5f);
        anim.setDuration(150);
        t.startAnimation(anim);
    }

    private void show(String m) {
        Toast.makeText(this, m, Toast.LENGTH_LONG).show();
    }
}
