package usersProject.Tasks;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import usersProject.Courses.CourseRepository;
import usersProject.Users.UserRepository;

/**
 *
 * @author Ashley Beagle
 *
 */
@RestController
public class TaskController {

    @Autowired
    TaskRepository taskRepository;

    @Autowired
    CourseRepository courseRepository;

    @Autowired
    UserRepository userRepository;

    private final String success = "{\"message\":\"success\"}";
    private final String failure = "{\"message\":\"failure\"}";

    @GetMapping(path = "/tasks")
    List<Task> getAllTasks(){
        return taskRepository.findAll();
    }

    @GetMapping(path = "/tasks/{id}")
    Task getTaskById(@PathVariable int id){
        return taskRepository.findById(id);
    }

    @GetMapping(path = "/tasks/user/{userid}")
    List<Task> getTaskUser( @PathVariable int userid){
        return userRepository.findById(userid).getTasks();
    }

    @GetMapping(path = "/tasks/course/{courseName}")
    List<Task> getTaskCourse( @PathVariable String courseName){
        return courseRepository.findByName(courseName).getTasks();
    }

    @PostMapping(path = "/tasks/add/{userID}/{courseName")
    String createTask(@PathVariable int userID, @PathVariable String courseName, @RequestBody Task task){
        if (task == null) {
            return failure;
        }
        task.setUser(userRepository.findById(userID));
        task.setCourse(courseRepository.findByName(courseName));
        taskRepository.save(task);
        userRepository.findById(userID).addTasks(task);
        return success;
    }


    @PutMapping("/tasks/{id}")
    Task updateTask(@PathVariable int id, @RequestBody Task request) {
        Optional<Task> optionalTask = Optional.ofNullable(taskRepository.findById(id));

        if (optionalTask.isEmpty()) {
            return null; // Or throw an exception
        }

        Task task = optionalTask.get();
        task.setUser(request.getUser());
        task.setDescription(request.getDescription());
        task.setImportance(request.getImportance());
        task.setIsCompleted(request.getIsCompleted());
        return taskRepository.save(task);
    }


   /* @GetMapping(path = "/posts/getID/{timestamp}")
    int getUserIdByEmail(@PathVariable String timestamp){
        Task temp = courseRepository.findBy(timestamp);
        if (temp == null){
            return -1;
        }
        return temp.getId();
    }*/

    @DeleteMapping(path = "/tasks/{id}")
    String deleteTask(@PathVariable int id){
        taskRepository.deleteById(id);
        return success;
    }

  /*  @PutMapping("/tasks/setDate")
    public ResponseEntity<List<Task>> setTaskDueDate(){
        task.setDueDate(LocalDateTime.now().plusDays(3));
        return ResponseEntity.ok(tasks);
    }

    @PutMapping("/tasks/updateDate/{taskId}")
    public ResponseEntity<Task> updateDueDate(@PathVariable int taskId, @RequestBody Task task) {
        Task task1 = taskService.updateDueDate(taskId, task.getDueDate());
        if (task1 != null) {
            return ResponseEntity.ok(task1);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/tasks/overdue")
    public ResponseEntity<List<Task>> getOverdueTasks() {
        return ResponseEntity.ok(taskService.getOverdueTasks());
    }

    @GetMapping("/tasks/dueBefore/{date}")
    public ResponseEntity<List<Task>> getTasksBeforeDate(@PathVariable String dueDate) {
        LocalDateTime deadline = LocalDateTime.parse(dueDate);
        List<Task> tasks = taskService.getTasksBefore(deadline);
        return ResponseEntity.ok(tasks);
    }*/
}

