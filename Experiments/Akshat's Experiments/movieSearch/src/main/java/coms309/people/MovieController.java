package coms309.people;

import org.springframework.web.bind.annotation.*;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Akshat Sachin Valse
 */

@RestController
public class MovieController {

    // Note that there is only ONE instance of PeopleController in 
    // Springboot system.
    HashMap<String, Movie> movieList = new  HashMap<>();

    //CRUDL (create/read/update/delete/list)
    // use POST, GET, PUT, DELETE, GET methods for CRUDL

    // THIS IS THE LIST OPERATION
    // gets all the people in the list and returns it in JSON format
    // This controller takes no input. 
    // Springboot automatically converts the list to JSON format 
    // in this case because of @ResponseBody
    // Note: To LIST, we use the GET method
    @GetMapping("/allMovies")
    public  HashMap<String,Movie> getAllMovies() {
        return movieList;
    }

    // THIS IS THE CREATE OPERATION
    // springboot automatically converts JSON input into a movie object and
    // the method below enters it into the list.
    // It returns a string message in THIS example.
    // in this case because of @ResponseBody
    // Note: To CREATE we use POST method
    @PostMapping("/newMovie")
    public  String createMovie(@RequestBody Movie movie) {
        System.out.println(movie);
        movieList.put(movie.getMovieName(), movie);
        return "New Movie "+ movie.getMovieName() + " Saved to Database";
    }

    // THIS IS THE READ OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We extract the movie from the HashMap.
    // springboot automatically converts Movie to JSON format when we return it
    // in this case because of @ResponseBody
    // Note: To READ we use GET method
    @GetMapping("/movie/{movieName}")
    public Movie getMovie(@PathVariable String movieName) {
        Movie p = movieList.get(movieName);
        return p;
    }

    // THIS IS A GET METHOD
    // RequestParam is expected from the request under the key "name"
    // returns all names that contains value passed to the key "name"
    @GetMapping("/movie/contains")
    public List<Movie> getMovieByName(@RequestParam("name") String name) {
        List<Movie> res = new ArrayList<>();
        for (Movie p : movieList.values()) {
            if (p.getMovieName().contains(name) || p.getMovieName().contains(name))
                res.add(p);
        }
        return res;
    }

    //THIS IS A GET METHOD
    //We can search movies that fit a certain attribute
    @GetMapping("/movie/search")
    public List<Movie> searchMovie(
            @RequestParam(required = false) String year,
            @RequestParam(required = false) String director) {

        return movieList.values().stream()
                .filter(p -> year == null
                        || (p.getYear() != null && p.getYear().toLowerCase().contains(year.toLowerCase())))
                .filter(p -> director == null
                        || (p.getDirector() != null && p.getDirector().toLowerCase().contains(director.toLowerCase())))
                .toList();
    }


    // THIS IS THE UPDATE OPERATION
    // We extract the movie from the HashMap and modify it.
    // Springboot automatically converts the Movie to JSON format
    // Springboot gets the PATHVARIABLE from the URL
    // Here we are returning what we sent to the method
    // in this case because of @ResponseBody
    // Note: To UPDATE we use PUT method
    @PutMapping("/movie/{movieName}")
    public Movie updateMovie(@PathVariable String movieName, @RequestBody Movie p) {
        movieList.replace(movieName, p);
        return movieList.get(movieName);
    }

    // UPDATE using RequestParam and ResponseBody with alternate style of declaring params
    @PutMapping(
            value="/movie",
            params = { "movieName" }
    )
    public Movie updateMovie2(@RequestParam("movieName") String movieName, @RequestBody Movie p) {
        movieList.replace(movieName, p);
        return movieList.get(movieName);
    }

    // THIS IS THE DELETE OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We return the entire list -- converted to JSON
    // in this case because of @ResponseBody
    // Note: To DELETE we use delete method
    
    @DeleteMapping("/movie/{movieName}")
    public HashMap<String, Movie> deleteMovie(@PathVariable String movieName) {
        movieList.remove(movieName);
        return movieList;
    }
}

