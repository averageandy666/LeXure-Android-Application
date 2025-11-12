package src.main.java.coms309;

/**
 *
 * @author Ashley Beagle
 */

import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.NoSuchElementException;

@RestController
public class NotesController {
    ArrayList<Notes> allNotes = new ArrayList<>();

    /**
     * Finds a note in the allNotes arraylist
     * @param id
     * @return
     */
    private Notes findNote(int id) {
        for (Notes note : allNotes) {
            if (note.getId() == id) {
                return note;
            }
        }
        return null;
    }

    /**
     * An arraylist that stores the notes
     * @return
     */
    @GetMapping("/note")
    public ArrayList<Notes> getAllNotes() {
        return allNotes;
    }

    /**
     * Creates a note
     * @param note
     * @return
     */
    @PostMapping("/note/create")
    public String createNote(@RequestBody Notes note) {
        System.out.println(note);
        allNotes.add(note);
        return "New note: "+ note.getName() + " created." + " Task/Note ID: " + note.getTaskId() + "/" + note.getId();
    }

    /**
     * Deletes a note
     * @param id
     * @return
     */
    @DeleteMapping("/note/remove/{id}")
    public ArrayList<Notes> deleteNote(@PathVariable int id) {
        Notes note = findNote(id);
        allNotes.remove(note);
        return allNotes;
    }

    /**
     * finds and returns a note by task.
     * @param taskId
     * @return
     */
    @GetMapping("/note/task/{taskId}")
    public ArrayList<ArrayList<String>> getTaskNotes(@PathVariable int taskId) {
        ArrayList<ArrayList<String>> results = new ArrayList<>();
        for (Notes note : allNotes) {
            if (note.getTaskId() == taskId) {
                ArrayList<String> thisNote = new ArrayList<>();
                thisNote.add(Integer.valueOf(note.getId()).toString());
                thisNote.add(note.getName());
                thisNote.add(note.getContents());
                results.add(thisNote);
            }
        }
        return results;
    }

    /**
     * finds and returns a note element.
     * @param id
     * @return
     */
    @GetMapping("/note/find/{id}")
   public Notes getNote(@PathVariable int id) {
        Notes note = findNote(id);
        if (note == null){
            // throw error and handle it to display when note cannot be Found.
            throw new NoSuchElementException("No note found with this id.");
        }
        return note;
    }

    /**
     * prints the contents of a note
     * @param id
     */
    @GetMapping("/note/contents/{id}")
    public String printNoteContents(@PathVariable int id){
        Notes note = findNote(id);
        if (note == null){
            // throw error and handle it to display when note cannot be Found.
            throw new NoSuchElementException("No note found with this id.");
        }
        return note.getContents();
    }

    /**
     * updates the name of a note
     * @param id
     * @param newNote
     * @return
     */
    @PutMapping("/note/update/{id}")
    public boolean updateNote(@PathVariable int id, @RequestBody Notes newNote) {
        Notes note = findNote(id);
        if (note == null){
            // throw error and handle it to display when note cannot be Found.
            throw new NoSuchElementException("No note found with this id.");
        }
        note.setContents(newNote.getContents());
        note.setName(newNote.getName());
        return true;
    }

}
