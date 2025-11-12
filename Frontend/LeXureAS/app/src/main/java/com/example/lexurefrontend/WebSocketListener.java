package com.example.lexurefrontend;

import org.java_websocket.handshake.ServerHandshake;

import okio.ByteString;

public interface WebSocketListener {

    void onWebSocketOpen(ServerHandshake handshakedata);

    void onWebSocketMessage(String message);

    void onWebSocketMessage(byte[] byteArray);

    void onWebSocketMessage(ByteString byteString);

    void onWebSocketClose(int code, String reason, boolean remote);

    void onWebSocketError(Exception ex);
}
