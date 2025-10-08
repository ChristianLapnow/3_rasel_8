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

public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {
    
    FriendRequest findById(int id);

    void deleteById(int id);
}
