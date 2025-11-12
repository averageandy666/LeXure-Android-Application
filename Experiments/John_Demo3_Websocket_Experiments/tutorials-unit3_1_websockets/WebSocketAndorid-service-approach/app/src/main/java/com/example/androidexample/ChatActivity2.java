package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ChatActivity2 extends AppCompatActivity {

    private Button sendBtn, backMainBtn;
    private EditText msgEtx;
    private LinearLayout msgContainer;  // Container for individual messages
    private ScrollView scrollView;      // To enable scrolling

    private static final String TAG = "ChatActivity2";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat2);
        Log.d(TAG, "onCreate: ChatActivity2 initialized.");


        /* initialize UI elements */
        sendBtn = (Button) findViewById(R.id.sendBtn2);
        backMainBtn = (Button) findViewById(R.id.backMainBtn);
        msgEtx = (EditText) findViewById(R.id.msgEdt2);
        scrollView = findViewById(R.id.scrollView2);              // Scrollable area
        msgContainer = findViewById(R.id.msgContainer2);          // Container for messages

        /* send button listener */
        sendBtn.setOnClickListener(v -> {
            String message = msgEtx.getText().toString().trim();
            // broadcast this message to the WebSocketService
            // tag it with the key - to specify which WebSocketClient (connection) to send
            // in this case: "chat2"
            if (message.isEmpty()) {
                Log.w(TAG, "sendBtn clicked but message was empty.");
                return;
            }
            Intent intent = new Intent("SendWebSocketMessage");
            intent.putExtra("key", "chat2");

            // Add timestamp to message
            String timestamp = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
            message = "[" + timestamp + "] You: " + message;

            intent.putExtra("message", message);

            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
            Log.d(TAG, "Broadcast sent for message: " + message);

            displayMessage(message, true);

            msgEtx.setText("");
            Log.d(TAG, "Message input cleared.");
        });

        /* back button listener */
        backMainBtn.setOnClickListener(view -> {
            // navigate back to the main activity
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private BroadcastReceiver messageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String key = intent.getStringExtra("key");
            if ("chat2".equals(key)){
                String message = intent.getStringExtra("message");
                runOnUiThread(() -> {
                    displayMessage(message, false);
                });
            }
        }
    };

    // For receiving messages with tag "chat2"
    private void displayMessage(String message, boolean isUserMessage) {
        TextView messageView = new TextView(this);
        messageView.setText(message);
        messageView.setTextSize(16);
        messageView.setPadding(10, 10, 10, 10);

        // Set the message color based on whether it is the user's message or server's message
        if (isUserMessage) {
            messageView.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));  // Blue for user
        } else {
            messageView.setTextColor(getResources().getColor(android.R.color.holo_red_dark));   // Red for server
        }

        // Add the message to the container
        msgContainer.addView(messageView);

        // Auto-scroll to the bottom
        scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocalBroadcastManager.getInstance(this).registerReceiver(messageReceiver,
                new IntentFilter("WebSocketMessageReceived"));
    }

    @Override
    protected void onStop() {
        super.onStop();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(messageReceiver);
    }
}
