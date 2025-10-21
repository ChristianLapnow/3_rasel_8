package cinematch.LikedMovies;

import cinematch.Movies.Movie;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

public class LikedMovie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String title;

    private String director;

    private String genre;

    private String description;

    //TODO Implement relation between User and Liked Movies
}
