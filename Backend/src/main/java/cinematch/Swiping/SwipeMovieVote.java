package cinematch.Swiping;

import cinematch.Movies.Movie;
import jakarta.persistence.*;
import lombok.*;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class SwipeMovieVote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "session_id", nullable = false)
    private SwipeSession session;

    @ManyToOne
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    private int likeCount = 0;

    //Needs a custom contructor
    public SwipeMovieVote(SwipeSession session, Movie movie, int likeCount) {
        this.session = session;
        this.movie = movie;
        this.likeCount = likeCount;
    }
}