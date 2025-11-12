package com.cs309.websocket3.chat;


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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
@ServerEndpoint(value = "/chat/{username}")
public class ChatSocket {

	private static MessageRepository msgRepo;

	@Autowired
	public void setMessageRepository(MessageRepository repo) {
		msgRepo = repo;
	}

	private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
	private static Map<String, Session> usernameSessionMap = new Hashtable<>();
	private static Map<String, Set<String>> groups = new Hashtable<>();

	private static ArrayList<String> VIPList = new ArrayList<>();
	private static ArrayList<String> mutedUserList = new ArrayList<>();


	private final Logger logger = LoggerFactory.getLogger(ChatSocket.class);

	@OnOpen
	public void onOpen(Session session, @PathParam("username") String username)
			throws IOException {

		logger.info("Entered into Open");

		sessionUsernameMap.put(session, username);
		usernameSessionMap.put(username, session);

		sendMessageToPArticularUser(username, getChatHistory());

		String message = "User:" + username + " has Joined the Chat";
		broadcast(message);
		broadcastUserCount();
	}

	@OnMessage
	public void onMessage(Session session, String message) throws IOException {

		logger.info("Entered into Message: Got Message:" + message);
		String username = sessionUsernameMap.get(session);

		if (message.startsWith("/createGroup")) {

			String groupName = message.split(" ", 2)[1];

			groups.putIfAbsent(groupName, new HashSet<>());
			groups.get(groupName).add(username);

			sendMessageToUser(username, "Server 1, Group: " + groupName + " created and joined!");

		} else if (message.startsWith("/joinGroup")) {

			String groupName = message.split(" ", 2)[1];

			if (groups.containsKey(groupName)) {

				groups.get(groupName).add(username);
				sendMessageToUser(username, "Server 1, Joined group: " + groupName + "!");

			} else {
				sendMessageToUser(username, "Cannot join. Group does not exist.");
			}
		} else if (message.startsWith("/leaveGroup")) {

			String groupName = message.split(" ", 2)[1];

			if (groups.containsKey(groupName) && groups.get(groupName).remove(username)) {

				sendMessageToUser(username, "Server 1, Left group: " + groupName + ".");

			} else {
				sendMessageToUser(username, "Cannot leave. You are not part of that group.");
			}
		}
		else if (message.startsWith("@")) {
			String destUsername = message.split(" ")[0].substring(1);

			sendMessageToPArticularUser(destUsername, "[DM] " + username + ": " + message);
			sendMessageToPArticularUser(username, "[DM] " + username + ": " + message);

		}
		else if (message.equals("VIPJoin")) {
			VIPList.add(username);
			SendMessageForVIPGroup("VIP Notice: " + username + " has joined the VIP chat!");
		}
		else if (message.startsWith("#") && VIPList.contains(username)) {
			SendMessageForVIPGroup("VIP Message: " + username + ": " + message.substring(1));
		}
		else if (message.startsWith("Mute:")) {
			String muteUser = message.substring(5).trim();
			if (!mutedUserList.contains(muteUser)) {
				mutedUserList.add(muteUser);
			}
			sendMessageToUser(username, "You have muted " + muteUser + ".");
		}
		else if(message.startsWith("/mutedUsers")){
			broadcast("Muted Users: " + mutedUserList);
		}
		else if (!mutedUserList.contains(username)) {
			broadcast(username + ": " + message);
			broadcastUserCount();
		}

		/*else {
			broadcast(username + ": " + message);
		}*/

		msgRepo.save(new Message(username, message));
	}


	@OnClose
	public void onClose(Session session) throws IOException {
		logger.info("Entered into Close");

		String username = sessionUsernameMap.get(session);
		sessionUsernameMap.remove(session);
		usernameSessionMap.remove(username);

		String message = username + " disconnected";
		broadcast(message);
		broadcastUserCount();
	}


	@OnError
	public void onError(Session session, Throwable throwable) {
		logger.info("Entered into Error");
		throwable.printStackTrace();
	}


	private void sendMessageToPArticularUser(String username, String message) {
		try {
			usernameSessionMap.get(username).getBasicRemote().sendText(message);
		}
		catch (IOException e) {
			logger.info("Exception: " + e.getMessage().toString());
			e.printStackTrace();
		}
	}


	private void broadcast(String message) {
		sessionUsernameMap.forEach((session, username) -> {
			try {
				session.getBasicRemote().sendText(message);
			}
			catch (IOException e) {
				logger.info("Exception: " + e.getMessage().toString());
				e.printStackTrace();
			}

		});

	}

	private void broadcastUserCount() {
		int userCount = sessionUsernameMap.size();
		String message = "Current number of users online: " + userCount;
		broadcast(message);
	}

	private String getChatHistory() {
		List<Message> messages = msgRepo.findAll();

		StringBuilder sb = new StringBuilder();
		if(messages != null && messages.size() != 0) {
			for (Message message : messages) {
				sb.append(message.getUserName() + ": " + message.getContent() + "\n");
			}
		}
		return sb.toString();
	}

	private void sendMessageToUser (String username, String message) {
		try {
			usernameSessionMap.get(username).getBasicRemote().sendText(message);
		} catch (IOException e) {
			logger.info("[DM Exception] " + e.getMessage());
		}
	}
	private void SendMessageForVIPGroup(String message) {
		VIPList.forEach(user -> sendMessageToUser(user, message));
	}
}
