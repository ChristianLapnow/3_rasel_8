package cinematch.FavoriteMovies;

import cinematch.Users.User;
import cinematch.Users.UserRepository;
import cinematch.Movies.Movie;
import cinematch.Movies.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favoriteMovies")
public class FavoriteMovieController {

    @Autowired private FavoriteMovieRepository favoriteRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private MovieRepository movieRepo;

    @GetMapping("/{userId}")
    public List<Movie> getFavoriteMovies(@PathVariable int userId) {
        return favoriteRepo.findByUser_Id(userId)
                .stream()
                .map(FavoriteMovie::getMovie)
                .toList();
    }

    @PostMapping("/{userId}/add/{movieId}")
    public FavoriteMovie addFavorite(@PathVariable int userId, @PathVariable Long movieId) {
        User user = userRepo.findById(userId);
        Movie movie = movieRepo.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        FavoriteMovie fm = new FavoriteMovie();
        fm.setUser(user);
        fm.setMovie(movie);
        return favoriteRepo.save(fm);
    }

    @DeleteMapping("/{userId}/remove/{movieId}")
    public void removeFavorite(@PathVariable int userId, @PathVariable Long movieId) {
        FavoriteMovie fm = favoriteRepo.findByUser_IdAndMovie_Id(userId, movieId);

        if (fm.getUser().getId() != userId) {
            throw new RuntimeException("Unauthorized deletion");
        }
        if (fm.getMovie().getId() != movieId) {
            throw new RuntimeException("Unauthorized deletion");
        }
        favoriteRepo.delete(fm);
    }
}