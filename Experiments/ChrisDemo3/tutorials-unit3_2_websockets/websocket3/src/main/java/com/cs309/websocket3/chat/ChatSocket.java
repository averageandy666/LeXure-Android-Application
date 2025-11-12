package com.cs309.websocket3.chat;

import java.io.IOException;
import java.util.Base64;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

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

	private final Logger logger = LoggerFactory.getLogger(ChatSocket.class);

	private static final String ENCRYPTION_KEY = System.getenv("ENCRYPTION_KEY");

	@OnOpen
	public void onOpen(Session session, @PathParam("username") String username) throws IOException {
		logger.info("Opening WebSocket session for user: {}, session ID: {}", username, session.getId());
		session.setMaxBinaryMessageBufferSize(10 * 1024 * 1024); // 10MB buffer
		sessionUsernameMap.put(session, username);
		usernameSessionMap.put(username, session);
		sendMessageToPArticularUser(username, getChatHistory());
		String message = "User:" + username + " has Joined the Chat";
		broadcast(message);
	}

	@OnMessage
	public void onMessage(Session session, String message) throws IOException {
		logger.info("Received message from user: {} - {}", sessionUsernameMap.get(session), message);
		String username = sessionUsernameMap.get(session);

		if (message.startsWith("@")) {
			String destUsername = message.split(" ")[0].substring(1);
			sendMessageToPArticularUser(destUsername, "[DM] " + username + ": " + message);
			sendMessageToPArticularUser(username, "[DM] " + username + ": " + message);
		} else {
			broadcast(username + ": " + message);
		}

		String encodedMessage = encodeMessage(message);
		msgRepo.save(new Message(username, encodedMessage));
	}

	@OnMessage
	public void onBinaryMessage(Session session, byte[] imageData) throws IOException {
		String username = sessionUsernameMap.get(session);
		logger.info("Received binary message for user: {}, size: {} bytes", username, imageData.length);
		try {
			String base64Image = Base64.getEncoder().encodeToString(imageData);
			String imageMessage = "[Image] " + username + ": " + base64Image;
			broadcast(imageMessage);
		} catch (Exception e) {
			logger.error("Error processing image for user {}: {}", username, e.getMessage(), e);
			sendMessageToPArticularUser(username, "Error: Failed to process image");
		}
	}

	@OnClose
	public void onClose(Session session) throws IOException {
		logger.info("Closing WebSocket session for user: {}", sessionUsernameMap.get(session));
		String username = sessionUsernameMap.get(session);
		sessionUsernameMap.remove(session);
		usernameSessionMap.remove(username);
		String message = username + " disconnected";
		broadcast(message);
	}

	@OnError
	public void onError(Session session, Throwable throwable) {
		String username = sessionUsernameMap.get(session);
		String errorMsg = throwable != null ? throwable.getMessage() : "Unknown error";
		logger.error("WebSocket error for user: {}, session ID: {}, error: {}", username, session.getId(), errorMsg, throwable);
		if (username != null) {
			try {
				if (session.isOpen()) {
					sendMessageToPArticularUser(username, "Error: An error occurred on the server. Please reconnect.");
				} else {
					logger.warn("Session already closed for user: {}", username);
				}
			} catch (Exception e) {
				logger.error("Failed to send error message to user {}: {}", username, e.getMessage());
			}
		}
	}

	private void sendMessageToPArticularUser(String username, String message) {
		try {
			Session session = usernameSessionMap.get(username);
			if (session != null && session.isOpen()) {
				session.getBasicRemote().sendText(message);
			}
		} catch (IOException e) {
			logger.error("Exception sending message to user {}: {}", username, e.getMessage());
		}
	}

	private void broadcast(String message) throws IOException {
		logger.info("Broadcasting message, length: {}", message.length());
		for (Session session : sessionUsernameMap.keySet()) {
			if (session.isOpen()) {
				try {
					session.getBasicRemote().sendText(message);
				} catch (IOException e) {
					logger.error("Failed to broadcast to session: {}, error: {}", session.getId(), e.getMessage());
				}
			} else {
				logger.warn("Skipping closed session: {}", session.getId());
			}
		}
	}

	private String getChatHistory() {
		List<Message> messages = msgRepo.findAll();
		StringBuilder sb = new StringBuilder();
		if (messages != null && !messages.isEmpty()) {
			for (Message message : messages) {
				String decodedContent = decodeMessage(message.getContent());
				sb.append(message.getUserName()).append(": ").append(decodedContent).append("\n");
			}
		}
		return sb.toString();
	}

	private String encodeMessage(String message) {
		return Base64.getEncoder().encodeToString(message.getBytes());
	}

	private String decodeMessage(String encodedMessage) {
		byte[] decodedBytes = Base64.getDecoder().decode(encodedMessage);
		return new String(decodedBytes);
	}

	public static void tunnel(String message) {
		sessionUsernameMap.forEach((session, username) -> {
			try {
				if (session.isOpen()) {
					session.getBasicRemote().sendText(message);
				}
			} catch (IOException e) {
				LoggerFactory.getLogger(ChatSocket.class).info("[tunnel Exception] " + e.getMessage());
			}
		});
	}

}