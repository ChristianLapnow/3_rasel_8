package com.example.androidexample.reviews;
public class ReviewItem {
    private long reviewId;
    private String movieTitle;
    private int stars;
    private String comment;
    private boolean expanded = false;

    public ReviewItem(long reviewId, String movieTitle, int stars, String comment) {
        this.reviewId = reviewId;
        this.movieTitle = movieTitle;
        this.stars = stars;
        this.comment = comment;
    }

    public long getReviewId() { return reviewId; }
    public String getMovieTitle() { return movieTitle; }
    public int getStars() { return stars; }
    public String getComment() { return comment; }

    public boolean isExpanded() { return expanded; }
    public void setExpanded(boolean expanded) { this.expanded = expanded; }
}