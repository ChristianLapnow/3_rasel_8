package cinematch.FavoriteMovies;

import cinematch.FavoriteMovies.FavoriteMovie;
import cinematch.Movies.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * @author Akshat Sachin Valse
 */

public interface FavoriteMovieRepository extends JpaRepository<FavoriteMovie, Long> {
    List<FavoriteMovie> findByUser_Id(int userId);

    Optional<Object> findByUser_IdAndMovie_Id(int userId, Long movieId);
}
