package cinematch.Movies;

import cinematch.Reviews.Review;
import cinematch.Reviews.Review_;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import org.springframework.data.jpa.repository.JpaRepository;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Set;


/**
 * @author Akshat Sachin Valse
 *
 * Movie class for interfacing with MariaDB via Hibernate ORM
 */


@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String director;

    private String genre;

    private String description;

    @JsonIgnore
    @OneToMany(mappedBy=Review_.MOVIE)
    private Set<Review> reviews;

}
