package com.example.androidexample;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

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
        Button removeButton = convertView.findViewById(R.id.remove_movie_btn); // 👈 Make sure this matches the ID in item_movie.xml

        Movie movie = movies.get(position);
        titleGenreText.setText(movie.getTitle() + " - " + movie.getGenre());
        descriptionText.setText(movie.getDescription());

        // 👇 Step 2: Show or hide description + button based on expanded state
        descriptionText.setVisibility(movie.isExpanded() ? View.VISIBLE : View.GONE);
        removeButton.setVisibility(movie.isExpanded() ? View.VISIBLE : View.GONE);

        // ✅ Expand/collapse movie details when clicked
        convertView.setOnClickListener(v -> {
            movie.setExpanded(!movie.isExpanded());
            notifyDataSetChanged();
        });

        // 🗑 Delete movie when the button is clicked
        removeButton.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Remove Movie")
                    .setMessage("Are you sure you want to delete \"" + movie.getTitle() + "\"?")
                    .setPositiveButton("Yes", (dialog, which) -> deleteMovieFromBackend(movie.getId(), position))
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        return convertView;
    }
    private void deleteMovieFromBackend(int movieId, int position) {
        if (movieId == -1) {
            Toast.makeText(context, "Invalid movie ID. Cannot delete.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🛑 Ask the user before deleting
        new AlertDialog.Builder(context)
                .setTitle("Remove Movie")
                .setMessage("Are you sure you want to delete this movie?")
                .setPositiveButton("Yes", (dialog, which) -> {

                    String url = ApiConfig.DELETE_MOVIE_BY_ID + movieId;

                    JsonObjectRequest deleteRequest = new JsonObjectRequest(
                            Request.Method.DELETE,
                            url,
                            null,
                            response -> {
                                Toast.makeText(context, "Movie deleted successfully", Toast.LENGTH_SHORT).show();
                                movies.remove(position);
                                notifyDataSetChanged();
                            },
                            error -> {
                                error.printStackTrace();
                                Toast.makeText(context, "Failed to delete movie", Toast.LENGTH_SHORT).show();
                            }
                    );

                    VolleySingleton.getInstance(context).addToRequestQueue(deleteRequest);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}