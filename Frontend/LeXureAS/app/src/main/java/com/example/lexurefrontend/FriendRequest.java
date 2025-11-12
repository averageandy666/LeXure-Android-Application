package com.example.lexurefrontend;

/**
 * File: FriendRequest.java
 *
 * Object declaration of a friend request
 * @author Cade Collison
 * @date March 13, 2025
 */
public class FriendRequest {

    private final int requestID;
    private final int otherUserID;
    private final String firstName;
    private final String role;
    private final String otherUserEmail;

    public FriendRequest(int requestID, int otherUserID, String firstName, String role, String otherUserEmail) {
        this.requestID = requestID;
        this.otherUserID = otherUserID;
        this.firstName = firstName;
        this.role = role;
        this.otherUserEmail = otherUserEmail;
    }

    public int getRequestID() { return this.requestID; }
    public int getOtherUserID() { return this.otherUserID; }
    public String getFirstName() { return this.firstName; }
    public String getRole() { return this.role; }
    public String getOtherUserEmail() { return this.otherUserEmail; }
}
