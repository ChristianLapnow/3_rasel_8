package cinematch.Reviews;

import cinematch.Users.UserRepository;
import cinematch.Users.User;

import cinematch.Movies.Movie;
import cinematch.Movies.MovieRepository;

import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author Trevor
 */ 

@RestController
@RequestMapping("/api/reviews/")
public class ReviewController {

    @Autowired
    cinematch.Reviews.ReviewRepository ReviewRepository;

    @Autowired
    UserRepository UserRepository;

    @Autowired
    MovieRepository MovieRepository;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    // lists all of the reviews that belong to the user with given id
    @GetMapping("/user/{id}")
    List<Review> getUserReviews(@PathVariable int id){
        User user = UserRepository.findById(id);
        return ReviewRepository.findByUser(user);
    }

    // lists all of the reviews that belong to the movie with given id
    @GetMapping("/movie/{id}")
    List<Review> getMovieReviews(@PathVariable int id){
        Movie movie = MovieRepository.findById(id);
        return ReviewRepository.findByMovie(movie);
    }

    // create a movie
    @PostMapping("/create/")
    Review createMovie(@RequestBody Review review){
        ReviewRepository.save(review);
        return review;
    }

    @PatchMapping("/setComment")
    Review setComment(@RequestBody SetCommentRequest commentRequest) {
        Review existing = ReviewRepository.findById(commentRequest.review.getId());
        existing.setComment(commentRequest.newComment);
        return ReviewRepository.save(existing);
    }

    @PatchMapping("/setStars")
    Review setStars(@RequestBody SetStarsRequest starsRequest) {
        Review existing = ReviewRepository.findById(starsRequest.review.getId());
        existing.setStars(starsRequest.newStars);
        return ReviewRepository.save(existing);
    }

    // Deletes a review
    @Transactional
    @DeleteMapping("/{id}")
    String deleteUser(@PathVariable int id){
        ReviewRepository.deleteById(id);
        return success;
    }
}
