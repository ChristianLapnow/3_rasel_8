package cinematch.LikedMovies;

import cinematch.Users.User;
import cinematch.Users.UserRepository;
import cinematch.Movies.Movie;
import cinematch.Movies.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/likedMovies")
public class LikedMovieController {

    @Autowired
    private LikedMovieRepository likedMovieRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MovieRepository movieRepository;

    @GetMapping("/{userId}")
    public List<LikedMovie> getLikedMovies(@PathVariable int userId) {
        return likedMovieRepository.findByUser_Id(userId);
    }

    @PostMapping("/{userId}/add/{movieId}")
    public LikedMovie addLikedMovie(@PathVariable int userId, @PathVariable Long movieId) {
        User user = userRepository.findById(userId);
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        LikedMovie likedMovie = new LikedMovie();
        likedMovie.setUser(user);
        likedMovie.setMovie(movie);

        return likedMovieRepository.save(likedMovie);
    }

    @DeleteMapping("/{userId}/remove/{likedMovieId}")
    public void removeLikedMovie(@PathVariable int userId, @PathVariable Long likedMovieId) {
        LikedMovie likedMovie = likedMovieRepository.findById(likedMovieId)
                .orElseThrow(() -> new RuntimeException("Liked movie not found"));
        if (likedMovie.getUser().getId() != userId) {
            throw new RuntimeException("Unauthorized deletion");
        }
        likedMovieRepository.delete(likedMovie);
    }
}


