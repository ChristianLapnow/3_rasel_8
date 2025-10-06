package com.example.androidexample;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.ArrayList;

public class MovieAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<Movie> movies;

    public MovieAdapter(Context context, ArrayList<Movie> movies) {
        this.context = context;
        this.movies = movies;
    }

    @Override
    public int getCount() {
        return movies.size();
    }

    @Override
    public Object getItem(int position) {
        return movies.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_movie, parent, false);
        }

        TextView titleGenreText = convertView.findViewById(R.id.movie_title_genre);
        TextView descriptionText = convertView.findViewById(R.id.movie_description);

        Movie movie = movies.get(position);
        titleGenreText.setText(movie.getTitle() + " - " + movie.getGenre());
        descriptionText.setText(movie.getDescription());

        // Toggle visibility based on expanded state
        descriptionText.setVisibility(movie.isExpanded() ? View.VISIBLE : View.GONE);

        // When clicked, toggle expansion
        convertView.setOnClickListener(v -> {
            movie.setExpanded(!movie.isExpanded());
            notifyDataSetChanged();
        });

        return convertView;
    }
}
