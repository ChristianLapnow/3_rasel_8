package cinematch.Users;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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

    // This implements the login functionality for our app
    @GetMapping("/login")
    User loginUser(@RequestParam String username, @RequestParam String password){
        User u = UserRepository.findByName(username);

        if(u == null){
            return null;
        }

        if(u.getPassword().equals(password)){
            return u;
        }

        return null;
    }

    @PostMapping("/")
    String createUser(@RequestBody User user){
        if (user == null)
            return failure;

        UserRepository.save(user);
        return success;
    }

    // Allows the user to fully update their information except username
    @PutMapping("/updateInfo/{id}")
     String updateUser(@PathVariable int id, @RequestBody User updatedUser) {
        User existingUser = UserRepository.findById(id);
        if (existingUser == null) {
            return failure;
        }

        existingUser.setName(updatedUser.getName());
        existingUser.setEmail(updatedUser.getEmail());

        UserRepository.save(existingUser);
        return success;
    }

    // Allows the user to deactivate update their account
    @PutMapping("/deactivate/{id}")
     String updateActivity(@PathVariable int id, @RequestBody User updatedUser) {
        User existingUser = UserRepository.findById(id);
        if (existingUser == null) {
            return failure;
        }

        existingUser.setActive(updatedUser.getActive());

        UserRepository.save(existingUser);
        return success;
    }

    @DeleteMapping("/{id}")
    String deleteUser(@PathVariable int id){
        UserRepository.deleteById(id);
        return success;
    }
}
