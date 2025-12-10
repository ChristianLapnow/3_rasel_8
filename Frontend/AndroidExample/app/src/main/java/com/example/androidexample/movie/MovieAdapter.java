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
import android.widget.ImageView;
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

    private static final String TAG = "MovieAdapter";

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
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_movie, parent, false);
        }

        ImageView avatarImage     = convertView.findViewById(R.id.movie_avatar);
        TextView  titleGenreText  = convertView.findViewById(R.id.movie_title_genre);
        TextView  descriptionText = convertView.findViewById(R.id.movie_description);
        Button    favoriteButton  = convertView.findViewById(R.id.favorite_movie_btn);
        Button    removeButton    = convertView.findViewById(R.id.remove_movie_btn);
        Button    reviewButton    = convertView.findViewById(R.id.write_review_btn);

        Movie movie = movies.get(position);
        titleGenreText.setText(movie.getTitle() + " - " + movie.getGenre());
        descriptionText.setText(movie.getDescription());

        // 🔑 Read the avatar string saved by AvatarSelectActivity
        // ("avatar1", "avatar2", "avatar3", "avatar4", ...)
        SharedPreferences prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String avatarKey = prefs.getString("USER_AVATAR", "avatar1");
        int avatarResId = getAvatarResIdFromKey(avatarKey);

        if (avatarImage != null) {
            avatarImage.setImageResource(avatarResId);
        }

        Log.d(TAG, "Movie \"" + movie.getTitle() + "\" uses avatarKey=" +
                avatarKey + " -> resId=" + avatarResId);

        // expand/collapse block
        boolean expanded = movie.isExpanded();
        descriptionText.setVisibility(expanded ? View.VISIBLE : View.GONE);
        favoriteButton.setVisibility(expanded ? View.VISIBLE : View.GONE);
        removeButton.setVisibility(expanded ? View.VISIBLE : View.GONE);
        reviewButton.setVisibility(expanded ? View.VISIBLE : View.GONE);

        convertView.setOnClickListener(v -> {
            movie.setExpanded(!movie.isExpanded());
            notifyDataSetChanged();
        });

        favoriteButton.setOnClickListener(v -> addMovieToFavorites(movie));

        removeButton.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Remove Movie")
                    .setMessage("Are you sure you want to delete \"" + movie.getTitle() + "\"?")
                    .setPositiveButton("Yes",
                            (dialog, which) -> deleteMovieFromBackend(movie.getId(), position))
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
     * Map the string key saved in SharedPreferences ("avatar1", "avatar2", ...)
     * to the actual drawable resource id.
     */
    private int getAvatarResIdFromKey(String key) {
        if (key == null) key = "avatar1";

        switch (key) {
            case "avatar1":
                return R.drawable.avatar1;
            case "avatar2":
                return R.drawable.avatar2;
            case "avatar3":
                return R.drawable.avatar3;
            case "avatar4":
                return R.drawable.avatar4;

            default:
                Log.w(TAG, "Unknown avatar key: " + key + " – falling back to avatar1");
                return R.drawable.avatar1;
        }
    }

    // ------- favorites + delete unchanged below -------

    private void addMovieToFavorites(Movie movie) {
        SharedPreferences prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String userId = prefs.getString("USER_ID", null);

        if (userId == null || userId.isEmpty()) {
            Toast.makeText(context, "Please log in to add favorites", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "USER_ID not found in SharedPreferences");
            return;
        }

        int movieId = movie.getId();
        if (movieId == -1) {
            Toast.makeText(context, "Invalid movie ID", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiConfig.ADD_FAVORITE_MOVIE + userId + "/add/" + movieId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,
                response -> Toast.makeText(context,
                        "\"" + movie.getTitle() + "\" added to favorites!",
                        Toast.LENGTH_SHORT).show(),
                error -> {
                    error.printStackTrace();
                    Toast.makeText(context, "Failed to add favorite", Toast.LENGTH_SHORT).show();
                }
        );

        request.setShouldCache(false);
        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }

    private void deleteMovieFromBackend(int movieId, int position) {
        if (movieId == -1) {
            Toast.makeText(context, "Invalid movie ID. Cannot delete.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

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

        deleteRequest.setShouldCache(false);
        VolleySingleton.getInstance(context).addToRequestQueue(deleteRequest);
    }
}
