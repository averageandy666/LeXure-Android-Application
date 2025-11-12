package usersProject.Users;

import jakarta.persistence.*;
import usersProject.Courses.Course;
import usersProject.DiscussionPosts.DiscussionPosts;
import usersProject.Profiles.Profile;
import usersProject.Tasks.Task;

import java.util.*;


/**
 *
 * @author Chris Hausner
 * 
 */ 

@Entity
@Table
public class User {

     /* 
     * The annotation @ID marks the field below as the primary key for the table created by springboot
     * The @GeneratedValue generates a value if not already present, The strategy in this case is to start from 1 and increment for each table
     */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private int id;

    @Column(name = "firstName")
    private String firstName;

    @Column(name = "lastName")
    private String lastName;

    @Column(name = "password")
    private String password;

    @Column(name = "email")
    private String email;

    @Column(name = "isStudent")
    private boolean isStudent;

    @OneToOne(mappedBy = "userProfile", cascade = CascadeType.ALL)
    @JoinColumn(name = "profile_id")
    private Profile profile;

    //One-to-many relation with posts.
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DiscussionPosts> posts;

    @OneToMany(mappedBy = "userTasks", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks;

    @ManyToMany(mappedBy = "users", cascade = CascadeType.PERSIST)
    private Set<Course> courses;

    public User(String firstName, String lastName, String password, String email, boolean isStudent) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
        this.email = email;
        this.isStudent = isStudent;
        posts = new ArrayList<>();
        courses = new HashSet<>();
    }

    public User() {
        posts = new ArrayList<>();
        courses = new HashSet<>();
    }

    // =============================== Getters and Setters for each field ================================== //

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public String getFirstName(){
        return firstName;
    }

    public void setFirstName(String name){
        this.firstName = name;
    }

    public String getLastName(){
        return lastName;
    }

    public void setLastName(String name){
        this.lastName = name;
    }


    public String getEmail(){
        return email;
    }

    public void setEmail(String email){
        this.email = email;
    }


    public String getPassword(){
        return password;
    }

    public void setPassword(String pass){
        this.password = pass;
    }


    public boolean getIsStudent(){
        return isStudent;
    }

    public void setIsStudent(boolean isStudent){
        this.isStudent = isStudent;
    }

    public List<DiscussionPosts> getPosts() {
        return posts;
    }


    public void setPosts(List<DiscussionPosts> phones) {
        this.posts = posts;
    }

    public void addPosts(DiscussionPosts post){
        this.posts.add(post);
        post.setUser(this);
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    public void addTasks(Task task){
        this.tasks.add(task);
        task.setUser(this);
    }

    public ArrayList<String> getCourses() {
        ArrayList<String> userCourses = new ArrayList<>();
        for (Course c : courses) {
            userCourses.add(c.getName());
        }
        return userCourses;
    }

    public void removeAllCourses(){
        List<Course> coursesCopy = new ArrayList<>(courses); // Create a copy
        for (Course course : coursesCopy) {
            course.removeUser(this); // Remove user from course
            this.removeCourse(course); // Remove course from user
        }


    }

    public void setCourses(Set<Course> ccourses) {
        this.courses = courses;
    }

    public void setCourse(Course course){
        if(!courses.contains(course)){
            courses.add(course);
            course.setUser(this);
        }
    }

    public void removeCourse(Course course){
        if(courses.contains(course)){
            courses.remove(course);
            course.removeUser(this);
        }
    }

    public void setProfile(Profile profile) {
        if(this.profile == null){
            return;
        }

        this.profile = profile;

        if(profile != null){
            profile.setUserProfile(this);
        }
    }
    public void removeProfile() {
        if(this.profile != null){
            Profile prevProfile = profile;
            this.profile = null;
            prevProfile.setUserProfile(null);
        }
    }

    public Profile getProfile(){
       return profile;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        User other = (User) obj;
        if(id != other.getId()){
            return false;
        }
        return true;
    }
}
