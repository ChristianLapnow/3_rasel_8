package cinematch.Movies;

import cinematch.Users.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Akshat Sachin Valse
 *
 */

@RestController
@RequestMapping("/api/movie")
public class MovieController {

    @Autowired
    MovieRepository MovieRepository;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    // Saves a movie to the database
    @PostMapping("/")
    Movie addMovie(@RequestBody Movie movie){

        if(movie == null){
            return null;
        }

        return MovieRepository.save(movie);
    }

    // Lists all movies added to the database
    @GetMapping("/")
    List<Movie> getAllMovies(){
        return MovieRepository.findAll();
    }


    @GetMapping("/id/{id}")
    Movie getMovieById(@PathVariable Long id){
        return MovieRepository.findById(id).orElse(null);
    }

    // Finds a movie by its Title
    @GetMapping("/title/{title}")
    Movie getMovieByTitle(@PathVariable String title){
        return MovieRepository.findByTitle(title);
    }

    // Finds all movies with the same director
    @GetMapping("/director/{director}")
    List<Movie> getMovieByDirector(@PathVariable String director){
        return MovieRepository.findByDirector(director);
    }

    // Finds all movies in the same Genre
    @GetMapping("/genre/{genre}")
    List<Movie> getMovieByGenre(@PathVariable String genre){
        return MovieRepository.findByGenre(genre);
    }

    // Edits movie fields based on what is provided
    @PutMapping("/editMovie")
    Movie editMovie(@RequestBody Movie movie){
        return MovieRepository.save(movie);
    }

    // Deletes movie by ID
    @DeleteMapping("/id/{id}")
    public Movie deleteMovieById(@PathVariable Long id) {
        return MovieRepository.findById(id)
                .map(movie -> {
                    MovieRepository.delete(movie);
                    return movie;
                })
                .orElse(null);
    }
    // and remember your girlfriend always loves you <3

    //Deletes movie by title
    @DeleteMapping("/{title}")
    Movie deleteMovieByTitle(@PathVariable String title){
        Movie movie = MovieRepository.findByTitle(title);
        if(movie == null){
            return null;
        }
        MovieRepository.delete(movie);
        return movie;
    }
}
