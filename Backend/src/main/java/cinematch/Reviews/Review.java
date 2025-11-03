package cinematch.Reviews;

import cinematch.Users.User;
import cinematch.Movies.Movie;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * @author Trevor
 */ 

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    /*
     * each review has one user,
     * each user has many reviews
     */
    @ManyToOne
    User user;

    /*
     * each review has one movie,
     * many reviews have the same movie
     */
    @ManyToOne
    private Movie movie;

    // the star rating of the movie
    int stars;

    // the comment for the review
    private String comment;
}

