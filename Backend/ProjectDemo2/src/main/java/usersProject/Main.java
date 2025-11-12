package usersProject;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;


import usersProject.Courses.Course;
import usersProject.DiscussionPosts.DiscussionPosts;
import usersProject.Users.User;
import usersProject.Users.UserRepository;
import usersProject.Courses.CourseRepository;
import usersProject.DiscussionPosts.DiscussionPostsRepository;



@SpringBootApplication
@EnableJpaRepositories
class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }


    /**
     * 
     * @param userRepository repository for the User entity
     * Creates a commandLine runner to enter dummy data into the database
     * As mentioned in User.java just associating the Laptop object with the User will save it into the database because of the CascadeType
     */
    @Bean
    CommandLineRunner initUser(UserRepository userRepository, DiscussionPostsRepository DiscussionPostsRepository) {
        return args -> {
            //BELOW is only needed when initalizing. If u keep thios in then it will run and add the same people each time started
            User user1 = new User("Chris", "Hausner", "password", "chris44@iastate.edu", true);
            User user2 = new User("Cade", "Collision", "root", "cade@iastate.edu", true);
            User user3 = new User("John", "Brittain", "admin", "john@iastate.edu", true);
            User user4 = new User("Ashley", "Beagle", "pass", "ashley@iastate.edu", true);
            userRepository.save(user1);
            DiscussionPosts post1 = new DiscussionPosts( "Hello, this is a test post!", "02-17-2025@3:27pm");
            post1.setUser(user1); // Associate the post with the user

            DiscussionPostsRepository.save(post1);
            userRepository.save(user2);
            userRepository.save(user3);
            userRepository.save(user4);


            //public Course(String courseName, String instructorName, boolean isCourse)
          /*  Course course1 = new Course("CPRE288", "Diane", true);
            Course course2 = new Course("COMS309", "Simantra", true);
            Course course3 = new Course("CYBE231", "Julie", true);
            Course course4 = new Course("EE230", "Nathan", true);

            courseRepository.save(course1);
            courseRepository.save(course2);
            courseRepository.save(course3);
            courseRepository.save(course4);*/

        };
    }
}
