package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import java.util.ArrayList;

public class MovieListActivity extends AppCompatActivity {

    private ArrayList<Movie> movies;
    private MovieAdapter adapter;
    private ListView movieListView;
    private Button addMovieBtn;
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_list);

        movieListView = findViewById(R.id.movie_list_view);
        addMovieBtn = findViewById(R.id.add_movie_btn);
        backButton = findViewById(R.id.back_btn);

        // Create movie list with description
        // still need to grab random 10 from the list from backend
        movies = new ArrayList<>();
        movies.add(new Movie("The Matrix", "Sci-Fi", "A hacker discovers the truth about reality."));
        movies.add(new Movie("Inception", "Thriller", "A thief enters people's dreams to steal secrets."));
        movies.add(new Movie("Interstellar", "Sci-Fi", "Astronauts travel through a wormhole to save humanity."));

        adapter = new MovieAdapter(this, movies);
        movieListView.setAdapter(adapter);

        // Go to AddMovieActivity
        addMovieBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MovieListActivity.this, AddMovieActivity.class);
            startActivityForResult(intent, 1);
        });
        backButton.setOnClickListener(v -> finish());
    }

    // Receive added movie data from AddMovieActivity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            String newTitle = data.getStringExtra("MOVIE_TITLE");
            String newGenre = data.getStringExtra("MOVIE_GENRE");
            String newDescription = data.getStringExtra("MOVIE_DESCRIPTION");

            movies.add(new Movie(newTitle, newGenre, newDescription));
            adapter.notifyDataSetChanged();
        }
    }
}

