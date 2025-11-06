package cinematch.Swiping;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;


public interface SwipeMovieVoteRepository extends JpaRepository<SwipeMovieVote, Long> {
    Optional<SwipeMovieVote> findBySessionIdAndMovieId(Long sessionId, Long movieId);
    List<SwipeMovieVote> findBySessionId(Long sessionId);
}
