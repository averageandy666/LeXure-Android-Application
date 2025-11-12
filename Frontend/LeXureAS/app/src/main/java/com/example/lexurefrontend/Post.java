package com.example.lexurefrontend;


import java.util.List;

/**
 * Post.java
 * Class representing a post object
 *
 * @author John Brittain
 * @data March 3, 2025
 */
public class Post {

    private final String author;
    private final String email;
    private final String timestamp;
    private String content;
    private final int id;
    private final String imageBase64;
    private int likes;
    private int dislikes;
    private Comment comment;
    private List<Comment> comments;
    private boolean commentVisible = false;
    boolean isliked;
    boolean isdisliked;

    /**
     * Constructor to initialize a Post object with the provided details.
     *
     * @param author    The username of the post author
     * @param email     The email of the post author
     * @param timestamp The timestamp when the post was created
     * @param content   The content of the post
     * @param id        The unique ID of the post
     * @param imageBase64     The image associated with the post (Base64)
     * @param likes     The number of likes the post has
     * @param dislikes  The number of dislikes the post has
     * @param comments  The list of comments associated with the post
     */
    public Post(String author, String email, String timestamp, String content, int id, String imageBase64,int likes, int dislikes, List<Comment> comments, boolean commentVisible) {
        this.author = author;
        this.email = email;
        this.timestamp = timestamp;
        this.content = content;
        this.id = id;
        this.imageBase64 = imageBase64;
        this.likes = likes;
        this.dislikes = dislikes;
        this.comments = comments;
        this.commentVisible = commentVisible;
    }

    /**
     * Gets the username of the post author.
     *
     * @return The username of the post author
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Gets the timestamp when the post was created.
     *
     * @return The timestamp of the post
     */
    public String getTimestamp() {
        return timestamp;
    }

    /**
     * Gets the content of the post.
     *
     * @return The content of the post
     */
    public String getContent() {
        return content;
    }

    /**
     * Gets the unique ID of the post.
     *
     * @return The ID of the post
     */
    public int getPostID() {
        return id;
    }

    /**
     * Gets the image associated with the post.
     *
     * @return The image of the post
     */
    public String getEmail() {
        return email;
    }

    /**
     * Gets the image associated with the post.
     * @return
     */
    public String getImage() {
        return imageBase64;
    }

    /**
     * Gets the number of likes for the post.
     * @return
     */
    public int getLikes() { return
            likes;
    }

    /**
     * Gets the number of dislikes for the post.
     * @return
     */
    public int getDislikes() {
        return dislikes;
    }

    /**
     * Gets the comment for the post.
     * @return
     */
    public Comment getComments() {
        return comment;
    }

    /**
     * Gets the list of comments for the post.
     * @return
     */
    public List<Comment> getCommentsList() {
        return comments;
    }

    /**
     * Gets the visibility of the comments for the post.
     */
    public boolean getCommentVisibility() {
        return commentVisible;
    }

    /**
     * Sets the number of likes for the post.
     * @param likes1
     */
    public void setLikes(int likes1) {
        likes = likes1;
    }

    /**
     * Sets the number of dislikes for the post.
     * @param dislikes1
     */
    public void setDislikes(int dislikes1) {
        dislikes = dislikes1;
    }

    /**
     * Sets commentVisible
     */
    public void setCommentVisibility(boolean commentVisible) {
        this.commentVisible = commentVisible;
    }


}

