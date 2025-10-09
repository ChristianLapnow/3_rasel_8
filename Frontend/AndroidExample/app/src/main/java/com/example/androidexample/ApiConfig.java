package com.example.androidexample;

public class ApiConfig {
    public static final String BASE_URL = "http://coms-3090-053.class.las.iastate.edu:8080/api/"; // url of server
    public static final String CREATE_USER = BASE_URL + "users/";
    public static final String DELETE_USER = BASE_URL + "users/"; // need to add id to delete as well
    public static final String UPDATE_USER = BASE_URL + "users/updateInfo/";
    public static final String LOGIN_URL = BASE_URL + "users/login";
    public static final String GET_USERS = BASE_URL + "users/";
    public static final String CREATE_FRIEND_REQUEST = BASE_URL + "friends/requests/create";
    public static final String GET_REQUESTS_RECEIVED = BASE_URL + "friends/requests/recieved/"; // (received is spelled wrong)
    public static final String GET_REQUESTS_SENT     = BASE_URL + "friends/requests/sent/";


}