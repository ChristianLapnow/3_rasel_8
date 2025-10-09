package cinematch.FavoriteMovies;

import cinematch.FavoriteMovies.FavoriteMovie;
import cinematch.Movies.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * @author Akshat Sachin Valse
 */

public interface FavoriteMovieRepository extends JpaRepository<FavoriteMovie, Long> {

    FavoriteMovie findByTitle(String title);

    List<FavoriteMovie> findByDirector(String director);

    List<FavoriteMovie> findByGenre(String genre);

}
