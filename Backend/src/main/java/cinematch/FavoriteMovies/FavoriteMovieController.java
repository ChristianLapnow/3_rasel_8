package cinematch.FavoriteMovies;

import cinematch.Movies.Movie;
import cinematch.Movies.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Akshat Sachin Valse
 */

@RestController
@RequestMapping("/api/favoriteMovie")
public class FavoriteMovieController {

    @Autowired
    FavoriteMovieRepository FavoriteMovieRepository;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    // Saves a movie to the database
    @PostMapping("/")
    FavoriteMovie addMovie(@RequestBody FavoriteMovie movie){

        if(movie == null){
            return null;
        }

        return FavoriteMovieRepository.save(movie);
    }

    // Lists all movies added to the database
    @GetMapping("/")
    List<FavoriteMovie> getAllMovies(){
        return FavoriteMovieRepository.findAll();
    }


    @GetMapping("/id/{id}")
    FavoriteMovie getMovieById(@PathVariable Long id){
        return FavoriteMovieRepository.findById(id).orElse(null);
    }

    // Finds a movie by its Title
    @GetMapping("/title/{title}")
    FavoriteMovie getMovieByTitle(@PathVariable String title){
        return FavoriteMovieRepository.findByTitle(title);
    }

    // Finds all movies with the same director
    @GetMapping("/director/{director}")
    List<FavoriteMovie> getMovieByDirector(@PathVariable String director){
        return FavoriteMovieRepository.findByDirector(director);
    }

    // Finds all movies in the same Genre
    @GetMapping("/genre/{genre}")
    List<FavoriteMovie> getMovieByGenre(@PathVariable String genre){
        return FavoriteMovieRepository.findByGenre(genre);
    }

    // Edits movie fields based on what is provided
    @PutMapping("/editMovie")
    FavoriteMovie editMovie(@RequestBody FavoriteMovie movie){
        return FavoriteMovieRepository.save(movie);
    }

    // Deletes movie by ID
    @DeleteMapping("/id/{id}")
    public FavoriteMovie deleteMovieById(@PathVariable Long id) {
        return FavoriteMovieRepository.findById(id)
                .map(movie -> {
                    FavoriteMovieRepository.delete(movie);
                    return movie;
                })
                .orElse(null);
    }

    //Deletes movie by title
    @DeleteMapping("/{title}")
    FavoriteMovie deleteMovieByTitle(@PathVariable String title){
        FavoriteMovie movie = FavoriteMovieRepository.findByTitle(title);
        if(movie == null){
            return null;
        }
        FavoriteMovieRepository.delete(movie);
        return movie;
    }
}
