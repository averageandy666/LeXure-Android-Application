package usersProject.Courses;

import jakarta.persistence.*;
import usersProject.Tasks.Task;
import usersProject.Users.User;

import java.util.*;

/**
 *
 *
 * @author Ashley Beagle
 *
 */
@Entity
@Table(name = "Course")
public class Course {
    /*
     * The annotation @ID marks the field below as the primary key for the table created by springboot
     * The @GeneratedValue generates a value if not already present, The strategy in this case is to start from 1 and increment for each table
     */

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    @Id
    @Column(name = "course_id")
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "instructor")
    private String instructor;

    @Column(name = "days")
    private String days;

    private boolean isCourse;

    @Column(name = "creditHours")
    private int creditHours;

    @OneToMany(mappedBy = "userTasks", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks;

    @ManyToMany
    @JoinTable(
            name = "courseRegistered",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> users;




    /*
     * @OneToOne creates a relation between the current entity/table(Laptop) with the entity/table defined below it(User)
     * cascade is responsible propagating all changes, even to children of the class Eg: changes made to laptop within a user object will be reflected
     * in the database (more info : https://www.baeldung.com/jpa-cascade-types)
     * @JoinColumn defines the ownership of the foreign key i.e. the user table will have a field called laptop_id
     */
    //@OneToOne(cascade = CascadeType.ALL)
    //@JoinColumn(name = "laptop_id")
    //private Laptop laptop;

    public Course(String courseName, String instructorName, String days, int creditHours, boolean isCourse) {
        this.name = courseName;
        this.instructor = instructorName;
        this.isCourse = isCourse;
        this.days = days;
        this.creditHours = creditHours;
        users = new HashSet<>();
    }

    public Course() {
        users = new HashSet<>();
    }



    // =============================== Getters and Setters for each field ================================== //

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    public String getInstructor(){
        return instructor;
    }

    public void setInstructor(String name){
        this.instructor = name;
    }

    public boolean getIsCourse(){
        return isCourse;
    }

    public void setIsCourse(boolean isCourse){
        this.isCourse = isCourse;
    }

    public int getCreditHours(){
        return creditHours;
    }

    public void setCreditHours(int creditHours){
        this.creditHours = creditHours;
    }

    public String getDays(){
        return days;
    }

    public void setDays(String days){
        this.days = days;
    }

    public ArrayList<String> getUsers() {
        ArrayList<String> courseUsers = new ArrayList<>();
        for (User u : users) {
            courseUsers.add(u.getFirstName() + " " + u.getLastName());
        }
        return courseUsers;
    }

    public void setUsers(Set<User> users) {
        this.users = users;
    }

    public void setUser(User user){
        if(!users.contains(user)){
            users.add(user);
            user.setCourse(this);
        }
    }

    public void removeUser(User user){
        if(users.contains(user)){
            users.remove(user);
            user.removeCourse(this);
        }
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    public void addTasks(Task task){
        this.tasks.add(task);
        task.setCourse(this);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Course other = (Course) obj;
        if(id != other.getId()){
            return false;
        }
        return true;
    }

}

