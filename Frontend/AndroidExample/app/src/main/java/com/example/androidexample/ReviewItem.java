package com.example.androidexample;

public class ReviewItem {
    private final String movieTitle;
    private final int stars;
    private final String comment;

    public ReviewItem(String movieTitle, int stars, String comment) {
        this.movieTitle = movieTitle;
        this.stars = stars;
        this.comment = comment;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public int getStars() {
        return stars;
    }

    public String getComment() {
        return comment;
    }
}