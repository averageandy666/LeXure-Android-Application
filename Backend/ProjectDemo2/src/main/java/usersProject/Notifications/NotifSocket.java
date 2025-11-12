package usersProject.Notifications;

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
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;
import java.util.Hashtable;

@Component
@ServerEndpoint(value = "/notifications/{username}")
public class NotifSocket {

  /*  private static final String DB_URL = "jdbc:mysql://localhost:3306/your_database";
    private static final String DB_USERNAME = "your_username";
    private static final String DB_PASSWORD = "your_password"; */

    private static NotificationRepository notifRepo;

    @Autowired
    public void setMessageRepository(NotificationRepository repo) {
        notifRepo = repo;
    }

    private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
    private static Map<String, Session> usernameSessionMap = new Hashtable<>();

    private static final Logger logger = LoggerFactory.getLogger(NotifSocket.class);

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        logger.info("Notification WebSocket opened for user: {}", username);

        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);
    }

     @OnMessage
    public void onMessage(Session session, String message) {
        logger.info("Recieved from {}: {}", sessionUsernameMap.get(session), message);

        try{
            session.getBasicRemote().sendText("Message recieved: " + message);
        } catch (IOException e) {
            logger.error("Error sending resposne to client: ", e);
        }
     }

    @OnClose
    public void onClose(Session session) {
        logger.info("Entered into Close");
        String username = sessionUsernameMap.get(session);

        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);

        logger.info("Notification WebSocket closed for user: {}", username);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        logger.info("Entered into Error");

        String username = sessionUsernameMap.get(session);

        logger.error("Error in notification WebSocket for user: {}", username, throwable);
    }

    public static void sendNotification(String username, String notifMessage) throws IOException {
        Session session = usernameSessionMap.get(username);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(notifMessage);
            } catch (IOException e) {
                logger.info("[Notification Exception] " + e.getMessage());
            }
        } else {
            saveNotificationToDatabase(username, notifMessage);
        }
    }

    private static void saveNotificationToDatabase(String username, String notifMessage) {
      Notification notification = new Notification(username, notifMessage);
      notifRepo.save(notification);
      logger.info("Notification saved to database for user: {}", username);
    }

    public static void broadcastNotification(String notifMessage) throws IOException {

        sessionUsernameMap.forEach((session, username) -> {
            try {
                session.getBasicRemote().sendText(notifMessage);
            } catch (IOException e) {
                logger.info("[Broadcast Exception] " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}


