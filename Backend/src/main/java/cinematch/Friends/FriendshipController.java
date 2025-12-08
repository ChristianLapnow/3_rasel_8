package cinematch.Friends;

import cinematch.Friends.Friendship;
import cinematch.Friends.FriendshipRepository;
import cinematch.Users.User;
import cinematch.Users.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author Trevor
 */ 

@RestController
@RequestMapping("/api/friends")
public class FriendshipController {

    @Autowired
    FriendshipRepository FriendshipRepository;

    @Autowired
    UserRepository UserRepository;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    // create a friendship between the given users
    @PostMapping("/create")
    public Friendship createFriendship(@RequestBody List<User> users){
        users.forEach(user -> {
            if (user == null)
                throw new NullPointerException("got null user while creating friendship");
        });

        Friendship friendship = new Friendship(users);
        FriendshipRepository.save(friendship);
        return friendship;
    }

    // get all of the friendships that a user is a part of
    @GetMapping("/user/{id}")
    public List<Friendship> getAllFriendships(@PathVariable int id) {
        User user = UserRepository.findById(id);

        return user.getFriendships().stream().collect(Collectors.toList());
    }

    // get all of the one-to-one (i.e. two user) friendships that the
    // user is a part of
    @GetMapping("/friendships/user/{id}")
    public List<Friendship> getOneToOneFriendships(@PathVariable int id) {

        User user = UserRepository.findById(id);

        return user.getFriendships()
            .stream()
            .filter(f -> f.getType() == FriendshipType.ONE_TO_ONE)
            .collect(Collectors.toList());
    }

    // get all of the group (i.e. more that two user) friendships that the
    // user is a part of
    @GetMapping("/groups/user/{id}")
    public List<Friendship> getGroupFriendships(@PathVariable int id) {

        User user = UserRepository.findById(id);

        return user.getFriendships()
            .stream()
            .filter(f -> f.getType() == FriendshipType.GROUP)
            .collect(Collectors.toList());
   }

    // deletes the friendship of given id
    @DeleteMapping("/delete/{friendshipId}")
    public String deleteUser(@PathVariable long friendshipId){
        FriendshipRepository.deleteById(friendshipId);
        return success;
    }
}
