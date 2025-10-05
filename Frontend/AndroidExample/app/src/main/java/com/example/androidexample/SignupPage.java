package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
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
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;


public class SignupPage extends AppCompatActivity {

    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable
    private EditText confirmEditText;   // define confirm edittext variable
    private EditText emailEditText;     // define email edittext variable
    private Button signupButton;        // define signup button variable
    private Button backButton;          // define back button variable

    private TextView usernameTxt; // define the text that says Username:
    private TextView emailTxt; // define the text that says Email:
    private TextView passwordTxt; // define the text that says Password:
    private TextView confirmPasswordTxt; // define the text that says Confirm Password:

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.page_signup);

        /* initialize UI elements */
        usernameEditText = findViewById(R.id.signup_username_edt);  // link to username edtext in the Signup XML
        passwordEditText = findViewById(R.id.signup_password_edt);  // link to password edtext in the Signup XML
        confirmEditText = findViewById(R.id.signup_confirm_edt);    // link to confirm edtext in the Signup XML
        emailEditText = findViewById(R.id.signup_email_edt);       // Link to email edtext in the Signup XML
        signupButton = findViewById(R.id.signup_signup_btn);  // link to signup button in the Signup XML
        usernameTxt = findViewById(R.id.username_text);  // link to signup button in the Signup XML
        passwordTxt = findViewById(R.id.password_text);  // link to signup button in the Signup XML
        confirmPasswordTxt = findViewById(R.id.confirm_password_text);  // link to signup button in the Signup XML
        emailTxt = findViewById(R.id.email_text);
        backButton = findViewById(R.id.signup_back_btn);

        /* click listener on back button pressed */
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // when back button is pressed, use intent to switch to Main Activity
                Intent intent = new Intent(SignupPage.this, MainActivity.class);
                startActivity(intent);  // go to MainActivity
            }
        });

        /* typing listener on usernameEditText typed in */
        usernameEditText.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View view, int i, KeyEvent keyEvent) {
                animateTheText(usernameTxt);
                return false;
            }
        });

        /* typing listener on emailEditText typed in */
        emailEditText.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View view, int i, KeyEvent keyEvent) {
                animateTheText(emailTxt);
                return false;
            }
        });

        /* typing listener on passwordEditText typed in */
        passwordEditText.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View view, int i, KeyEvent keyEvent) {
                animateTheText(passwordTxt);
                return false;
            }
        });

        /* typing listener on confirmEditText typed in */
        confirmEditText.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View view, int i, KeyEvent keyEvent) {
                animateTheText(confirmPasswordTxt);
                return false;
            }
        });


        /* click listener on signup button pressed */
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* grab strings from user inputs */
                String username = usernameEditText.getText().toString();
                String email = emailEditText.getText().toString();
                String password = passwordEditText.getText().toString();
                String confirm = confirmEditText.getText().toString();

                String toastMsg = "Something went wrong";

                //basic validations of username, email, and password
                if (username.isEmpty()) {
                    toastMsg = "Fill in the username";
                } else if (password.length() < 6) {
                    toastMsg = "Password must be at least 6 characters";
                } else if (!password.matches(".*\\d.*")) {
                    toastMsg = "Password must contain a number";
                } else if (!password.matches(".*[A-Z].*")) {
                    toastMsg = "Password must contain an uppercase letter";
                } else if (!password.equals(confirm)) {
                    toastMsg = "Passwords do not match";
                } else {
                    // if valid will trigger API
                    toastMsg = "Signing up...";


                    createUser(username, email, password);
                }
                //Gives toast after checking cases
                Toast.makeText(getApplicationContext(), toastMsg, Toast.LENGTH_LONG).show();

            }
        });
    }

    // Function for making api calls

    String URL_SIGNUP = ApiConfig.CREATE_USER;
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

                        String userId = response.optString("id", null);

                            // SAVE CREDENTIALS LOCALLY FOR LOGIN SCREEN
                            getSharedPreferences("UserPrefs", MODE_PRIVATE)
                                    .edit()
                                    .putString("USERNAME", username)
                                    //.putString("PASSWORD", password)
                                    .putString("USER_ID", userId)
                                    .apply();
                        if (userId == null) {
                            Toast.makeText(this, "No user id in response", Toast.LENGTH_LONG).show();
                            return;
                        }

                        //success response
                        Toast.makeText(SignupPage.this, "Account created!", Toast.LENGTH_LONG).show();

                        //log API response
                        Log.d("Signup", "Response: " + response.toString());

                        //go to welcome screen
                        Intent intent = new Intent(SignupPage.this, WelcomeActivity.class);
                        startActivity(intent);
                    },
                    error -> {
                        String message = "Signup failed";
                        if (error.getMessage() != null) {
                            message = "Signup failed: " + error.getMessage();
                        }

                        Log.e("Signup", "Error: ", error);
                        Toast.makeText(SignupPage.this, message, Toast.LENGTH_LONG).show();
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    // Define headers if needed
                    HashMap<String, String> headers = new HashMap<>();
                    // Example headers (uncomment if needed)
                    // headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
                    // headers.put("Content-Type", "application/json");
                    return headers;
                }

                @Override
                protected Map<String, String> getParams() {
                    // Define parameters if needed
                    Map<String, String> params = new HashMap<>();
                    // Example parameters (uncomment if needed)
                    // params.put("param1", "value1");
                    // params.put("param2", "value2");
                    return params;
                }
            };

            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);
        } catch (Exception e) {
            Log.e("Signup", "JSON build error", e);
            Toast.makeText(SignupPage.this, "Unexpected error building request", Toast.LENGTH_LONG).show();
        }

    }

    //function to animate text on the side when typing
    private void animateTheText(TextView text) {
        ScaleAnimation textAnimation = new ScaleAnimation(
                1f, 1.04f, //X values
                1f, 1.04f,        //Y values
                Animation.RELATIVE_TO_SELF, 0.5f, //pivot X type and value
                Animation.RELATIVE_TO_SELF, 0.5f //pivot Y type and value
        );
        textAnimation.setDuration(150);
        textAnimation.setFillAfter(false); //snaps back to original state

        text.startAnimation(textAnimation);
    }
}