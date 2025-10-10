package com.example.androidexample;

public class ApiConfig {
    public static final String BASE_URL = "http://coms-3090-053.class.las.iastate.edu:8080/api/"; // url of server
    public static final String CREATE_USER = BASE_URL + "users/";
    public static final String DELETE_USER = BASE_URL + "users/"; // need to add id to delete as well
    public static final String UPDATE_USER = BASE_URL + "users/updateInfo/";
    public static final String LOGIN_URL = BASE_URL + "users/login";
    public static final String GET_ALL_MOVIES = BASE_URL + "movie/";
    public static final String ADD_MOVIE = BASE_URL + "movie/";
    public static final String DELETE_MOVIE_BY_ID = BASE_URL + "movie/id/";
    // Favorite Movies API
    public static final String ADD_FAVORITE_MOVIE = BASE_URL + "favoriteMovie/";
    public static final String GET_FAVORITE_MOVIES = BASE_URL + "favoriteMovie/";
    public static final String DELETE_FAVORITE_MOVIE_BY_ID = BASE_URL + "favoriteMovie/id/";
    public static final String EDIT_FAVORITE_MOVIE = BASE_URL + "favoriteMovie/editMovie";


}