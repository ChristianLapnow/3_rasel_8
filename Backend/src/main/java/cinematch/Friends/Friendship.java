package cinematch.Friends;

import cinematch.Users.User;
import cinematch.Friends.FriendshipType;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Id;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.Date;

/**
 * 
 * @author Trevor
 *
 * Each `User` is a part of multiple `Friendship`s, and each `Friendship`
 * is related to multiple `User`s, hence the ManyToMany relationship between
 * the two.
 *
 * In effect, this model implements the "group" functionality for the app,
 * but, we will consider that in the future. For now, it only serves to implement
 * the "friends" feature for Demo 2.
 *
 */ 

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Friendship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // owning side
    @ManyToMany
    private Set<User> users;

    @JsonIgnore
    @OneToMany
    private Set<FriendRequest> friendRequests;

    @Temporal(TemporalType.TIME)
    private Date createdAt;

    @Enumerated(EnumType.ORDINAL)
    private FriendshipType type;

    public Friendship(List<User> users) {
        if (users.size() < 2) {
            throw new RuntimeException("cannot create a friendship with less than 2 users: got " + users.size());
        }

        this.users = new HashSet<User>(users);
        this.createdAt = new Date();
        this.type = (users.size() == 2) ? FriendshipType.ONE_TO_ONE : FriendshipType.GROUP;
    }
}
