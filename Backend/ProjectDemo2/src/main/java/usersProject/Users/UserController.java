package usersProject.Users;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import usersProject.Courses.Course;
import usersProject.Courses.CourseRepository;
import usersProject.DiscussionPosts.DiscussionPostsRepository;

@RestController
public class UserController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    DiscussionPostsRepository discussionPostsRepository;

    @Autowired
    CourseRepository courseRepository;

    private final String success = "{\"message\":\"success\"}";
    private final String failure = "{\"message\":\"failure\"}";

    @GetMapping(path = "/users")
    List<User> getAllUsers(){
        return userRepository.findAll();
    }

    @GetMapping(path = "/users/{id}")
    User getUserById( @PathVariable int id){
        return userRepository.findById(id);
    }

    @GetMapping(path = "/users/courses/{id}")
    ArrayList<String> getUserByCourseId(@PathVariable int id){
        return courseRepository.findById(id).getUsers();
    }

    @PostMapping(path = "/users")
    String createUser(@Validated @RequestBody User user){
        if (user.equals(null))
            return failure;
        userRepository.save(user);
        return success;
    }


@PutMapping("/users/{id}")
User updateUser(@PathVariable int id, @RequestBody User request) {
    Optional<User> optionalUser = Optional.ofNullable(userRepository.findById(id));

    if (optionalUser.isEmpty()) {
        return null; // Or throw an exception
    }
    User user = optionalUser.get();
    if (request.getFirstName() != null) {
        user.setFirstName(request.getFirstName());
    }

    if (request.getLastName() != null) {
        user.setLastName(request.getLastName());
    }
    if (request.getEmail() != null) {
        user.setEmail(request.getEmail());
    }

    user.setIsStudent(request.getIsStudent());

    if (request.getPassword() != null) {
        user.setPassword(request.getPassword());
    }

    return userRepository.save(user);
}

    @GetMapping(path = "/users/getID/{email:.+}")
    int getUserIdByEmail(@PathVariable String email){
        User usr = userRepository.findByEmail(email);
        if (usr == null){
            return -1;
        }

        return usr.getId();
    }

    @DeleteMapping(path = "/users/{id}")
    String deleteUser(@PathVariable int id){
        try {
            // Find the user
            User user = userRepository.findById(id);
            if (user == null) {
                return failure; // User not found
            }

            user.removeAllCourses();

            userRepository.save(user);

            // Now delete the user
            userRepository.deleteById(id);
            return success;
        } catch (Exception e) {
            // Log the exception if needed: e.g., logger.error("Delete failed", e);
            return failure;
        }
    }

    @PostMapping(path = "/users/login")
    User loginUser(@Validated @RequestBody LoginUser loginUser) {
        boolean success;
       User usr = userRepository.findByEmail(loginUser.getEmail());
        success = ((loginUser.getEmail().equals(usr.getEmail())) && (loginUser.getPassword().equals(usr.getPassword())));
       if(usr == null){
           return null;
       }
        if (success){
            return userRepository.findByEmail(loginUser.getEmail());
        }

       return null;
    }

}
