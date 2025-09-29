package cinematch.Users;

import java.util.List;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cinematch.Users.User;
import cinematch.Users.UserRepository;

/**
 * @author Akshat and Trevor
 */ 

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    UserRepository UserRepository;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    @GetMapping("/")
    List<User> getAllUsers(){
        return UserRepository.findAll();
    }

    @GetMapping(path = "/{id}")
    User getUserById(@PathVariable int id){
        return UserRepository.findById(id);
    }

    @PostMapping("/")
    String createUser(@RequestBody User user){
        if (user == null)
            return failure;
        
        UserRepository.save(user);
        return success;
    }

    // Allows the user to fully update their information
    @PutMapping("/id")
    String updateUser(@RequestBody User user) {
        if (user == null){
            return failure;
        }
        UserRepository.save(user);
        return success;
    }

    @DeleteMapping("/{id}")
    String deleteUser(@PathVariable int id){
        UserRepository.deleteById(id);
        return success;
    }
}
