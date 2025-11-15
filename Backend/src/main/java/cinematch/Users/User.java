package cinematch.Users;

import cinematch.FavoriteMovies.FavoriteMovie;
import cinematch.Friends.Friendship;
import cinematch.Friends.Friendship_;
import cinematch.Friends.FriendRequest;
import cinematch.Friends.FriendRequest_;
import cinematch.Reviews.Review;
import cinematch.Reviews.Review_;

import cinematch.LikedMovies.LikedMovie;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.ManyToMany;

import com.fasterxml.jackson.annotation.JsonIgnore;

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

    private String avatarUrl;

    @JsonIgnore
    @ManyToMany(mappedBy=Friendship_.USERS, cascade = CascadeType.ALL)
    private Set<Friendship> friendships;

    @JsonIgnore
    @OneToMany(mappedBy=FriendRequest_.SENDER, cascade = CascadeType.ALL)
    private Set<FriendRequest> sentFriendRequests;

    @JsonIgnore
    @OneToMany(mappedBy=FriendRequest_.RECIPIENT, cascade = CascadeType.ALL)
    private Set<FriendRequest> recievedFriendRequests;

    @JsonIgnore
    @OneToMany(mappedBy=Review_.USER, cascade = CascadeType.ALL)
    private Set<Review> reviews;

    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<FavoriteMovie> favoriteMovies;

    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<LikedMovie> likedMovies;

}
