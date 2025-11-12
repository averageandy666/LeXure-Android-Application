package com.example.lexurefrontend;

/**
 * AppNotification.java
 *
 * Class for a notifcation including getters and setters
 * @author John Brittain
 * @date March 21, 2025
 */
public class AppNotification {
    private final String message;
    private final String timestamp;

    private final int notificationId;

    /**
     * Constructor for AppNotification
     * @param message
     * @param timestamp
     * @param notificationId
     */
    public AppNotification(String message, String timestamp, int notificationId) {
        this.message = message;
        this.timestamp = timestamp;
        this.notificationId = notificationId;
    }

    public String getMessage() {
        return message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public int getId() {return notificationId;}
}
