package com.example.androidexample.network;

public class ApiConfig {
    public static final String BASE_URL = "http://coms-3090-053.class.las.iastate.edu:8080/api/"; // url of server
    public static final String CREATE_USER = BASE_URL + "users/";
    public static final String DELETE_USER = BASE_URL + "users/"; // need to add id to end
    public static final String UPDATE_USER = BASE_URL + "users/updateInfo/";
    public static final String LOGIN_URL = BASE_URL + "users/login";
    public static final String GET_USERS = BASE_URL + "users/";
    public static final String SET_AVATAR_URL = BASE_URL + "users/setAvatarUrl";
    public static final String CREATE_FRIEND_REQUEST = BASE_URL + "friends/requests/create";
    public static final String GET_REQUESTS_RECEIVED = BASE_URL + "friends/requests/recieved/"; // (received is spelled wrong)
    public static final String GET_REQUESTS_SENT = BASE_URL + "friends/requests/sent/";
    public static final String CREATE_FRIEND = BASE_URL + "friends/create";
    public static final String GET_FRIENDS_BY_USER = BASE_URL + "users/friends/"; // need to add id to end
    public static final String DELETE_FRIEND = BASE_URL + "friends/delete/"; // add friendshipId to end
    public static final String DELETE_FRIEND_REQUEST = BASE_URL + "friends/requests/delete/"; // add friendRequestId to end
    public static final String GET_ALL_MOVIES = BASE_URL + "movie/";
    public static final String ADD_MOVIE = BASE_URL + "movie/";
    public static final String DELETE_MOVIE_BY_ID = BASE_URL + "movie/id/";
    public static final String ADD_FAVORITE_MOVIE = BASE_URL + "favoriteMovies/"; // + userId + "/add/" + movieId
    public static final String GET_FAVORITE_MOVIES = BASE_URL + "favoriteMovies/"; // + userId
    public static final String DELETE_FAVORITE_MOVIE = BASE_URL+ "favoriteMovies/"; // + userId + "/remove/" + favoriteId
    public static final String CREATE_REVIEW = BASE_URL + "reviews/create/";
    public static final String GET_REVIEWS_BY_USER = BASE_URL + "reviews/user/"; // + id
    public static final String DELETE_REVIEW_BY_ID = BASE_URL + "reviews/";
    public static final String SET_REVIEW_STARS = BASE_URL + "reviews/setStars";
    public static final String SET_REVIEW_COMMENT = BASE_URL + "reviews/setComment";
    public static final String GET_GROUPS_BY_USER = BASE_URL + "friends/groups/user/"; // + id
    public static final String GET_ALL_FRIENDSHIPS = BASE_URL + "friends/user/"; // + id
    public static final String GET_LIKED_MOVIES = BASE_URL + "likedMovies/"; // + userId
    public static final String ADD_LIKED_MOVIE = BASE_URL + "likedMovies/"; // + userId + "/add/" + movieId
    public static final String DELETE_LIKED_MOVIE = BASE_URL + "likedMovies/"; // + userId + "/remove/" + likedId


}

