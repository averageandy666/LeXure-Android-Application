package usersProject.Tasks;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import usersProject.Courses.Course;
import usersProject.Users.User;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 *
 * @author Ashley Beagle
 *
 */
@Entity
@Table(name = "Task")
public class Task {

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    @Id
    @Column(name = "task_id")
    private int id;

    @Column(name = "description")
    protected String description;

    @Column(name = "importance")
    protected int importance;

    @Column(name = "isCompleted")
    protected boolean isCompleted;

    @Column(nullable = false)
    private LocalDateTime dueDate;

    @ManyToOne
    @JoinColumn(name = "course_id")
    @JsonIgnore
    private Course course;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    public Task(String description, int importance) {
        this.description = description;
        this.importance = importance;
        this.isCompleted = false;
    }

    public Task(){}

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getDescription(){
        return description;
    }

    public void setDescription(String description){
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int Id) {
        this.id = id;
    }

    public int getImportance() {
        return importance;
    }

    public String getImportanceString(){
        if(importance == 3){
            return "High priority";
        } else if(importance == 2){
            return "Mid priority";
        } else if(importance == 1){
            return "Low priority";
        } else {
            return "No priority given";
        }
    }

    public void setImportance(int importance){
        this.importance = importance;
    }

    public boolean getIsCompleted(){
        return isCompleted;
    }

    public void setIsCompleted(boolean isCompleted){
        this.isCompleted = isCompleted;
    }

    private Task findTask(ArrayList<Task> tasks) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                return task;
            }
        }
        return null;
    }

    public Course getCourse(){
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public LocalDateTime getDueDate(){
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public void setName(String description) {
        this.description = description;
    }

    public String getName() {
        return description;
    }
}
