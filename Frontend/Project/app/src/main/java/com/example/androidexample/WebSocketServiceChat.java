package com.example.androidexample;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.util.Log;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;


/**
 * This Service is for the websocket chat
 * @author Grayson
 */
public class WebSocketServiceChat extends Service {

    /**
     * Mapping of WebSocketClient objects to their corresponding keys
     */
    private final Map<String, WebSocketClient> webSockets = new HashMap<>();

    /**
     * This method is called when the service is started.
     * @param intent The Intent supplied to this service to start it.
     * @param flags Additional data about this start request.
     * @param startId A unique integer representing this specific request to start.
     *
     * @return The return value of the service.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if ("CONNECT".equals(action)) {
                String url = intent.getStringExtra("url");      // eg, "ws://localhost:8080/chat/1/uname"
                String key = intent.getStringExtra("key");      // eg, "chat1" - refer to MainActivity where this Intent was called
                connectWebSocket(key, url);                           // Initialize WebSocket connection
            } else if ("DISCONNECT".equals(action)) {
                String key = intent.getStringExtra("key");
                disconnectWebSocket(key);
            }
        }
        return START_STICKY;
    }

    /**
     * Register BroadcastReceiver to listen for messages from Activities
     */
    @Override
    public void onCreate() {    // Register BroadcastReceiver to listen for messages from Activities
        super.onCreate();
        LocalBroadcastManager
                .getInstance(this)
                .registerReceiver(messageReceiver, new IntentFilter("SendWebSocketMessage"));
    }

    /**
     * Close WebSocket connection to prevent memory leaks
     */
    @Override
    public void onDestroy() {   // Close WebSocket connection to prevent memory leaks
        super.onDestroy();
        for (WebSocketClient client : webSockets.values()) {
            client.close();
        }
        LocalBroadcastManager.getInstance(this).unregisterReceiver(messageReceiver);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /**
     * Initialize WebSocket client and define callback for message reception
     * @param key the key for the websocket
     * @param url the url for the websocket
     */
    private void connectWebSocket(String key, String url) {
        try {
            Log.d("WebSocketService", "Attempting to connect to: " + url);

            URI serverUri = URI.create(url);
            WebSocketClient webSocketClient = new WebSocketClient(serverUri) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    Log.d("WebSocketService", "Connected to " + url);
                }

                @Override
                public void onMessage(String message) {
                    Log.d("WebSocketService", "Received message: " + message);

                    //Send message to LobbyActivity via LocalBroadcastManager
                    if (message.contains("[SYSTEM]")) {
                        // System updates (join/leave messages)
                        Intent lobbyIntent = new Intent("LOBBY_EVENT");
                        lobbyIntent.putExtra("key", key);
                        lobbyIntent.putExtra("update_message", message);
                        LocalBroadcastManager
                                .getInstance(getApplicationContext())
                                .sendBroadcast(lobbyIntent);
                    } else {
                        // Normal chat messages
                        Intent chatIntent = new Intent("CHAT_EVENT");
                        chatIntent.putExtra("key", key);
                        chatIntent.putExtra("message", message);
                        LocalBroadcastManager
                                .getInstance(getApplicationContext())
                                .sendBroadcast(chatIntent);
                    }
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    Log.d("WebSocketService", "Closed: " + reason + " (code " + code + ")");
                }

                @Override
                public void onError(Exception ex) {
                    Log.e("WebSocketService", "WebSocket Error: " + ex.getMessage(), ex);
                }
            };

            webSocketClient.connect();
            webSockets.put(key, webSocketClient);

        } catch (Exception e) {
            Log.e("WebSocketService", "Failed to connect: " + e.getMessage(), e);
        }
    }


    /**
     * Listen to the messages from Activities
     * Send the message to its designated Websocket connection
     */
    private BroadcastReceiver messageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String key = intent.getStringExtra("key");
            String message = intent.getStringExtra("message");

            WebSocketClient webSocket = webSockets.get(key);
            if (webSocket != null) {
                webSocket.send(message);
            }
        }
    };

    private void disconnectWebSocket(String key) {
        if (webSockets.containsKey(key))
            webSockets.get(key).close();
    }
}