package cinematch.Swiping;

import cinematch.LikedMovies.LikedMovie;
import cinematch.LikedMovies.LikedMovieRepository;
import cinematch.Movies.MovieRepository;
import cinematch.Users.UserRepository;
import cinematch.Users.User;
import cinematch.Movies.Movie;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.*;

@Component
@ServerEndpoint("/swipe/{sessionId}/{userId}")
public class SwipeSocket {

    private static SwipeSessionRepository sessionRepo;
    private static SwipeMovieVoteRepository voteRepo;
    private static LikedMovieRepository likedRepo;
    private static UserRepository userRepo;
    private static MovieRepository movieRepo;

    private static final Map<Long, Set<Session>> activeSessions = new HashMap<>();
    private static final Map<Long, Set<Long>> doneUsers = new HashMap<>();

    @Autowired
    public void setRepos(
            SwipeSessionRepository s,
            SwipeMovieVoteRepository v,
            LikedMovieRepository l,
            UserRepository u,
            MovieRepository m
    ) {
        sessionRepo = s;
        voteRepo = v;
        likedRepo = l;
        userRepo = u;
        movieRepo = m;
    }

    @OnOpen
    public void onOpen(Session ws,
                       @PathParam("sessionId") Long sessionId,
                       @PathParam("userId") Long userId) {
        activeSessions.computeIfAbsent(sessionId, k -> new HashSet<>()).add(ws);
    }

    @OnMessage
    public void onMessage(String msg,
                          @PathParam("sessionId") Long sessionId,
                          @PathParam("userId") Long userId) throws IOException {

        var parts = msg.split(":");
        String action = parts[0];

        if (action.equals("LIKE") && parts.length == 2) {
            Long movieId = Long.parseLong(parts[1]);

            var session = sessionRepo.findById(sessionId).orElseThrow();
            var user = userRepo.findById(userId).orElseThrow();
            var movie = movieRepo.findById(movieId).orElseThrow();

            var vote = voteRepo.findBySessionIdAndMovieId(sessionId, movieId)
                    .orElseGet(() -> voteRepo.save(new SwipeMovieVote(session, movie, 0)));

            vote.setLikeCount(vote.getLikeCount() + 1);
            voteRepo.save(vote);

            boolean exists = likedRepo.existsByUserAndMovie(user, movie);
            if (!exists) {
                likedRepo.save(new LikedMovie(null, movie, user));
            }

            broadcast(sessionId, "LIKE_UPDATE:" + movieId + ":" + vote.getLikeCount());
        }

        if (action.equals("DISLIKE")) {
            broadcast(sessionId, "DISLIKE_ACK");
        }

        if (action.equals("DONE")) {
            doneUsers.computeIfAbsent(sessionId, k -> new HashSet<>()).add(userId);

            var session = sessionRepo.findById(sessionId).orElseThrow();
            var totalUsers = session.getFriendship().getUsers().size();
            var finished = doneUsers.get(sessionId).size();

            if (finished == totalUsers) {
                session.setCompleted(true);
                sessionRepo.save(session);
                broadcast(sessionId, "SESSION_COMPLETED");
            } else {
                broadcast(sessionId, "USER_DONE:" + userId);
            }
        }
    }

    @OnClose
    public void onClose(Session ws,
                        @PathParam("sessionId") Long sessionId) {
        var set = activeSessions.get(sessionId);
        if (set != null) set.remove(ws);
    }

    private void broadcast(Long sessionId, String message) throws IOException {
        for (Session ws : activeSessions.getOrDefault(sessionId, Set.of())) {
            ws.getBasicRemote().sendText(message);
        }
    }
}
