package com.example.demo.websocket;

import java.io.IOException;
import java.util.*;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Represents a WebSocket chat server for handling real-time communication
 * between users. Each user connects to the server using their unique
 * username.
 *
 * This class is annotated with Spring's `@ServerEndpoint` and `@Component`
 * annotations, making it a WebSocket endpoint that can handle WebSocket
 * connections at the "/chat/{username}" endpoint.
 *
 * Example URL: ws://localhost:8080/chat/username
 *
 * The server provides functionality for broadcasting messages to all connected
 * users and sending messages to specific users.
 */
@ServerEndpoint("/chat/1/{username}")
@Component
public class ChatServer1 {

    // Store all socket session and their corresponding username
    // Two maps for the ease of retrieval by key
    private static Map < Session, String > sessionUsernameMap = new Hashtable < > ();
    private static Map < String, Session > usernameSessionMap = new Hashtable < > ();
    private static Map<String, Set<String>> groups1 = new Hashtable<>();

    private static ArrayList<String> VIPList = new ArrayList<>();
    private static ArrayList<String> mutedUserList = new ArrayList<>();

    private static ArrayList<String> usersOnline1 = new ArrayList<>();
    private static ArrayList<String> totalUsersOnline = new ArrayList<>();


    // server side logger
    private final Logger logger = LoggerFactory.getLogger(ChatServer1.class);

    /**
     * This method is called when a new WebSocket connection is established.
     *
     * @param session represents the WebSocket session for the connected user.
     * @param username username specified in path parameter.
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {

        // server side log
        logger.info("[onOpen] " + username);

        // Handle the case of a duplicate username
        if (usernameSessionMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists");
            session.close();
        }
        else {
            // map current session with username
            sessionUsernameMap.put(session, username);

            // map current username with session
            usernameSessionMap.put(username, session);

            // send to the user joining in
            sendMessageToUser(username, "Welcome to the chat server, "+username);

            // send to everyone in the chat
            broadcast("User: " + username + " has Joined the Chat");
        }
    }

    /**
     * Handles incoming WebSocket messages from a client.
     *
     * @param session The WebSocket session representing the client's connection.
     * @param message The message received from the client.
     */
    @OnMessage
    public void onMessage(Session session, String message) throws IOException {

        // get the username by session
        String username = sessionUsernameMap.get(session);

        // server side log
        logger.info("[onMessage] " + username + ": " + message);

        if (message.startsWith("/createGroup")) {

            String groupName = message.split(" ", 2)[1];

            groups1.putIfAbsent(groupName, new HashSet<>());
            groups1.get(groupName).add(username);

            sendMessageToUser(username, "Server 1, Group: " + groupName + " created and joined!");

        } else if (message.startsWith("/joinGroup")) {

            String groupName = message.split(" ", 2)[1];

            if (groups1.containsKey(groupName)) {

                groups1.get(groupName).add(username);
                sendMessageToUser(username, "Server 1, Joined group: " + groupName + "!");

            } else {
                sendMessageToUser(username, "Cannot join. Group does not exist.");
            }
        } else if (message.startsWith("/leaveGroup")) {

            String groupName = message.split(" ", 2)[1];

            if (groups1.containsKey(groupName) && groups1.get(groupName).remove(username)) {

                sendMessageToUser(username, "Server 1, Left group: " + groupName + ".");

            } else {
                sendMessageToUser(username, "Cannot leave. You are not part of that group.");
            }
        }

        // Direct message to a user using the format "@username <message>"
        else if (message.startsWith("@")) {

            // split by space
            String[] split_msg =  message.split("\\s+");

            // Combine the rest of message
            StringBuilder actualMessageBuilder = new StringBuilder();
            for (int i = 1; i < split_msg.length; i++) {
                actualMessageBuilder.append(split_msg[i]).append(" ");
            }
            String destUserName = split_msg[0].substring(1);    //@username and get rid of @
            String actualMessage = actualMessageBuilder.toString();
            sendMessageToUser(destUserName, "[DM from " + username + "]: " + actualMessage);
            sendMessageToUser(username, "[DM from " + username + "]: " + actualMessage);
        }

        else if (message.equals("VIPJoin")) {
            VIPList.add(username);
            SendMessageForVIPGroup("VIP Notice: " + username + " has joined the VIP chat!");
        }
        else if (message.startsWith("#") && VIPList.contains(username)) {
            SendMessageForVIPGroup("VIP Message: " + username + ": " + message.substring(1));
        }
        else if(message.startsWith("/totalUsersOnline")){
            String msg = "Total Users Online: " + getTotalOnlineUsers();
            sendMessageToUser(username, msg);
        }
        else if(message.startsWith("/getUsersChat1")){
            String msg = "Users Online in Chat 1: " + getUsersOnline1();
            sendMessageToUser(username, msg);
        }

        else if (message.startsWith("Mute:")) {
            String muteUser = message.substring(5).trim();
            if (!mutedUserList.contains(muteUser)) {
                mutedUserList.add(muteUser);
            }
            sendMessageToUser(username, "You have muted " + muteUser + ".");
        }
        else if (!mutedUserList.contains(username)) {
            broadcast(username + ": " + message + " -> "  + mutedUserList.toString());
        }

       /* else { // Message to whole chat
            broadcast(username + ": " + message);
        }*/
    }

    /**
     * Handles the closure of a WebSocket connection.
     *
     * @param session The WebSocket session that is being closed.
     */
    @OnClose
    public void onClose(Session session) throws IOException {

        // get the username from session-username mapping
        String username = sessionUsernameMap.get(session);

        // server side log
        logger.info("[onClose] " + username);

        // remove user from memory mappings
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);

        // send the message to chat
        broadcast(username + " disconnected");
    }

    /**
     * Handles WebSocket errors that occur during the connection.
     *
     * @param session   The WebSocket session where the error occurred.
     * @param throwable The Throwable representing the error condition.
     */
    @OnError
    public void onError(Session session, Throwable throwable) {

        // get the username from session-username mapping
        String username = sessionUsernameMap.get(session);

        // do error handling here
        logger.info("[onError]" + username + ": " + throwable.getMessage());
    }

    /**
     * Sends a message to a specific user in the chat (DM).
     *
     * @param username The username of the recipient.
     * @param message  The message to be sent.
     */
    private void sendMessageToUser (String username, String message) {
        try {
            usernameSessionMap.get(username).getBasicRemote().sendText(message);
        } catch (IOException e) {
            logger.info("[DM Exception] " + e.getMessage());
        }
    }

    /**
     * Broadcasts a message to all users in the chat.
     *
     * @param message The message to be broadcasted to all users.
     */
    private void broadcast(String message) {
        sessionUsernameMap.forEach((session, username) -> {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                logger.info("[Broadcast Exception] " + e.getMessage());
            }
        });
    }

    private void SendMessageForVIPGroup(String message) {
        VIPList.forEach(user -> sendMessageToUser(user, message));
    }

    private static ArrayList<String> getUsersOnline1(){
        ArrayList<String> usersOnline1 = new ArrayList<>();
        sessionUsernameMap.forEach((session, username) -> {
            usersOnline1.add(username);
        });
        return usersOnline1;
    }

    public static List<String> getTotalOnlineUsers() {
        ArrayList<String> totalUsersOnline = new ArrayList<>();

        totalUsersOnline.addAll(getUsersOnline1());
        totalUsersOnline.addAll(ChatServer2.getUsersOnline2());

        return totalUsersOnline;
    }
}