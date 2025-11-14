package cinematch.Users;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import cinematch.Users.User;

import java.util.List;

/**
 * 
 * @author Trevor
 * 
 */ 

public interface UserRepository extends JpaRepository<User, Long> {
    
    User findById(int id);

    void deleteById(int id);

    User findByName(String name);

    List<User> findAllByName(String name);
}
