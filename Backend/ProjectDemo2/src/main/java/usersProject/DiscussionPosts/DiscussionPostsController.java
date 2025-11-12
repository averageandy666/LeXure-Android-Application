package usersProject.DiscussionPosts;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import usersProject.Users.User;
import usersProject.Users.UserController;
import usersProject.Users.UserRepository;

import java.util.List;
import java.util.Optional;

@RestController
public class DiscussionPostsController {
    @Autowired
    DiscussionPostsRepository DiscussionPostsRepository;
    @Autowired
    UserRepository userRepository;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    @GetMapping(path = "/posts")
    List<DiscussionPosts> getAllPosts(){
        return DiscussionPostsRepository.findAll();
    }

    @GetMapping(path = "/posts/{id}")
    DiscussionPosts getDiscussionPostById( @PathVariable int id){
        return DiscussionPostsRepository.findById(id);
    }

    @GetMapping(path = "/posts/user/{userid}")
    List<DiscussionPosts> getDiscussionPostsUser( @PathVariable int userid){
        return userRepository.findById(userid).getPosts();
    }


    @PostMapping(path = "/posts/add/{userID}")
    String createPost(@PathVariable int userID, @RequestBody DiscussionPosts post){
        if (post == null)
            return failure;
        post.setUser(userRepository.findById(userID));
        DiscussionPostsRepository.save(post);
        userRepository.findById(userID).addPosts(post);
        return success;
    }


    @PutMapping("/posts/{id}")
    DiscussionPosts updatePost(@PathVariable int id, @RequestBody DiscussionPosts request) {
        Optional<DiscussionPosts> optionalPost = Optional.ofNullable(DiscussionPostsRepository.findById(id));

        if (optionalPost.isEmpty()) {
            return null; // Or throw an exception
        }

        DiscussionPosts post = optionalPost.get();
        if (request.getMessage() != null) {
            post.setMessage(request.getMessage());
        }
        if (request.getTimestamp() != null) {
            post.setTimestamp(request.getTimestamp());
        }
        return DiscussionPostsRepository.save(post);
    }


    @GetMapping(path = "/posts/getID/{timestamp}")
    int getUserIdByEmail(@PathVariable String timestamp){
        DiscussionPosts temp = DiscussionPostsRepository.findByTimestamp(timestamp);
        if (temp == null){
            return -1;
        }
        return temp.getId();
    }

    @DeleteMapping(path = "/posts/{id}")
    String deletePost(@PathVariable int id){
        DiscussionPostsRepository.deleteById(id);
        return success;
    }





}
