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


    // Finds a movie by its ID
    @GetMapping("/{id}")
    Movie getMovieById(@PathVariable int id){
        return MovieRepository.findById(id);
    }

    // Finds a movie by its Title
    @GetMapping("/{title}")
    Movie getMovieByTitle(@PathVariable String title){
        return MovieRepository.findByTitle(title);
    }

    // Finds all movies with the same director
    @GetMapping("/{director}")
    List<Movie> getMovieByDirector(@PathVariable String director){
        return MovieRepository.findByDirector(director);
    }

    // Finds all movies in the same Genre
    @GetMapping("/{genre}")
    List<Movie> getMovieByGenre(@PathVariable String genre){
        return MovieRepository.findByGenre(genre);
    }

    // Deletes movie by ID
    @DeleteMapping("/{id}")
    Movie deleteMovie(@PathVariable int id){
        Movie movie = MovieRepository.findById(id);
        if(movie == null){
            return null;
        }
        MovieRepository.delete(movie);
        return movie;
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
