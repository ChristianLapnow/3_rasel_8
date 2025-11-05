package cinematch.Swiping;

import cinematch.Friends.Friendship;
import cinematch.Friends.FriendshipRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RestController
@RequestMapping("/api/swipe")
public class SwipeSessionController {

    @Autowired
    private SwipeSessionRepository sessionRepo;

    @Autowired
    private SwipeMovieVoteRepository voteRepo;

    @Autowired
    private FriendshipRepository friendshipRepo;

    @PostMapping("/start/{friendshipId}")
    public ResponseEntity<?> startSession(@PathVariable Long friendshipId) {

        var friendship = friendshipRepo.findById(friendshipId)
                .orElseThrow(() -> new RuntimeException("Friendship not found"));

        var existing = sessionRepo.findByFriendshipId(friendshipId);
        if (existing.isPresent()) {
            return ResponseEntity.ok(existing.get());
        }

        var session = new SwipeSession(friendship, false);
        sessionRepo.save(session);

        return ResponseEntity.ok(session);
    }

    @GetMapping("/results/{sessionId}")
    public ResponseEntity<List<SwipeMovieVote>> getResults(@PathVariable Long sessionId) {
        var results = voteRepo.findBySessionId(sessionId);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/finish/{sessionId}")
    public ResponseEntity<?> finishSession(@PathVariable Long sessionId) {
        var session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        session.setCompleted(true);
        sessionRepo.save(session);
        return ResponseEntity.ok("Session marked complete");
    }
}
