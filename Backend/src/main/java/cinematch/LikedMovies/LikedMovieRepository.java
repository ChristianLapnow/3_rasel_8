package cinematch.LikedMovies;

import cinematch.Movies.Movie;
import cinematch.Users.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LikedMovieRepository extends JpaRepository<LikedMovie, Long> {
    List<LikedMovie> findByUser_Id(int userId);

    boolean existsByUserAndMovie(User user, Movie movie);
}
