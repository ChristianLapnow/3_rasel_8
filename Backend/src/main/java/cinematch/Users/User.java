package cinematch.Users;

import cinematch.FavoriteMovies.FavoriteMovie;
import cinematch.Friends.Friendship;
import cinematch.Friends.Friendship_;

import jakarta.persistence.*;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * 
 * @author Trevor and Akshat
 *
 * User class for interfacing with MariaDB via ORM
 */ 

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;

    @Email(regexp = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$",
            flags = Pattern.Flag.CASE_INSENSITIVE)
    private String email;

    private boolean admin;

    private boolean manager;

    private String password;

    // non-owning side
    @ManyToMany(mappedBy=Friendship_.USERS)
    private Set<Friendship> friendships;

    @OneToMany
    private Set<FavoriteMovie> favoriteMovies;

}
