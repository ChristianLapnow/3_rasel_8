package com.example.androidexample;

public class FriendRow {
    public final long friendshipId; // required by DELETE /friends/delete/{id}
    public final long userId;       // the friend's user id
    public final String name;

    public FriendRow(long friendshipId, long userId, String name) {
        this.friendshipId = friendshipId;
        this.userId = userId;
        this.name = name == null ? "" : name;
    }
}
