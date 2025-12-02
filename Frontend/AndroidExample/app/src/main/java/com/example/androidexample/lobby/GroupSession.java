package com.example.androidexample.lobby;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GroupSession {
    public String sessionId;
    public List<Long> memberIds;
    public Map<Long, List<Integer>> likes;
    public Integer matchMovieId;

    public GroupSession() {
        // Required empty constructor for Firebase
    }

    public GroupSession(String sessionId, List<Long> memberIds) {
        this.sessionId = sessionId;
        this.memberIds = memberIds;
        this.likes = new HashMap<>();
    }
}
