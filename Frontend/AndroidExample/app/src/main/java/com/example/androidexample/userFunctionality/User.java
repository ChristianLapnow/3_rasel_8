package com.example.androidexample.userFunctionality;

// simple user class currently being used to display users in the FriendsAdd class
public class User {
    public final long id;
    public final String name;
    public final String email;

    public User(long id, String name, String email) {
        this.id = id;
        this.name = name == null ? "" : name;
        this.email = email == null ? "" : email;
    }
}
