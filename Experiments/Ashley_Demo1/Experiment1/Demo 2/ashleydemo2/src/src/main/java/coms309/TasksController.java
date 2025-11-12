package src.main.java.coms309;

/**
 *
 * @author Ashley Beagle
 */

import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.NoSuchElementException;

//@Controller
@RestController
public class TasksController {
    //@Autowired
    //public taskRepository repository;
    /**
     * An arraylist to hold all tasks
     */
    ArrayList<Tasks> allTasks = new ArrayList<>();


    @GetMapping("/task")
    public ArrayList<Tasks> getAllTasks() {
        return allTasks;
    }
    /*public @ResponseBody Iterable<task> getAllTasks() {
        return repository.findAll();
    }*/

    /*@PostMapping("/task/create")
    public  String createTask(@RequestBody Tasks task) {
        System.out.println(task);
        allTasks.put(task.getTaskDescription(), task);
        return "New task created: "+ task.getTaskDescription() + " priority: " + task.getImportance() + ".";
    }*/

    /**
     * Creates a task
     * @param task
     * @return
     */
    @PostMapping("/task/create")
    public  String createTask(@RequestBody Tasks task) {
        System.out.println(task);
        allTasks.add(task);
        return "New task created: "+ task.getDescription() + " priority: " + task.getImportance() + "." + " Task ID: " + task.getId();
    }

    /**
     * Deletes a task
     * @param id
     * @return
     */
    @DeleteMapping("/task/remove/{id}")
    public Boolean deleteTask(@PathVariable int id) {
        Tasks thisTask = findTask(id);
        if (thisTask != null) {
            allTasks.remove(thisTask);
            return true;
        }
        return false;
    }

    /**
     * Finds a task in the allTasks arraylist
     * @param id
     * @return
     */
    private Tasks findTask(int id) {
        for (Tasks task : allTasks) {
            if (task.getId() == id) {
                return task;
            }
        }
        return null;
    }

    /**
     * Finds and returns a task
     * @param id
     * @return
     */
    @GetMapping("/task/find/{id}")
    public Tasks getTask(@PathVariable int id) {
        Tasks thisTask = findTask(id);
        if (thisTask == null) {
            // throw error and handle it to display when task cannot be Found.
            throw new NoSuchElementException("No task found with this name.");
        }
        return thisTask;
    }

    /**
     * Marks a task as completed
     * @param id
     */
    @GetMapping("/task/complete/{id}")
    public void markAsCompleted(@PathVariable int id){
        Tasks thisTask = findTask(id);
        if (thisTask == null) {
            //TODO throw error and handle it to display when task cannot be Found.
            throw new NoSuchElementException("No task found with this name.");
        }
        thisTask.setCompleted(true);
    }

    /**
     * Updates the name of a task
     * @param id
     * @param task
     * @return
     */
    @PutMapping("/task/rename/{id}")
    public Tasks updateTask(@PathVariable int id, @RequestBody Tasks task) {
        Tasks thisTask = findTask(id);
        if (thisTask == null) {
            //throw error and handle it to display when task cannot be Found.
            throw new NoSuchElementException("No task found with this name.");
        }
        thisTask.setDescription(task.getDescription());
        thisTask.setImportance(task.getImportance());
        return thisTask;
    }
}
