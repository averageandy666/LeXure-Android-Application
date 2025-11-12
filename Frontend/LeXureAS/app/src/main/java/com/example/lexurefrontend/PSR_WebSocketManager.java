package com.example.lexurefrontend;

import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

public class PSR_WebSocketManager {
    private static PSR_WebSocketManager instance;
    private PSR_WebSocketClient webSocketClient;
    private WebSocketListener webSocketListener;

    private PSR_WebSocketManager() {}

    public static synchronized PSR_WebSocketManager getInstance() {
        if (instance == null) { instance = new PSR_WebSocketManager(); }
        return instance;
    }

    public void setWebSocketListener(WebSocketListener listener) {
        this.webSocketListener = listener;
    }

    public void connectWebSocket(String serverUrl) {
        try {
            URI serverUri = URI.create(serverUrl);
            webSocketClient = new PSR_WebSocketClient(serverUri);
            webSocketClient.connect();
            Log.i("connectWebSocket", "connected");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendMessage(String message) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.send(message);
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

    private class PSR_WebSocketClient extends WebSocketClient {
        private PSR_WebSocketClient(URI serverUri) { super(serverUri); }

        @Override
        public void onOpen(ServerHandshake handshakedata) {
            if (webSocketClient != null) {
                webSocketListener.onWebSocketOpen(handshakedata);
            }
            sendMessage("CONNECTED");
        }

        @Override
        public void onMessage(String message) {
            Log.i("onMessage", message);
            if (webSocketListener != null) {
                webSocketListener.onWebSocketMessage(message);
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
