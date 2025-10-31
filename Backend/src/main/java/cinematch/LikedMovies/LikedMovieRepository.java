package cinematch.LikedMovies;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LikedMovieRepository extends JpaRepository<LikedMovie, Long> {
    List<LikedMovie> findByUser_Id(int userId);
}
