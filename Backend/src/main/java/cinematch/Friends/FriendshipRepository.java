package cinematch.Friends;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import cinematch.Friends.Friendship;
import cinematch.Users.User;

import java.util.List;

/**
 * 
 * @author Trevor
 * 
 */ 

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {
    
    // Get the Friendship with the given id
    Friendship findById(int id);

    // Delets the Friendship of the given id
    void deleteById(int id);

    List<Friendship> findAllByUsersContaining(User user);
}
