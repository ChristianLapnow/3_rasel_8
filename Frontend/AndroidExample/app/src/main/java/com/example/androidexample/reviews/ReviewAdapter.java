package com.example.androidexample.reviews;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidexample.R;

import java.util.ArrayList;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<ReviewItem> reviews;
    private final ReviewClickListener listener;

    public interface ReviewClickListener {
        void onEditReview(ReviewItem review);
        void onDeleteReview(ReviewItem review);
    }

    public ReviewAdapter(Context context, ArrayList<ReviewItem> reviews, ReviewClickListener listener) {
        this.context = context;
        this.reviews = reviews;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReviewItem review = reviews.get(position);

        holder.title.setText(review.getMovieTitle());
        holder.stars.setText("⭐".repeat(review.getStars())); // simple star display
        holder.comment.setText(review.getComment());

        // Toggle visibility when clicked
        holder.itemView.setOnClickListener(v -> {
            review.setExpanded(!review.isExpanded());
            holder.buttonsLayout.setVisibility(review.isExpanded() ? View.VISIBLE : View.GONE);
        });

        // Handle edit/delete buttons
        holder.editButton.setOnClickListener(v -> listener.onEditReview(review));
        holder.deleteButton.setOnClickListener(v -> listener.onDeleteReview(review));

        // Set initial state
        holder.buttonsLayout.setVisibility(review.isExpanded() ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, stars, comment;
        LinearLayout buttonsLayout;
        Button editButton, deleteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.review_movie_title);
            stars = itemView.findViewById(R.id.review_stars);
            comment = itemView.findViewById(R.id.review_comment);
            buttonsLayout = itemView.findViewById(R.id.review_buttons_layout);
            editButton = itemView.findViewById(R.id.btn_edit_review);
            deleteButton = itemView.findViewById(R.id.btn_delete_review);
        }
    }
}