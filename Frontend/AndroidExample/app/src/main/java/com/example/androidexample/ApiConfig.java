package com.example.androidexample;

public class ApiConfig {

    //public static final String BASE_URL = "https://45f06184-a119-442e-9eb2-d1d09ee0bc7c.mock.pstmn.io/"; //postman url
    public static final String BASE_URL = "http://coms-3090-053.class.las.iastate.edu:8080/api/"; //postman url
    public static final String CREATE_USER = BASE_URL + "users/";
    public static final String DELETE_USER = BASE_URL + "users/"; // need to add id to delete as well

    public static final String UPDATE_USER = BASE_URL + "/users/update";
    public static final String LOGIN_USER = BASE_URL + "/users/login";
    public static final String GET_MOVIES = BASE_URL + "movies";
    public static final String ADD_MOVIE = BASE_URL + "movies/add";

}