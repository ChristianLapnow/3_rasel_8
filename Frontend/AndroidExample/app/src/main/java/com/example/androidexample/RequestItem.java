package com.example.androidexample;

public class RequestItem {
    public final long friendshipId;
    public final long senderId;
    public final String senderName;
    public final long recipientId;
    public final String recipientName;

    public RequestItem(long friendshipId, long senderId, String senderName,
                       long recipientId, String recipientName) {
        this.friendshipId = friendshipId;
        this.senderId = senderId;
        this.senderName = senderName == null ? "" : senderName;
        this.recipientId = recipientId;
        this.recipientName = recipientName == null ? "" : recipientName;
    }
}
