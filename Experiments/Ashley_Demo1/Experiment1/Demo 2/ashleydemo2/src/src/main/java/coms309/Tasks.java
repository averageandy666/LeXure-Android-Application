package src.main.java.coms309;

/**
 *
 * @author Ashley Beagle
 */

/*@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to COMS 309";
    }

    @GetMapping("/{name}")
    public String welcome(@PathVariable String name) {
        return "Hello and welcome to COMS 309: " + name;
    }
}*/

import java.util.ArrayList;

public class Tasks {

    /**
     * taskDescription holds the name of a task that needs completed.
     */
    protected String description;

    /**
     * importance marks the level of priority a task has. 3 is high while 1 is low.
     */
    protected int importance;

    /**
     * completed is a boolean variable. If completed is true, then the task has been done.
     */
    protected boolean completed;

    /**
     *
     */
    private static int count = 0;

    /**
     *
     */
    private int id;

    /**
     * Tasks constructor. Initialize variables.
     * @param description
     * @param importance
     */
    public Tasks(int id, String description, int importance) {
        this.id = id;
        this.description = description;
        this.importance = importance;
        this.completed = false;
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

    public boolean isCompleted(){
        return completed;
    }

    public void setCompleted(boolean completed){
        this.completed = completed;
    }

    @Override
    /**
     *
     */
    public String toString(){
        if(isCompleted()) {
            return description + " is completed";
        } else {
            return description + " is not completed";
        }
    }
}
