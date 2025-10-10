package cinematch.Friends;

import cinematch.Users.User;
import cinematch.Users.UserRepository;
import cinematch.Friends.Friendship;
import cinematch.Friends.FriendshipRepository;
import cinematch.Friends.FriendRequest;
import cinematch.Friends.FriendRequestRepository;

import cinematch.Friends.FriendRequestCreation;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author Trevor
 */ 

@RestController
@RequestMapping("/api/friends/requests")
public class FriendRequestController {

    @Autowired
    FriendRequestRepository FriendRequestRepository;

    @Autowired
    FriendshipRepository FriendshipRepository;

    @Autowired
    UserRepository UserRepository;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    /*
     * Creates the FriendRequest from the sender to the recipient
     *
     * If the friendshipId does not correspond to any currently instantiated
     * Friendship, or is not given, then the Friendship will be created of a
     * One-to-One type (as opposed to the Group type) between the two users
     *
     * Importantly, the caller of the API can pass in a value of -1 for the "friendshipId"
     * field in the request body to force the backend to create a new Friendship entity to
     */
    @PostMapping("/create")
    FriendRequest createFriendRequest(@RequestBody FriendRequestCreation friendRequestCreation) {

        int senderId = friendRequestCreation.getSenderId();
        int recipientId = friendRequestCreation.getRecipientId();
        int friendshipId = friendRequestCreation.getFriendshipId();

        User sender = UserRepository.findById(senderId);
        User recipient = UserRepository.findById(recipientId);

        if (sender == null)
            throw new RuntimeException("Could not find valid sender for FriendRequest - user of id: " + senderId + " not found"); 

        if (recipient == null)
            throw new RuntimeException("Could not find valid recipient for FriendRequest - user of id: " + recipientId + " not found"); 

        Friendship friendship;
        if (friendshipId == -1)
        {
            friendship = new Friendship(List.of(sender, recipient));
            FriendshipRepository.save(friendship);

        } else { // only search the database for the friendship if the id is not -1
            friendship = FriendshipRepository.findById(friendshipId);
            if (friendship == null)
                throw new RuntimeException("Could not find valid Friendship entity when creating FriendRequest. Could not find Friendship of id: " + friendshipId);
        }

        FriendRequest friendRequest = new FriendRequest(friendship, sender, recipient);
        FriendRequestRepository.save(friendRequest);

        return friendRequest;
    }

    /*
     * Lists all of the pending FriendRequests recieved by the given user
     */
    @GetMapping("/recieved/{userId}")
    List<FriendRequest> listFriendRequestsRecieved(@PathVariable int userId) {
        User user = UserRepository.findById(userId);
        return user.getRecievedFriendRequests().stream().collect(Collectors.toList());
    }

    /*
     * Lists all of the pending FriendRequests sent by the given user
     */
    @GetMapping("/sent/{userId}")
    List<FriendRequest> listFriendRequestsSent(@PathVariable int userId) {
        User user = UserRepository.findById(userId);
        return user.getSentFriendRequests().stream().collect(Collectors.toList());
    }

    /*
     * Deletes the FriendRequest of the given id
     */
    @DeleteMapping("/delete/{friendRequestId}")
    String deleteFriendRequest(@PathVariable int friendRequestId) {
        FriendRequestRepository.deleteById(friendRequestId);
        return success;
    }
}
