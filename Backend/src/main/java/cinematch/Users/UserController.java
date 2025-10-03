package cinematch.Users;

import java.util.List;
import java.util.Map;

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

    // Finds all users
    @GetMapping("/")
    List<User> getAllUsers(){
        return UserRepository.findAll();
    }

    // Finds user by ID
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

    // Creates the user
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
        existingUser.setPassword(updatedUser.getPassword());

        UserRepository.save(existingUser);
        return success;
    }


    //Allows a user to be a manager and have permissions like add movies but not add friends to the same circle
    @PatchMapping("/setManager/{id}")
    public String patchManagerStatus(@PathVariable int id, @RequestBody Map<String, Boolean> request) {
        User existingUser = UserRepository.findById(id);
        if (existingUser == null) {
            return null;
        }

        Boolean isManager = request.get("manager");
        if (isManager == null) {
            return null;
        }

        existingUser.setManager(isManager);
        UserRepository.save(existingUser);

        return success;
    }

    //Allows a user to be an admin and have permissions like add movies and add friends
    @PatchMapping("/setAdmin/{id}")
    public String patchAdminStatus(@PathVariable int id, @RequestBody Map<String, Boolean> request) {
        User existingUser = UserRepository.findById(id);
        if (existingUser == null) {
            return null;
        }

        Boolean isAdmin = request.get("admin");
        if (isAdmin == null) {
            return null;
        }

        existingUser.setAdmin(isAdmin);
        UserRepository.save(existingUser);

        return success;
    }

    // Deletes an user
    @DeleteMapping("/{id}")
    String deleteUser(@PathVariable int id){
        UserRepository.deleteById(id);
        return success;
    }
}
