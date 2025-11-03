package cinematch.Reviews;

import org.springframework.data.jpa.repository.JpaRepository;
import cinematch.Users.User;
import cinematch.Movies.Movie;

import java.util.List;

/**
 * @author Trevor
 */ 

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Review findById(int id);

    void deleteById(int id);

    List<Review> findByUser(User user);

    List<Review> findByMovie(Movie movie);
}
