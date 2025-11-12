package src.main.java.coms309;

/**
 *
 * @author Ashley Beagle
 */


public class Notes {

    private String name;
    private String contents;

    private int id;

    private int taskId;

    public Notes(int id, int taskId, String contents, String name){
        this.id = id;
        this.taskId = taskId;
        this.contents = contents;
        this.name = name;
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTaskId() {
        return taskId;
    }


    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getId() {
        return id;
    }

    public String getContents(){
        return contents;
    }

    public void setContents(String contents) {
        this.contents = contents;
    }

    /**
     * prints the contents of a note.
     */
    public void outputNote(){
        System.out.println("Title: " + name + " " + contents);
        //System.out.println(noteName.getNoteContents());
    }
}
