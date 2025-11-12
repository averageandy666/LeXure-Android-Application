package com.example.lexurefrontend;


/**
 * Comment.java
 * Class representing a comment on a post.
 *
 * @author John Brittain
 * @data April 23, 2025
 */
public class Comment {
    private final String message;
    private final String timestamp;

    private final String author;

    /**
     * Constructs a Comment with the specified message and ID.
     *
     * @param message The text of the comment
     * @param timestamp timestamp of the comment
     */
    public Comment(String message, String timestamp, String author) {
        this.message = message;
        this.timestamp = timestamp;
        this.author = author;
    }

    /**
     * @return The content of the comment
     */
    public String getMessage() {
        return message;
    }

    /**
     * @return The timestamp of the comment
     */
    public String getTimestamp() {
        return timestamp;
    }

    /**
     * @return The author of the comment
     */
    public String getAuthor() {
        return author;
    }

}
