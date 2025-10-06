package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class AddMovieActivity extends AppCompatActivity {

    private EditText titleEditText, genreEditText, descriptionEditText;
    private Button saveButton, cancelButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_movie);

        titleEditText = findViewById(R.id.movie_title_edt);
        genreEditText = findViewById(R.id.movie_genre_edt);
        saveButton = findViewById(R.id.save_movie_btn);
        descriptionEditText = findViewById(R.id.movie_description_edt);
        cancelButton = findViewById(R.id.cancel_btn);


        saveButton.setOnClickListener(v -> {
            String title = titleEditText.getText().toString().trim();
            String genre = genreEditText.getText().toString().trim();
            String description = descriptionEditText.getText().toString().trim();


            if (title.isEmpty() || genre.isEmpty()) {
                Toast.makeText(this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent result = new Intent();
            result.putExtra("MOVIE_TITLE", title);
            result.putExtra("MOVIE_GENRE", genre);
            result.putExtra("MOVIE_DESCRIPTION", description);
            setResult(RESULT_OK, result);
            finish();
        });

        cancelButton.setOnClickListener(v -> finish());
    }
}
