package com.example.lexurefrontend;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.toolbox.JsonObjectRequest;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import okio.ByteString;

public class CourseLiveChatActivity extends AppCompatActivity implements WebSocketListener {
    private TextView backBtn;
    private TextView courseChatLiveHeader;
    private RecyclerView chatRecyclerView;
    private ImageButton addImageButton;
    private EditText messageArea;
    private ConstraintLayout imagePreviewContainer;
    private ImageView imagePreview;
    private Button sendButton;
    private List<Message> messageList;
    private Bitmap[] selectedImageBitmap;
    public static String messageType;
    private MessageAdapter messageAdapter;
    private int recievedImageUserID;
    private String courseName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_live_chat);

        Bundle extras = getIntent().getExtras();
        courseName = extras.getString("courseName");

        backBtn = findViewById(R.id.course_chat_back_button);
        courseChatLiveHeader = findViewById(R.id.course_chat_course_name);
        chatRecyclerView = findViewById(R.id.chat_feed_recyclerview);
        addImageButton = findViewById(R.id.add_message_image);
        messageArea = findViewById(R.id.message_area);
        imagePreviewContainer = findViewById(R.id.image_preview_container);
        imagePreview = findViewById(R.id.image_preview);
        sendButton = findViewById(R.id.send_message_button);
        messageList = new ArrayList<>();
        messageType = "[M]";

        backBtn.setOnClickListener(v -> {
            startActivity(new Intent(CourseLiveChatActivity.this, SingleCourseActivity.class).putExtra("courseName", courseName));
        });
        courseChatLiveHeader.setText(courseName + " Live Chat");

        messageAdapter = new MessageAdapter(messageList, position -> {
            Message message = messageList.get(position); });
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        chatRecyclerView.setAdapter(messageAdapter);

        addImageButton.setOnClickListener(v -> {
            final Bitmap[] selectedImageBitmap = {null};
            messageType = "[I]";

            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 1);

            this.selectedImageBitmap = selectedImageBitmap;
        });

        sendButton.setOnClickListener(v -> {
            try {
                JSONObject messageJSON = new JSONObject();
                String timestamp = "";
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    timestamp = getTimestamp();
                    messageJSON.put("timeLength", timestamp.length());
                    messageJSON.put("time", timestamp);
                }
                if (messageType.equals("[M]")) {
                    messageJSON.put("contents", messageArea.getText().toString());
                    String strongMessage = buildMessage(messageJSON);
                    CLC_WebSocketManager.getInstance().sendMessage("[M]" + strongMessage);
                }
                else if (messageType.equals("[I]")) {
                    Log.i("sending image", "");
                    CLC_WebSocketManager.getInstance().sendImage(
                            ImageHelper.encodeImageToByteArray(selectedImageBitmap[0])
                    );
                }

                messageArea.setVisibility(View.VISIBLE);
                imagePreviewContainer.setVisibility(View.GONE);
                messageType = "[M]";
            } catch (JSONException ignored) {}
        });

        CLC_WebSocketManager.getInstance().setWebSocketListener(CourseLiveChatActivity.this);
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {}

    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> {
            if (message.indexOf(':') > 0) {
                int colonIndex = message.indexOf(':');
                if (message.charAt(colonIndex + 2)=='[' && message.charAt(colonIndex + 3)=='M' && message.charAt(colonIndex + 4)==']') {
                    Log.i("onWebSocketMessage [message]", message);
                    int zero = message.indexOf(':') + 5;
                    int userID = Integer.parseInt(message.substring(0, zero - 5));
                    String contents = message.substring(zero, message.length() - 5);
                    String time = message.substring(message.length() - 5);
                    addMessage(userID, contents, null, time, 0);
                }
            } else if (message.substring(message.length() - 4, message.length()).equals("file")) {
                int firstSpaceIndex = message.indexOf(" ");
                recievedImageUserID = Integer.parseInt(message.substring(0,firstSpaceIndex));
                Log.i("ID", String.valueOf(recievedImageUserID));
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onWebSocketMessage(byte[] byteArray) {
        runOnUiThread(() -> {
            Bitmap bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
            if (recievedImageUserID > 0) {
                addMessage(recievedImageUserID,"", bitmap, getTimestamp(), 1);
            }
        });
    }

    @Override
    public void onWebSocketMessage(ByteString byteString) {
        Log.i("image byte array", String.valueOf(byteString));
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {}

    @Override
    public void onWebSocketError(Exception ex) {}

    private void addMessage(int ID, String contents, Bitmap image, String time, int code) {
        String URL = "http://coms-3090-034.class.las.iastate.edu:8080/users/" + ID;
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                URL,
                response -> {
                    String author = null;
                    try {
                        author = response.getString("username");
                    } catch (JSONException e) {
                        Log.e("AUTHOR ERROR", "NO AUTHOR FOUND!!!");
                    }
                    Message onMsg = null;
                    if (code == 0) {
                        onMsg = new Message(author, time, contents, null);
                    } else {
                        onMsg = new Message(author, time, "", image);
                    }
                    messageList.add(onMsg);
                    messageAdapter.notifyItemInserted(messageList.size());
                    messageArea.setText("");
                },
                error -> { Log.e("ERROR", error.toString()); }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }

    private String buildMessage(JSONObject messageJSON) {
        String strongMessage = "";
        try {
            strongMessage += messageJSON.getString("contents");
            strongMessage += messageJSON.getString("time");
        } catch (JSONException e) {
            Log.e("ERROR BUILDING STRONG MESSAGE", e.toString());
        }
        Log.i("strongMessage", strongMessage);
        return strongMessage;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private String getTimestamp() {
        return LocalTime.now().toString().substring(0,5);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == Activity.RESULT_OK && data != null) {
            try {
                Uri selectedImageUri = data.getData();
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                ImageHelper.resizeBitmapToFitImageView(bitmap, imagePreview);

                selectedImageBitmap[0] = bitmap;
                messageArea.setVisibility(View.GONE);
                imagePreview.setVisibility(View.VISIBLE);
                imagePreviewContainer.setVisibility(View.VISIBLE);
                imagePreview.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

/* Helper classes */
class MessageAdapter extends RecyclerView.Adapter<MessageViewHolder> {
    private List<Message> messageList;
    private OnItemClickListener clickListener;

    public MessageAdapter(List<Message> messageList, OnItemClickListener clickListener) {
        this.messageList = messageList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int ViewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.message_item, parent, false);
        return new MessageViewHolder(view, clickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messageList.get(position);
        holder.messageAuthor.setText(message.getMessageAuthor());
        holder.messageTimestamp.setText(message.getMessageTimeStamp());
        holder.messageContents.setText(message.getMessageContent());

        if (message.getImageBitmap() != null) {
            holder.messageContents.setVisibility(View.GONE);
            holder.messageImage.setVisibility(View.VISIBLE);
            holder.messageImage.setImageBitmap(message.getImageBitmap());
        }
    }

    @Override
    public int getItemCount() { return messageList.size(); }
}

class MessageViewHolder extends RecyclerView.ViewHolder {
    TextView messageAuthor;
    TextView messageTimestamp;
    TextView messageContents;
    ImageView messageImage;

    public MessageViewHolder(@NonNull View itemView, OnItemClickListener clickListener) {
        super(itemView);
        messageAuthor = itemView.findViewById(R.id.message_author);
        messageTimestamp = itemView.findViewById(R.id.message_timestamp);
        messageContents = itemView.findViewById(R.id.message_contents);
        messageImage = itemView.findViewById(R.id.message_image);
    }
}

class Message {
    private String author;
    private String timestamp;
    private String messageContent;
    private Bitmap imageB64String;
    public Message(String author, String timestamp, String messageContent, Bitmap imageB64String) {
        this.author = author;
        this.timestamp = timestamp;
        this.messageContent = messageContent;
        this.imageB64String = imageB64String; }
    public String getMessageAuthor() { return this.author; }
    public String getMessageTimeStamp() { return this.timestamp; }
    public String getMessageContent() { return this.messageContent; }
    public Bitmap getImageBitmap() { return this.imageB64String; }
}

interface OnItemClickListener { void onItemClick(int position); }

class CLC_WebSocketManager {
    private static CLC_WebSocketManager instance;
    private CLC_WebSocketClient webSocketClient;
    private WebSocketListener webSocketListener;

    private CLC_WebSocketManager() {}

    public static synchronized CLC_WebSocketManager getInstance() {
        if (instance == null) { instance = new CLC_WebSocketManager(); }
        return instance;
    }

    public void setWebSocketListener(WebSocketListener listener) {
        this.webSocketListener = listener;
    }

    public void connectWebSocket(String serverUrl) {
        try {
            URI serverUri = URI.create(serverUrl);
            webSocketClient = new CLC_WebSocketClient(serverUri);
            webSocketClient.connect();
            Log.i("connectWebSocket", "connected");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendMessage(String message) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.send(message);
            Log.i("sendMessage: message sent", message);
        }
    }

    public void sendImage(ByteString byteString) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.send(byteString.toByteArray());
            Log.i("sendImage: image byte string sent", String.valueOf(byteString));
        }
    }

    public void sendImage(byte[] byteArray) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.send(byteArray);
            Log.i("sendImage: image byte array sent", String.valueOf(byteArray.length));
        }
    }

    public void disconnectWebSocket() {
        if (webSocketClient != null) {
            webSocketClient.close();
        }
    }

    public void removeWebSocketListener() {
        this.webSocketListener = null;
    }

    private class CLC_WebSocketClient extends WebSocketClient {
        private CLC_WebSocketClient(URI serverUri) { super(serverUri); }

        @Override
        public void onOpen(ServerHandshake handshakedata) {
            if (webSocketClient != null) {
                webSocketListener.onWebSocketOpen(handshakedata);
            }
        }

        @Override
        public void onMessage(String message) {
            if (webSocketListener != null) {
                webSocketListener.onWebSocketMessage(message);
            }
        }

        @Override
        public void onMessage(ByteBuffer imageBytes) {
            if (webSocketListener != null) {
                Log.i("onMessage [ByteBuffer]", String.valueOf(imageBytes));
                webSocketListener.onWebSocketMessage(imageBytes.array());
            }
        }

        @Override
        public void onClose(int code, String reason, boolean remote) {
            if (webSocketClient != null) {
                webSocketListener.onWebSocketClose(code, reason, remote);
            }
        }

        @Override
        public void onError(Exception ex) {
            if (webSocketListener != null) {
                webSocketListener.onWebSocketError(ex);
            }
        }
    }
}
