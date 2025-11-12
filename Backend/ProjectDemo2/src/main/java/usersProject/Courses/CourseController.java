package usersProject.Courses;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import usersProject.DiscussionPosts.DiscussionPostsRepository;
import usersProject.Users.User;
import usersProject.Users.UserRepository;

@RestController
public class CourseController {

    @Autowired
    CourseRepository courseRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    DiscussionPostsRepository discussionPostsRepository;

    private final String success = "{\"message\":\"success\"}";
    private final String failure = "{\"message\":\"failure\"}";

    @GetMapping(path = "/courses")
    List<usersProject.Courses.Course> getAllCourses(){
        return courseRepository.findAll();
    }

    @GetMapping(path = "/courses/{name}")
    usersProject.Courses.Course getCourseById(@PathVariable String name){
        return courseRepository.findByName(name);
    }

    @GetMapping(path = "/courses/users/{id}")
    ArrayList<String> getCourseByUserId(@PathVariable int id){
        return userRepository.findById(id).getCourses();
    }

    @PostMapping(path = "/courses")
    String createCourse(@Validated @RequestBody usersProject.Courses.Course course){
        if (courseRepository.findByName(course.getName()) != null) {
            return failure;
        }
        courseRepository.save(course);
        return success;
    }

    @PutMapping(path = "/courses/{name}")
    usersProject.Courses.Course updateCourse(@PathVariable String name, @RequestBody usersProject.Courses.Course request) {
        Optional<usersProject.Courses.Course> optionalCourse = Optional.ofNullable(courseRepository.findByName(name));

        if (optionalCourse.isEmpty()) {
            return null; // Or throw an exception
        }

        Course course = optionalCourse.get();
        course.setName(request.getName());
        course.setInstructor(request.getInstructor());
        course.setIsCourse(request.getIsCourse());
        course.setDays(request.getDays());
        course.setCreditHours(request.getCreditHours());
        return courseRepository.save(course);
    }

    @DeleteMapping(path = "/courses/{name}")
    String deleteCourse(@PathVariable String name){
        courseRepository.deleteByName(name);
        return success;
    }

    @PutMapping(path = "courses/{name}/users/{userId}")
    String assignUserToCourse(@PathVariable String name, @PathVariable int userId){
        User user = userRepository.findById(userId);
        Course course = courseRepository.findByName(name);
        if(user == null || course == null){
            return failure;
        }
        boolean isUserAssigned = course.getUsers().stream().anyMatch(existingUser -> existingUser.equals(user));
        if(!isUserAssigned){
            course.setUser(user);
            userRepository.save(user);
        }
        boolean isCourseAssigned = user.getCourses().stream().anyMatch(existingCourse -> existingCourse.equals(course));
        if(!isCourseAssigned){
            user.setCourse(course);
            courseRepository.save(course);
        }
        return success;
    }

    @DeleteMapping(path = "/remove/courses/{name}/users/{userId}")
    String removeUserFromCourse(@PathVariable String name, @PathVariable int userId){
        User user = userRepository.findById(userId);
        Course course = courseRepository.findByName(name);
        if(user == null || course == null){
            return failure;
        }

        course.removeUser(user);
        userRepository.save(user);

        user.removeCourse(course);
        courseRepository.save(course);

        return success;
    }

}

