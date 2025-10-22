package com.example.androidexample;

public class Movie {
    private int id;
    private String title;
    private String genre;
    private String description;
    private boolean expanded;
    private String director;


    public Movie(int id, String title, String genre, String description) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.description = description;
        this.expanded = false;
    }
    public String getDirector() {

        return director;
    }
    public void setDirector(String director) {
        this.director = director;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public String getDescription() { return description; }
    public boolean isExpanded() { return expanded; }
    public void setExpanded(boolean expanded) { this.expanded = expanded; }
}

