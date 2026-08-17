package com.example.androidexample;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

public class WebSocketService extends Service {

    /**
     * Mapping of WebSocketClient objects to their corresponding keys
     */
    private final Map<String, WebSocketClient> webSockets = new HashMap<>();

    /**
     * Mapping of keys to queues of messages to be processed
     */
    private final Map<Integer , Queue<JSONObject>> messageQueues = new HashMap<>();

    /**
     * Mapping of keys to flags indicating whether a queue is being processed
     */
    private final Map<Integer, Boolean> processingFlags = new HashMap<>();
    public WebSocketService() {}

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d("WebSocketService", "onStartCommand");
        if (intent != null) {
            String action = intent.getAction();
            if ("CONNECT".equals(action)) {
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    String url = intent.getStringExtra("url");      // eg, "ws://localhost:8080/chat/1/uname"
                    String key = intent.getStringExtra("key");
                    connectWebSocket(key, url);
                }, 500);
                                                // Initialize WebSocket connection
            } else if ("DISCONNECT".equals(action)) {
                String key = intent.getStringExtra("key");
                disconnectWebSocket(key);
            }
        }
        return START_STICKY;
    }

    @Override
    public void onCreate() {    // Register BroadcastReceiver to listen for messages from Activities
        Log.d("WebSocketService", "onCreate");
        super.onCreate();
        LocalBroadcastManager
                .getInstance(this)
                .registerReceiver(ForfeitMessageReceiver, new IntentFilter("SendForfeitMessage"));
        LocalBroadcastManager
                .getInstance(this)
                .registerReceiver(PlacementMessageReceiver, new IntentFilter("SendPlacementMessage"));
        LocalBroadcastManager
                .getInstance(this)
                .registerReceiver(ReadyMessageReceiver, new IntentFilter("SendReadyMessage"));
        LocalBroadcastManager
                .getInstance(this)
                .registerReceiver(ProcessNextMessageReceiver, new IntentFilter("ProcessNextMessage"));
    }

    @Override
    public void onDestroy() {   // Close WebSocket connection to prevent memory leaks
        super.onDestroy();
        for (WebSocketClient client : webSockets.values()) {
            client.close();
        }
        LocalBroadcastManager.getInstance(this).unregisterReceiver(ForfeitMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(PlacementMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(ReadyMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(ProcessNextMessageReceiver);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // Initialize WebSocket client and define callback for message reception
    private void connectWebSocket(String key, String url) {

        try {
            URI serverUri = URI.create(url);
            WebSocketClient webSocketClient = new WebSocketClient(serverUri) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    Log.d(key, "Connected");
                }
                @Override
                public void onMessage(String message) {
                    // whenever a message is received for this WebSocketClient obj
                    // broadcast the message internally (within the app) with its corresponding key
                    // only the Activities who care about this message will act accordingly
                    Log.d(key, "Received: " + message);

                    try {
                        JSONObject jsonMessage = new JSONObject(message);
                        if(jsonMessage.has("characterId")) {
                            int charId = jsonMessage.getInt("characterId");
                            enqueueMessage(charId, jsonMessage);
                            return;
                        }
                        String type = jsonMessage.getString("type");
                        Intent intent;
                        switch(type) {
                            case "forfeitLoss":
                                intent = new Intent("ReceiveForfeitLossMessage");
                                break;
                            case "forfeitWin":
                                intent = new Intent("ReceiveForfeitWinMessage");
                                break;
                            case "nextCard":
                                intent = new Intent("ReceiveNextCardMessage");
                                intent.putExtra("cardId", jsonMessage.getInt("id"));
                                intent.putExtra("placingSpot", jsonMessage.getInt("placingSpot"));
                                break;
                            case "playerNumber":
                                intent = new Intent("ReceivePlayerNumberMessage");
                                intent.putExtra("playerNumber", jsonMessage.getInt("playerNumber") - 1);
                                break;
//                            case "gameWin":
//                                intent = new Intent("ReceiveGameWonMessage");
//                                Log.d("ProcessNextMessage", "ProcessNextMessage: gameWon");
//                                break;
//                            case "gameLoss":
//                                intent = new Intent("ReceiveGameLostMessage");
//                                Log.d("ProcessNextMessage", "ProcessNextMessage: gameLost");
//                                break;
                            default:
                                throw new JSONException("Invalid message type");
                        }
                        intent.putExtra("key", key);
                        LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(intent);
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }



                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    Log.d(key, "Closed with code " + code + " reason: " + reason + " remote: " + remote);
                    Log.d(key, "Closed");
                }

                @Override
                public void onError(Exception ex) {
                    Log.d(key, "Error: " + ex.getMessage());
                }
            };

            webSocketClient.connect();              // connect to the websocket
            webSockets.put(key, webSocketClient);   // add this instance to the mapping

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Listen to the messages from Activities
    // Send the message to its designated Websocket connection
    private BroadcastReceiver ForfeitMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String type = intent.getStringExtra("type");
            String key = intent.getStringExtra("key");
            JSONObject jsonMessage = new JSONObject();
            try {
                jsonMessage.put("type", type);
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
            String message = jsonMessage.toString();

            WebSocketClient webSocket = webSockets.get(key);
            if (webSocket != null) {
                webSocket.send(message);
                Log.d("Broadcast", "Sent message: " + message);
            }
        }
    };

    private BroadcastReceiver ReadyMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Log.d("Broadcast", "Received message: ReadyMessageReceiver");
            String type = intent.getStringExtra("type");
            String key = intent.getStringExtra("key");
            JSONObject jsonMessage = new JSONObject();
            try {
                jsonMessage.put("type", type);
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
            String message = jsonMessage.toString();

            WebSocketClient webSocket = webSockets.get(key);
            if (webSocket != null) {
                webSocket.send(message);
                Log.d("Broadcast", "Sent message: " + message);
            }
        }
    };

    private BroadcastReceiver PlacementMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Log.d("Broadcast", "Received message: PlacementMessageReceiver");
            Log.d("coords", "x: " + intent.getIntExtra("xcoord", 0) + " y: " + intent.getIntExtra("ycoord", 0));
            double xcoord = intent.getDoubleExtra("xcoord", 0);
            double ycoord = intent.getDoubleExtra("ycoord", 0);
            int cardId = intent.getIntExtra("cardId", 0);
            int characterId = intent.getIntExtra("characterId", 0);
            JSONObject jsonMessage = new JSONObject();
            try {
                jsonMessage.put("type", "placement");
                jsonMessage.put("xcoord", xcoord);
                jsonMessage.put("ycoord", ycoord);
                jsonMessage.put("cardId", cardId);
                jsonMessage.put("characterId", characterId);
                jsonMessage.put("placingSpot", intent.getIntExtra("placingSpot", 0));
                jsonMessage.put("fieldSpot", intent.getIntExtra("fieldSpot", 0));
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
            String message = jsonMessage.toString();
            String key = intent.getStringExtra("key");
            WebSocketClient webSocket = webSockets.get(key);
            if (webSocket != null) {
                webSocket.send(message);
                Log.d("Broadcast", "Sent message: " + message);
            }
        }
    };

    private BroadcastReceiver ProcessNextMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Log.d("Broadcast", "Received message: ProcessNextMessageReceiver");
            int characterId = intent.getIntExtra("characterId", 0);
            Log.d("ProcessNextMessage", "characterId: " + characterId);
            processNextMessage(characterId);
        }
    };
    private void disconnectWebSocket(String key) {
        if (webSockets.containsKey(key))
            webSockets.get(key).close();
    }

    /**
     * Enqueues a message for processing and starts processing if the queue
     * is not already active
     * @param key the key to enqueue the message for
     * @param message the message to enqueue
     */
    private void enqueueMessage(int key, JSONObject message) {
        Log.d("WebSocketService", "Enqueuing message for key: " + key);
        Queue<JSONObject> queue = messageQueues.get(key);
        if (queue == null) {
            queue = new LinkedList<>();
            messageQueues.put(key, queue);
        }
        queue.offer(message);

        // Start processing if not already active
        if (!Boolean.TRUE.equals(processingFlags.get(key))) {
            Log.d("Starting Queue", "Starting processing for key: " + key);
            processingFlags.put(key, true);
            processNextMessage(key);
        }
    }

    /**
     * Processes the next message for the given key
     * @param key the key to process the next message for
     */
    private void processNextMessage(int key) {
        Log.d("WebSocketService", "Processing next message for key: " + key);
        Queue<JSONObject> queue = messageQueues.get(key);
        if (queue == null || queue.isEmpty()) {
            processingFlags.put(key, false);
            return;
        }

        JSONObject msg = queue.poll();
        handleMessage(key, msg);
    }

    /**
     * Handles a message for the given key and sends an intent to the BattleActivity
     * telling it what to do with the message
     * @param key the key to handle the message for
     * @param msg the message to handle
     */
    private void handleMessage(int key, JSONObject msg) {
        Log.d("WebSocketService", "Handling message for key: " + key);
        String type = null;
        try {
            type = msg.getString("type");
            Intent intent;
            switch(type) {
                case "placeCard":
                    Log.d("WebSocketService", "Received placeCard message");
                    Log.d("ProcessNextMessage", "ProcessNextMessage: placeCard");
                    intent = new Intent("ReceivePlaceCardMessage");
                    intent.putExtra("fieldSpot", msg.getInt("fieldSpot"));
                    intent.putExtra("cardId", msg.getInt("cardId"));
                    intent.putExtra("characterId", msg.getInt("characterId"));
                    break;
                case "direction":
                    intent = new Intent("ReceiveDirectionMessage");
                    Log.d("ProcessNextMessage", "ProcessNextMessage: direction");
                    intent.putExtra("xcoord", msg.getDouble("xcoord"));
                    intent.putExtra("ycoord", msg.getDouble("ycoord"));
                    intent.putExtra("time", msg.getDouble("time"));
                    intent.putExtra("characterId", msg.getInt("characterId"));
                    break;
                case "attack":
                    intent = new Intent("ReceiveAttackMessage");
                    Log.d("ProcessNextMessage", "ProcessNextMessage: attack");
                    intent.putExtra("damageTakenPerSecond", msg.getInt("damageTakenPerSecond"));
                    intent.putExtra("time", msg.getInt("time"));
                    intent.putExtra("characterId", msg.getInt("characterId"));
                    break;
                case "characterDied":
                    intent = new Intent("ReceiveCharacterDiedMessage");
                    Log.d("ProcessNextMessage", "ProcessNextMessage: death");
                    intent.putExtra("characterId", msg.getInt("characterId"));
                    break;
                case "roundWin":
                    intent = new Intent("ReceiveRoundWinMessage");
                    Log.d("ProcessNextMessage", "ProcessNextMessage: roundWin");
                    intent.putExtra("characterId", msg.getInt("characterId"));
                    break;
                case "roundLoss":
                    intent = new Intent("ReceiveRoundLossMessage");
                    Log.d("ProcessNextMessage", "ProcessNextMessage: roundLoss");
                    intent.putExtra("characterId", msg.getInt("characterId"));
                    break;
                case "roundStart":
                    intent = new Intent("ReceiveRoundStartMessage");
                    Log.d("ProcessNextMessage", "ProcessNextMessage: roundStart");
                    intent.putExtra("characterId", msg.getInt("characterId"));
                    break;
                case "gameWin":
                    intent = new Intent("ReceiveGameWonMessage");
                    Log.d("ProcessNextMessage", "ProcessNextMessage: gameWon");
                    intent.putExtra("characterId", msg.getInt("characterId"));
                    break;
                case "gameLoss":
                    intent = new Intent("ReceiveGameLostMessage");
                    Log.d("ProcessNextMessage", "ProcessNextMessage: gameLost");
                    intent.putExtra("characterId", msg.getInt("characterId"));
                    break;
                default:
                    Log.d("WebSocketService", "Invalid message type: " + type);
                    throw new JSONException("Invalid message type");
            }
            intent.putExtra("key", key);
            Log.d("WebSocketService", "Sending intent: " + intent.toString());
            LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(intent);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }
}

