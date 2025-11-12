package usersProject.DiscussionPosts;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import usersProject.Users.User;


/**
 *
 * @author Chris Hausner
 *
 */

@Entity
@Table(name = "DiscussionPosts")
public class DiscussionPosts {

    /*
     * The annotation @ID marks the field below as the primary key for the table created by springboot
     * The @GeneratedValue generates a value if not already present, The strategy in this case is to start from 1 and increment for each table
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "message")
    private String message;
    @Column(name = "timestamp")
    private String timestamp;
    @Column(name = "author")
    private String author;
    @Column(name = "authorEmail")
    private String authorEmail;


    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;



    public DiscussionPosts(String message, String timestamp) {
        this.message = message;
        this.timestamp = timestamp;
        if (this.user != null) {
            this.authorEmail = user.getEmail();
            this.author = user.getFirstName() + " " + user.getLastName();
        }
        else
            author = "n/a";
    }

    public DiscussionPosts() {
    }

    // =============================== Getters and Setters for each field ================================== //

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            this.authorEmail = user.getEmail();
            this.author = user.getFirstName() + " " + user.getLastName();
        }
    }

    public String getAuthorEmail() {
        return authorEmail;
    }


    public String getAuthor() {
        return author;
    }


    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }



}
