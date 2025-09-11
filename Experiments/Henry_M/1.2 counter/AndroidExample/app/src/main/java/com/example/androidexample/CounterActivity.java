package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;

public class CounterActivity extends AppCompatActivity {

    private TextView numberTxt; // define number textview variable
    private Button increaseBtn; // define increase button variable
    private Button decreaseBtn; // define decrease button variable
    private Button backBtn;     // define back button variable
    private Button doubleBtn;   // defines the double Btn

    private int counter = 0;    // counter variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_counter);

        /* initialize UI elements */
        numberTxt = findViewById(R.id.number);
        increaseBtn = findViewById(R.id.counter_increase_btn);
        decreaseBtn = findViewById(R.id.counter_decrease_btn);
        doubleBtn = findViewById(R.id.counter_double_btn);
        backBtn = findViewById(R.id.counter_back_btn);

        /* when increase btn is pressed, counter++, reset number textview */
        increaseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(++counter));
            }
        });

        /* when decrease btn is pressed, counter--, reset number textview */
        decreaseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(--counter));
            }
        });

        /* when double btn is pressed, counter*2, reset number textview */
        doubleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                counter *= 2;
                numberTxt.setText(String.valueOf(counter));
                animateTheNumber();
            }
        });

        /* when back btn is pressed, switch back to MainActivity */
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CounterActivity.this, MainActivity.class);
                intent.putExtra("NUM", String.valueOf(counter));  // key-value to pass to the MainActivity
                startActivity(intent);
            }
        });

    }

    //function to animate the number when clicking a button
    private void animateTheNumber() {
        ScaleAnimation numberAnimation = new ScaleAnimation(
                1f, 1.3f, //X values
                1f, 1.3f,        //Y values
                Animation.RELATIVE_TO_SELF, 0.5f, //pivot X type and value
                Animation.RELATIVE_TO_SELF, 0.5f //pivot Y type and value
        );
        numberAnimation.setDuration(150);
        numberAnimation.setFillAfter(false); //snaps back to original state

        numberTxt.startAnimation(numberAnimation);
    }
}