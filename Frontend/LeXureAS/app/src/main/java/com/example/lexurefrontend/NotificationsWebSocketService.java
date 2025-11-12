package com.example.lexurefrontend;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * File: NotificationsWebSocketService.java
 *
 * Websocket service which runs in the background on HomeActivity start, monitors for incoming notifcations
 * @author John Brittain
 * @date March 24, 2025
 */
public class NotificationsWebSocketService extends Service {

    private WebSocketClient webSocketClient;
    private static final String CHANNEL_ID = "WebSocketChannel";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d("WebSocketService", "onCreate called");

        createNotificationChannel();
        startForeground(1, getNotification());
        Log.d("WebSocketService", "Foreground service started");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.hasExtra("Firstname") && intent.hasExtra("Lastname")) {
            String Firstname = intent.getStringExtra("Firstname");
            String Lastname = intent.getStringExtra("Lastname");
            if (Firstname != null && Lastname != null) {
                startWebSocket(Firstname, Lastname);
                Log.d("WebSocketService", "WebSocket started with: " + Firstname + Lastname);
            } else {
                Log.e("WebSocketService", "userID is missing or invalid");
            }

        } else {
            Log.e("WebSocketService", "Intent missing name extras");
        }
        return START_STICKY;
    }


    private void startWebSocket(String Firstname, String Lastname) {
        // Construct the WebSocket URL with encoded first and last names
        String socketUrl = "ws://coms-3090-034.class.las.iastate.edu:8080/notifications/" + Firstname + "%20" + Lastname;
        Log.d("WebSocketService", "Connecting to WebSocket at: " + socketUrl);


        Log.d("WebSocketService", "Connecting to WebSocket at: " + socketUrl);

        try {
            URI uri = new URI(socketUrl);
            webSocketClient = new WebSocketClient(uri) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    Log.d("WebSocketService", "Connected to WebSocket");

                    /*JSONObject connectMessage = new JSONObject();
                    try {
                        connectMessage.put("type", "connect");
                        connectMessage.put("message", "Client connected successfully");
                        webSocketClient.send(connectMessage.toString());
                        Log.d("WebSocketService", "Sent connection confirmation message to server");
                    } catch (JSONException e) {
                        Log.e("WebSocketService", "Failed to build connection message JSON", e);
                    }

                     */

                }

                @Override
                public void onMessage(String message) {
                    Log.d("WebSocketService", "Message received: " + message);

                    new Handler(getApplicationContext().getMainLooper()).post(() -> {
                        try {
                            JSONObject jsonObject = new JSONObject(message);
                            String notificationMessage = jsonObject.getString("message");

                            LayoutInflater inflater = LayoutInflater.from(getApplicationContext());
                            View layout = inflater.inflate(R.layout.notification_toast, null);
                            TextView text = layout.findViewById(R.id.custom_toast_text);
                            text.setText("📬 " + notificationMessage);

                            Toast toast = new Toast(getApplicationContext());
                            toast.setDuration(Toast.LENGTH_SHORT);
                            toast.setView(layout);
                            toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 100);
                            toast.show();

                        } catch (JSONException e) {
                            Log.e("WebSocketService", "Error parsing notification JSON", e);
                        }
                    });

                }





                @Override
                public void onClose(int code, String reason, boolean remote) {
                    Log.d("WebSocketService", "WebSocket closed: " + reason);
                }

                @Override
                public void onError(Exception ex) {
                    Log.e("WebSocketService", "WebSocket error", ex);
                }
            };
            webSocketClient.connect();
        } catch (URISyntaxException e) {
            Log.e("WebSocketService", "Invalid WebSocket URI", e);
        }
    }

    private Notification getNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Lexure WebSocket")
                .setContentText("Listening for notifications...")
                .setSmallIcon(R.drawable.is_live_light)
                .build();
    }

    private void createNotificationChannel() {
        Log.d("WebSocketService", "Creating notification channel");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "WebSocket Background Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null)
                manager.createNotificationChannel(serviceChannel);
        }
        Log.d("WebSocketService", "Notification channel created");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (webSocketClient != null) {
            webSocketClient.close();
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
