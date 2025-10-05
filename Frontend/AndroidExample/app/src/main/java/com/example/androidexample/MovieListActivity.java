package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import java.util.ArrayList;

public class MovieListActivity extends AppCompatActivity {

    private ArrayList<String> movies;
    private ArrayAdapter<String> adapter;
    private ListView movieListView;
    private Button addMovieBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_list);

        movieListView = findViewById(R.id.movie_list_view);
        addMovieBtn = findViewById(R.id.add_movie_btn);

        // Sample movie list
        movies = new ArrayList<>();
        movies.add("The Matrix - Sci-Fi");
        movies.add("Inception - Thriller");
        movies.add("Interstellar - Sci-Fi");

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, movies);
        movieListView.setAdapter(adapter);

        // Navigate to AddMovieActivity
        addMovieBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MovieListActivity.this, AddMovieActivity.class);
            startActivityForResult(intent, 1); // ✅ We'll handle the result
        });
    }

    // ✅ Receive added movie data from AddMovieActivity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            String newTitle = data.getStringExtra("MOVIE_TITLE");
            String newGenre = data.getStringExtra("MOVIE_GENRE");
            movies.add(newTitle + " - " + newGenre);
            adapter.notifyDataSetChanged();
        }
    }
}
