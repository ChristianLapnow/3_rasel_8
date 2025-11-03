package cinematch.Movies;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * @author Akshat Sachin Valse
 */

public interface MovieRepository extends JpaRepository<Movie, Long> {

    Movie findById(int id);

    Movie findByTitle(String title);

    List<Movie> findByDirector(String director);

    List<Movie> findByGenre(String genre);

}
