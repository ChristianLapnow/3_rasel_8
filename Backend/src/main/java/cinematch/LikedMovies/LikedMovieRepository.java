package cinematch.LikedMovies;

import cinematch.Movies.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * @author Akshat Sachin Valse
 */

public interface LikedMovieRepository extends JpaRepository<Movie, Long> {

    Movie findByTitle(String title);

    List<Movie> findByDirector(String director);

    List<Movie> findByGenre(String genre);

}
