package cinematch.Movies;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author Akshat Sachin Valse
 */

public interface MovieRepository extends JpaRepository<Movie, Long> {

    Movie findById(int id);

    Movie findByTitle(String name);

    void deleteById(int id);

    void deleteByTitle(String title);


}
