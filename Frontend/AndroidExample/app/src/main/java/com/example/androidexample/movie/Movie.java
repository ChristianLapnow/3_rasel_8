package com.example.androidexample.movie;

public class Movie {
    private int id;
    private String title;
    private String genre;
    private String description;
    private boolean expanded;
    private String director;

    // ✅ Default constructor
    public Movie() {
        this.expanded = false;
    }

    // Constructor with parameters
    public Movie(int id, String title, String genre, String description) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.description = description;
        this.expanded = false;
    }

    // ✅ Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public String getDescription() { return description; }
    public boolean isExpanded() { return expanded; }
    public String getDirector() { return director; }

    // ✅ Setters
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setDescription(String description) { this.description = description; }
    public void setExpanded(boolean expanded) { this.expanded = expanded; }
    public void setDirector(String director) { this.director = director; }
}
