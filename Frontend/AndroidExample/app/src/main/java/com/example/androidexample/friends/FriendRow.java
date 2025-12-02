package com.example.androidexample.friends;

public class FriendRow {
    public final long friendshipId; // required by DELETE /friends/delete/{id}
    public final long userId;       // the friend's user id
    public final String name;
    public final String avatar;     // this stores avatarUrl value, e.g. "avatar3"

    // Existing 3-arg constructor (used by other screens like GroupCreateActivity)
    public FriendRow(long friendshipId, long userId, String name) {
        this(friendshipId, userId, name, null);
    }

    // Main constructor with avatar string
    public FriendRow(long friendshipId, long userId, String name, String avatar) {
        this.friendshipId = friendshipId;
        this.userId = userId;
        this.name = name == null ? "" : name;
        this.avatar = avatar;  // no default here – whatever backend saved
    }
}
