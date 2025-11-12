package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import org.java_websocket.handshake.ServerHandshake;

import java.util.ArrayList;
import java.util.List;

public class ColorActivity extends AppCompatActivity implements WebSocketListener{

    private View redButton;
    private View blueButton;
    private View greenButton;
    private View yellowButton;
    private ArrayList<View> buttonsList;
    private RecyclerView colorRecyclerView;
    private ArrayList<String> colorsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        buttonsList = new ArrayList<>();
        buttonsList.add(redButton = findViewById(R.id.redBtn));
        buttonsList.add(redButton = findViewById(R.id.blueBtn));
        buttonsList.add(redButton = findViewById(R.id.greenBtn));
        buttonsList.add(redButton = findViewById(R.id.yellowBtn));
        colorRecyclerView = findViewById(R.id.colors_rec_view);
        colorsList = new ArrayList<String>();

        /* connect this activity to the websocket instance */
        WebSocketManager.getInstance().setWebSocketListener(ColorActivity.this);

        refresh();

        buttonsList.forEach(btn -> {
            btn.setOnClickListener(v -> {
                try {
                    // send color
                    String colorStr = btn.getTag().toString();
                    WebSocketManager.getInstance().sendMessage(colorStr);
                    MainActivity.colorCache.add(colorStr);
                    Log.i("color click", colorStr);
                    refresh();
                } catch (Exception e) {
                    Log.d("ExceptionSendMessage:", e.getMessage().toString());
                }
            });
        });
    }

    @Override
    public void onWebSocketMessage(String message) {
        /**
         * In Android, all UI-related operations must be performed on the main UI thread
         * to ensure smooth and responsive user interfaces. The 'runOnUiThread' method
         * is used to post a runnable to the UI thread's message queue, allowing UI updates
         * to occur safely from a background or non-UI thread.
         */
        runOnUiThread(() -> {
            ColorAdapter coloradapter = (ColorAdapter) colorRecyclerView.getAdapter();
            List<String> colorList = coloradapter.getColorList();
        });
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        String closedBy = remote ? "server" : "local";
        runOnUiThread(() -> {
            Log.i("CLOSED", "yeah it just closes");
        });
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {}

    @Override
    public void onWebSocketError(Exception ex) {}

    private void refresh() {
        ColorAdapter colorAdapter = new ColorAdapter(colorsList, position -> {
            String color = colorsList.get(position);
        });

        colorRecyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        colorRecyclerView.setAdapter(colorAdapter);

        MainActivity.colorCache.forEach(color -> {
            colorsList.add(color);
        });
        Log.i(" [ COLORS ]: ", MainActivity.colorCache.toString());

        colorAdapter.notifyDataSetChanged();
    }
}