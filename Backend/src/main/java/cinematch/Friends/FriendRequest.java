package cinematch.Friends;

import cinematch.Users.User;
import cinematch.Users.User_;
import cinematch.Friends.Friendship;
import cinematch.Friends.Friendship_;
import cinematch.Friends.FriendshipType;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Id;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.ManyToOne;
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
 * A FriendRequest is sent from a sender User to
 * a different recipient User.
 *
 * A FriendRequest can be sent to a User to join
 * a One-to-One friendship (e.g. I am requesting you to be
 * friends), or it can be sent to a User to join a group
 * (e.g. I am requesting you to join our group)
 *
 * Each Friendship can have multiple FriendRequests associated with it,
 * but each FriendRequest can only be mapped to a singular Friendship, 
 * hence the ManyToOne relation between FriendRequest and Friendship. The
 * Friendship will be the owning side, but we won't actually be using
 * this ownership at all, since the Friendship should be static on the
 * FriendRequest (we should never be changing the Friendship that a given
 * FriendRequest is associated with; it should be static on the
 * FriendRequest), unless perhaps we decide that we want the 'Admin' of the
 * group to be able to delete FriendRequests from the Friendship (Group) at
 * will.
 *
 * Each User can recieve multiple FriendRequests, and each FriendRequest
 * is sent to a single User, hence the OneToMany relation between
 * User and FriendRequest. The User class is the owning side, so
 * we must go through the User class to delete the request.
 *
 * The same relation applies to the sender User (OneToMany between
 * User and FriendRequest)
 */ 

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class FriendRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // non-owning side
    @ManyToOne
    private Friendship friendship;

    @ManyToOne
    private User sender;

    @ManyToOne
    private User recipient;

    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    public FriendRequest(Friendship friendship, User sender, User recipient) {
        if (sender == recipient) {
            throw new RuntimeException("cannot create a FriendRequest where the sender is the same as the reciever");
        }
        this.friendship = friendship;
        this.sender = sender;
        this.recipient = recipient;
        this.createdAt = new Date();
    }
}
