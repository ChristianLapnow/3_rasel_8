package com.example.androidexample.swiping;

import java.util.*;

public class LocalSessionManager {
    private static final Map<String, Map<Long, Set<Integer>>> sessions = new HashMap<>();
    private static final Map<String, Integer> matchedMovies = new HashMap<>();

    /** Create a new session with member IDs */
    public void createSession(String sessionId, List<Long> memberIds) {
        Map<Long, Set<Integer>> votes = new HashMap<>();
        for (Long id : memberIds) {
            votes.put(id, new HashSet<>());
        }
        sessions.put(sessionId, votes);
        matchedMovies.remove(sessionId);
    }

    /** Add a movie like from a user */
    public void addVote(String sessionId, long userId, int movieId) {
        Map<Long, Set<Integer>> votes = sessions.get(sessionId);
        if (votes == null) {
            System.out.println("⚠️ No session found for ID: " + sessionId);
            return;
        }

        if (!votes.containsKey(userId)) {
            votes.put(userId, new HashSet<>());
        }

        votes.get(userId).add(movieId);
        checkForMatch(sessionId, votes);
    }

    /** Check if all users have liked the same movie */
    private void checkForMatch(String sessionId, Map<Long, Set<Integer>> votes) {
        Set<Integer> commonLikes = null;

        for (Set<Integer> liked : votes.values()) {
            if (commonLikes == null)
                commonLikes = new HashSet<>(liked);
            else
                commonLikes.retainAll(liked);
        }

        if (commonLikes != null && !commonLikes.isEmpty()) {
            Integer matchedId = commonLikes.iterator().next();
            matchedMovies.put(sessionId, matchedId);
        }
    }

    /** Get the matched movie for the session (null if not matched yet) */
    public Integer getMatchedMovie(String sessionId) {
        return matchedMovies.get(sessionId);
    }
}
