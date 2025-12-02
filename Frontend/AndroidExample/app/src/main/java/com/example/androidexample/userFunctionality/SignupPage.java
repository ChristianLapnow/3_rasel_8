package com.example.androidexample.userFunctionality;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.R;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.network.VolleySingleton;

import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * SignupPage handles the user account creation process.
 *
 * <p>This activity allows users to enter a username, email, password, and password confirmation.
 * It validates input before sending the data to a backend API to create a new user.
 * On success, it stores user info in SharedPreferences and navigates to the avatar selection screen.</p>
 *
 * <p>Features include:</p>
 * <ul>
 *     <li>Live text animations while typing</li>
 *     <li>Password validation (length, numeric, uppercase, match)</li>
 *     <li>Volley POST request to create new user</li>
 *     <li>Error logging for invalid or offline backend responses</li>
 * </ul>
 *
 * @author Henry
 */
public class SignupPage extends AppCompatActivity {

    private EditText usernameEditText, passwordEditText, confirmEditText, emailEditText;
    private Button signupButton, backButton;
    private TextView usernameTxt, emailTxt, passwordTxt, confirmPasswordTxt;

    private static final String TAG = "SIGNUP_DEBUG";
    String URL_SIGNUP = ApiConfig.CREATE_USER;

    /**
     * Initializes UI elements, sets listeners for animations and button actions,
     * and configures the signup form behavior.
     *
     * @param savedInstanceState previous state (unused)
     */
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

        // Animate labels when typing
        usernameEditText.setOnKeyListener((v, i, ev) -> { animate(usernameTxt); return false; });
        emailEditText.setOnKeyListener((v, i, ev) -> { animate(emailTxt); return false; });
        passwordEditText.setOnKeyListener((v, i, ev) -> { animate(passwordTxt); return false; });
        confirmEditText.setOnKeyListener((v, i, ev) -> { animate(confirmPasswordTxt); return false; });

        signupButton.setOnClickListener(v -> validateSignup());
    }

    /**
     * Validates the signup form fields and checks for:
     * <ul>
     *     <li>Non-empty username</li>
     *     <li>Password length of at least 6</li>
     *     <li>Password contains at least one digit</li>
     *     <li>Password contains at least one uppercase letter</li>
     *     <li>Password confirmation matches</li>
     * </ul>
     *
     * <p>If valid, attempts to create the user via API.</p>
     */
    private void validateSignup() {
        String username = usernameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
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

    /**
     * Sends a POST request to create a user account.
     *
     * @param username new user's username
     * @param email new user's email address
     * @param password new user's password
     *
     * <p>On success:</p>
     * <ul>
     *     <li>User information is saved in SharedPreferences</li>
     *     <li>Redirects to AvatarSelectActivity</li>
     * </ul>
     *
     * <p>On failure:</p>
     * <ul>
     *     <li>Error details logged</li>
     *     <li>User still forwarded to AvatarSelectActivity (offline mode)</li>
     * </ul>
     */
    private void createUser(String username, String email, String password) {
        try {
            JSONObject body = new JSONObject();
            body.put("name", username);
            body.put("email", email);
            body.put("password", password);

            Log.d(TAG, "➡️ Creating user...");
            Log.d(TAG, "POST URL: " + URL_SIGNUP);
            Log.d(TAG, "Request Body: " + body.toString());

            JsonObjectRequest req = new JsonObjectRequest(
                    Request.Method.POST,
                    URL_SIGNUP,
                    body,
                    response -> {
                        Log.d(TAG, "✅ Signup response: " + response);

                        String userId = response.optString("id", "LOCAL_TEST_USER");
                        Log.d(TAG, "Parsed userId: " + userId);

                        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                        prefs.edit().clear().apply();
                        prefs.edit()
                                .putString("USERNAME", username)
                                .putString("USER_ID", userId)
                                .apply();

                        show("Account created!");
                        startActivity(new Intent(SignupPage.this, AvatarSelectActivity.class));
                        finish();
                    },
                    error -> {
                        Log.e(TAG, "❌ Signup error: " + error);

                        if (error.networkResponse != null) {
                            int statusCode = error.networkResponse.statusCode;
                            String data = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                            Log.e(TAG, "Error Code: " + statusCode);
                            Log.e(TAG, "Error Body: " + data);
                        } else {
                            Log.e(TAG, "Network error (no response): " + error.getMessage());
                        }

                        show("Backend offline or invalid response");
                    }
            ) {
                /**
                 * Adds JSON headers to the POST request.
                 *
                 * @return map with Content-Type header set
                 * @throws AuthFailureError if header insertion fails
                 */
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json; charset=UTF-8");
                    Log.d(TAG, "Request Headers: " + headers);
                    return headers;
                }
            };

            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);

        } catch (Exception e) {
            Log.e(TAG, "💥 JSON creation error", e);
            show("Internal error: " + e.getMessage());
        }
    }

    /**
     * Plays a quick scaling animation on the given text label.
     *
     * @param t TextView to animate
     */
    private void animate(TextView t) {
        ScaleAnimation anim = new ScaleAnimation(
                1f, 1.05f,
                1f, 1.05f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        anim.setDuration(150);
        t.startAnimation(anim);
    }

    /**
     * Shows a toast message and logs it.
     *
     * @param m message text
     */
    private void show(String m) {
        Toast.makeText(this, m, Toast.LENGTH_LONG).show();
        Log.d(TAG, "TOAST: " + m);
    }
}