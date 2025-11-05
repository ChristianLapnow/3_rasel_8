package cinematch.LikedMovies;

import cinematch.Users.User;
import cinematch.Users.UserRepository;
import cinematch.Movies.Movie;
import cinematch.Movies.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/likedMovies")
public class LikedMovieController {

    @Autowired private LikedMovieRepository likedRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private MovieRepository movieRepo;

    @GetMapping("/{userId}")
    public List<Movie> getLikedMovies(@PathVariable int userId) {
        return likedRepo.findByUser_Id(userId)
                .stream()
                .map(LikedMovie::getMovie)
                .toList();
    }

    @PostMapping("/{userId}/add/{movieId}")
    public LikedMovie addLikedMovie(@PathVariable int userId, @PathVariable Long movieId) {
        User user = userRepo.findById(userId);
        Movie movie = movieRepo.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        LikedMovie lm = new LikedMovie();
        lm.setUser(user);
        lm.setMovie(movie);
        return likedRepo.save(lm);
    }

    @DeleteMapping("/{userId}/remove/{likedId}")
    public void removeLikedMovie(@PathVariable int userId, @PathVariable Long likedId) {
        LikedMovie lm = likedRepo.findById(likedId)
                .orElseThrow(() -> new RuntimeException("Liked not found"));
        if (lm.getUser().getId() != userId) {
            throw new RuntimeException("Unauthorized deletion");
        }
        likedRepo.delete(lm);
    }
}
