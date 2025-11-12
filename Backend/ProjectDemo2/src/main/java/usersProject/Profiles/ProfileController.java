package usersProject.Profiles;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import usersProject.DiscussionPosts.DiscussionPosts;
import usersProject.DiscussionPosts.DiscussionPostsRepository;
import usersProject.Users.UserRepository;
import usersProject.Users.User;
import usersProject.Users.UserController;

import java.awt.*;
import java.util.List;
import java.util.Optional;

@RestController
public class ProfileController {

    @Autowired
    ProfileRepository profileRepository;

    @Autowired
    UserRepository userRepository;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    /*@GetMapping(path = "/profiles")
    List<Profile> getAllProfiles(){
        return profileRepository.findAll();
    }*/

    @GetMapping(path = "/profile/{userid}")
    Profile getProfileByEmail(@PathVariable int id){
        return profileRepository.findById(id);
    }

    @RequestMapping(value = "/api/image/save", method = RequestMethod.POST)
    public void addImage(@RequestBody Image image) {
        ProfileController imageService = null;
        imageService.addImage(image);  //TODO
    }

    @PostMapping(path = "/profile/add/{userID}")
    String createProfile(@PathVariable int id, @RequestBody Profile profile){
        User user = userRepository.findById(id);
        if (profile == null) {
            return failure;
        }
        user.setProfile(profile);
        profile.setUser(user);
        profileRepository.save(profile);
        userRepository.save(user);
        return success;
    }

    @PutMapping("/profile/{id}")
    String updateProfile(@PathVariable int id, @RequestBody Profile request) {
        Profile profile = profileRepository.findById(id);

        if (profile == null) {
            return failure;
        }

        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }
        if (request.getAttending() != null) {
            profile.setAttending(request.getAttending());
        }
        if (request.getProfilePic() != null) {
            profile.setProfilePic(request.getProfilePic());
        }
        if (request.getProfileBanner() != null) {
            profile.setProfileBanner(request.getProfileBanner());
        }

        profileRepository.save(profile);
        return success;
    }

    @DeleteMapping(path = "/profile/{id}")
    String deleteProfile(@PathVariable int id){
        Profile profile = profileRepository.findById(id);
        if (profile == null) {
            return failure;
        }
        User user = profile.getUser();
        if(user != null){
            user.removeProfile();
            userRepository.save(user);
        }

        profileRepository.deleteById(id);
        return success;
    }
}
