package cinematch.FavoriteMovies;

import cinematch.Friends.Friendship;
import cinematch.Friends.Friendship_;
import cinematch.Users.User;
import cinematch.Users.User_;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.jpa.repository.JpaRepository;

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
public class FavoriteMovie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String director;
    private String genre;
    private String description;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

}

