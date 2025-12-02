package com.example.androidexample.friends;

public class RequestItem {
    public final long requestId;      // <-- friend request id (used for DELETE)
    public final long friendshipId;   // optional underlying friendship id, if sent
    public final long senderId;  public final String senderName;
    public final long recipientId;    public final String recipientName;

    public RequestItem(long requestId, long friendshipId,
                       long senderId, String senderName,
                       long recipientId, String recipientName) {
        this.requestId = requestId;
        this.friendshipId = friendshipId;
        this.senderId = senderId;
        this.senderName = senderName == null ? "" : senderName;
        this.recipientId = recipientId;
        this.recipientName = recipientName == null ? "" : recipientName;
    }
}