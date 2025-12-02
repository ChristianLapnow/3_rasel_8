package com.example.androidexample.movie;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.R;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.network.VolleySingleton;
import com.example.androidexample.reviews.WriteReviewActivity;

import java.util.ArrayList;

public class MovieAdapter extends BaseAdapter {

    private final Context context;
    private final ArrayList<Movie> movies;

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
        Button favoriteButton = convertView.findViewById(R.id.favorite_movie_btn);
        Button removeButton = convertView.findViewById(R.id.remove_movie_btn);
        Button reviewButton = convertView.findViewById(R.id.write_review_btn);

        Movie movie = movies.get(position);
        titleGenreText.setText(movie.getTitle() + " - " + movie.getGenre());
        descriptionText.setText(movie.getDescription());

        descriptionText.setVisibility(movie.isExpanded() ? View.VISIBLE : View.GONE);
        favoriteButton.setVisibility(movie.isExpanded() ? View.VISIBLE : View.GONE);
        removeButton.setVisibility(movie.isExpanded() ? View.VISIBLE : View.GONE);
        reviewButton.setVisibility(movie.isExpanded() ? View.VISIBLE : View.GONE);

        convertView.setOnClickListener(v -> {
            movie.setExpanded(!movie.isExpanded());
            notifyDataSetChanged();
        });

        favoriteButton.setOnClickListener(v -> addMovieToFavorites(movie));

        removeButton.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Remove Movie")
                    .setMessage("Are you sure you want to delete \"" + movie.getTitle() + "\"?")
                    .setPositiveButton("Yes", (dialog, which) -> deleteMovieFromBackend(movie.getId(), position))
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        reviewButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, WriteReviewActivity.class);
            intent.putExtra("movieId", movie.getId());
            intent.putExtra("movieTitle", movie.getTitle());
            context.startActivity(intent);
        });

        return convertView;
    }


    /**
     * ✅ Adds a movie to the user's favorites list using NEW API format
     * POST /favoriteMovies/{userId}/add/{movieId}
     */
    private void addMovieToFavorites(Movie movie) {
        // Get userId from SharedPreferences
        SharedPreferences prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String userId = prefs.getString("USER_ID", null);

        if (userId == null || userId.isEmpty()) {
            Toast.makeText(context, "Please log in to add favorites", Toast.LENGTH_SHORT).show();
            Log.e("ADD_FAVORITE", "USER_ID not found in SharedPreferences");
            return;
        }

        int movieId = movie.getId();
        if (movieId == -1) {
            Toast.makeText(context, "Invalid movie ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ NEW API: POST /favoriteMovies/{userId}/add/{movieId}
        String url = ApiConfig.ADD_FAVORITE_MOVIE + userId + "/add/" + movieId;

        Log.d("ADD_FAVORITE", "POST URL: " + url);
        Log.d("ADD_FAVORITE", "User ID: " + userId);
        Log.d("ADD_FAVORITE", "Movie ID: " + movieId);

        // ✅ No JSON body needed - just a simple POST request
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null, // ✅ No body needed
                response -> {
                    Log.d("ADD_FAVORITE", "Response: " + response.toString());
                    Toast.makeText(context, "\"" + movie.getTitle() + "\" added to favorites!", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    error.printStackTrace();
                    String message = "Failed to add favorite";
                    if (error.networkResponse != null) {
                        int code = error.networkResponse.statusCode;
                        String data = new String(error.networkResponse.data);
                        Log.e("ADD_FAVORITE", "Error code: " + code);
                        Log.e("ADD_FAVORITE", "Error data: " + data);

                        if (code == 400) message = "Movie already in favorites!";
                        if (code == 404) message = "Movie or user not found!";
                        if (code == 500) message = "Server error — check backend!";
                    } else {
                        Log.e("ADD_FAVORITE", "Network error: " + error.getMessage());
                    }
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                }
        );

        request.setShouldCache(false);
        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }



    /**
     * Deletes a movie from backend storage
     */
    private void deleteMovieFromBackend(int movieId, int position) {
        if (movieId == -1) {
            Toast.makeText(context, "Invalid movie ID. Cannot delete.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiConfig.DELETE_MOVIE_BY_ID + movieId;

        Log.d("DELETE_MOVIE", "URL: " + url);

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
                    if (error.networkResponse != null) {
                        Log.e("DELETE_MOVIE", "Error code: " + error.networkResponse.statusCode);
                        Log.e("DELETE_MOVIE", "Error data: " + new String(error.networkResponse.data));
                    }
                    Toast.makeText(context, "Failed to delete movie", Toast.LENGTH_SHORT).show();
                }
        );

        deleteRequest.setShouldCache(false);
        VolleySingleton.getInstance(context).addToRequestQueue(deleteRequest);
    }
}