package com.example.androidexample.likedMovies;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.androidexample.movie.Movie;
import com.example.androidexample.R;

import java.util.List;

public class LikedMoviesAdapter extends ArrayAdapter<Movie> {

    public LikedMoviesAdapter(Context context, List<Movie> movies) {
        super(context, 0, movies);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_liked_movie, parent, false);
        }

        Movie movie = getItem(position);

        TextView title = convertView.findViewById(R.id.movie_title);
        TextView genre = convertView.findViewById(R.id.movie_genre);
        TextView description = convertView.findViewById(R.id.movie_description);

        title.setText(movie.getTitle());
        genre.setText(movie.getGenre());
        description.setText(movie.getDescription());

        return convertView;
    }
}
