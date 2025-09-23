package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;


public class SignupPage extends AppCompatActivity {

    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable
    private EditText confirmEditText;   // define confirm edittext variable
    private Button loginButton;         // define login button variable
    private Button signupButton;        // define signup button variable
    private Button backButton;

    private TextView usernameTxt; // define the text that says Username:
    private TextView passwordTxt; // define the text that says Password:
    private TextView confirmPasswordTxt; // define the text that says Confirm Password:

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.page_signup);

        /* initialize UI elements */
        usernameEditText = findViewById(R.id.signup_username_edt);  // link to username edtext in the Signup activity XML
        passwordEditText = findViewById(R.id.signup_password_edt);  // link to password edtext in the Signup activity XML
        confirmEditText = findViewById(R.id.signup_confirm_edt);    // link to confirm edtext in the Signup activity XML
        loginButton = findViewById(R.id.signup_login_btn);    // link to login button in the Signup activity XML
        signupButton = findViewById(R.id.signup_signup_btn);  // link to signup button in the Signup activity XML
        usernameTxt = findViewById(R.id.username_text);  // link to signup button in the Signup activity XML
        passwordTxt = findViewById(R.id.password_text);  // link to signup button in the Signup activity XML
        confirmPasswordTxt = findViewById(R.id.confirm_password_text);  // link to signup button in the Signup activity XML
        backButton = findViewById(R.id.signup_back_btn);

        /* click listener on login button pressed
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // when login button is pressed, use intent to switch to Login Activity
                Intent intent = new Intent(SignupPage.this, LoginPage.class);
                startActivity(intent);  // go to LoginActivity
            }
        });
        uncomment when login page is created   */

        /* click listener on login button pressed */
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // when back button is pressed, use intent to switch to Main Activity
                Intent intent = new Intent(SignupPage.this, MainActivity.class);
                startActivity(intent);  // go to MainActivity
            }
        });

        /* typing listener on  usernameEditText typed in */
        usernameEditText.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View view, int i, KeyEvent keyEvent) {
                animateTheText(usernameTxt);
                return false;
            }
        });

        /* typing listener on  passwordEditText typed in */
        passwordEditText.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View view, int i, KeyEvent keyEvent) {
                animateTheText(passwordTxt);
                return false;
            }
        });

        /* typing listener on  confirmEditText typed in */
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
                String password = passwordEditText.getText().toString();
                String confirm = confirmEditText.getText().toString();

                if (password.equals(confirm)){
                    Toast.makeText(getApplicationContext(), "Signing up", Toast.LENGTH_LONG).show();
                }
                else {
                    Toast.makeText(getApplicationContext(), "Password don't match", Toast.LENGTH_LONG).show();
                }
            }
        });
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