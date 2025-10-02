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

}
