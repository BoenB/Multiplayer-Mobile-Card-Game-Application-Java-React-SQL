package com.example.androidexample;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * This is the lobby page of the application
 * 
 * In this activity the user can chat with other players and start a battle
 * once all players are ready
 * The user also sees all users that are in the lobby as well as the lobby name and code
 * The user can also leave the lobby
 * @author Grayson
 */
public class LobbyActivity extends AppCompatActivity {

    /**
     * This is the key that is used to identify the battle websocket
     */
    private String battleKey = "battle1";

    /**
     * This is the url for the battle websocket
     */
    private String serverUrlBase = "ws://10.90.73.78:8080/battle/";

    /**
     * This is the TextView that is used to display the lobby name
     */
    private TextView lobbyName;

    /**
     * This is the TextView that is used to display the lobby code
     */
    private TextView lobbyCodeTxt;

    /**
     * This is the button that is used to ready up in the lobby
     */
    private Button readyButton;

    /**
     * This is the button that is used to leave the lobby
     */
    private Button leaveButton;

    /**
     * This is the username of the user that is currently logged in
     */
    private String username;

    /**
     * This is the id of the user that is currently logged in
     */
    private int personId;

    /**
     * This is the array of TextViews that are used to display the names of the players in the lobby
     */
    private TextView[] playerNames;

    /**
     * This is the list of players in the lobby
     */
    private List<String> players = new ArrayList<>();

    /**
     * This is the map of players in the lobby and their ready status
     */
    private Map<String, Boolean> readyMap = new HashMap<>();

    /**
     * This is the LinearLayout that is used to display the chat messages
     */
    private LinearLayout chatLayout;

    /**
     * This is the ScrollView that is used to scroll the chat messages
     */
    private ScrollView chatScroll;

    /**
     * This is the EditText that is used to enter messages in the chat
     */
    private EditText messageEditText;

    /**
     * This is the Button that is used to send messages in the chat
     */
    private Button sendButton;

    /**
     * This is the lobby code that is used to identify the lobby
     */
    private String lobbyCode;

    /**
     * This is a boolean that is used to check if the user is ready to start a battle
     */
    private boolean isReady = false;

    /**
     * This is the URL for the lobby
     */
    private static final String URL_LOBBY = "http://10.90.73.78:8080/lobbies";

    /**
     * This is the BroadcastReceiver that is used to receive messages from the lobby
     */
    private final BroadcastReceiver lobbyReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String key = intent.getStringExtra("key");
            if (key == null || !key.equals(lobbyCode)) return;  // ignore other lobbies

            String updateMessage = intent.getStringExtra("update_message");
            handleLobbyUpdate(updateMessage);
        }
    };

    /**
     * This is the BroadcastReceiver that is used to receive messages from the chat
     */
    private final BroadcastReceiver chatReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String key = intent.getStringExtra("key");
            if (key == null || !key.equals(lobbyCode)) return;  // ignore other lobbies

            String message = intent.getStringExtra("message");
            addChatMessage(message);
        }
    };



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lobby);

        //This is used to fill out the player names in the lobby
        playerNames = new TextView[]{
                findViewById(R.id.player1),
                findViewById(R.id.player2),
                findViewById(R.id.player3),
                findViewById(R.id.player4)
        };

        /* Initialize UI elements */
        chatLayout = findViewById(R.id.chatContainer);
        chatScroll = findViewById(R.id.chatScroll);
        messageEditText = findViewById(R.id.messageEditText);
        sendButton = findViewById(R.id.sendButton);
        lobbyName = findViewById(R.id.lobbyName);
        lobbyCodeTxt = findViewById(R.id.lobbyCode);
        readyButton = findViewById(R.id.readyButton);
        leaveButton = findViewById(R.id.leaveButton);



        /* Get the lobby code from the intent */
        Intent intent = getIntent();
        lobbyCode = intent.getStringExtra("lobbyCode");

        /* Get the username and personId from the shared preferences */
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        username = prefs.getString("username", "");
        personId = prefs.getInt("personId", -1);

        /* get lobby info */
        getLobbyInfo(lobbyCode);

        /* Create a WebSocket connection to the server */
        String wsUrl = "ws://10.90.73.78:8080/chat/" + lobbyCode + "/" + username;
        Intent connectIntent = new Intent(this, WebSocketServiceChat.class);
        connectIntent.setAction("CONNECT");
        connectIntent.putExtra("url", wsUrl);
        connectIntent.putExtra("key", lobbyCode);
        startService(connectIntent);

        /* Register the BroadcastReceiver with the LocalBroadcastManager */
        LocalBroadcastManager lbm = LocalBroadcastManager.getInstance(this);
        lbm.registerReceiver(lobbyReceiver, new IntentFilter("LOBBY_EVENT"));
        lbm.registerReceiver(chatReceiver, new IntentFilter("CHAT_EVENT"));


        /* This is the button that is used to ready up in the lobby */
        readyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isReady = !isReady;
                readyButton.setText(isReady ? "Unready" : "Ready");
                readyButton.setBackgroundColor(isReady ? Color.parseColor("#E74C3C") : Color.parseColor("#2ECC71"));

                String msg = username + (isReady ? " is ready" : " is not ready");
                Intent sendIntent = new Intent("SendWebSocketMessage");
                sendIntent.putExtra("key", lobbyCode);
                sendIntent.putExtra("message", msg);
                LocalBroadcastManager.getInstance(LobbyActivity.this).sendBroadcast(sendIntent);
                toggleReady(lobbyCode, personId);

            }
        });

        /* This is the button that is used to leave the lobby */
        leaveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                leaveLobby(lobbyCode, personId);
                Intent disconnectIntent = new Intent(LobbyActivity.this, WebSocketServiceChat.class);
                disconnectIntent.setAction("DISCONNECT");
                disconnectIntent.putExtra("key", lobbyCode);
                startService(disconnectIntent);
            }
        });

        /* This is the button that is used to send messages*/
        sendButton.setOnClickListener(v -> {
            String msg = messageEditText.getText().toString().trim();
            if (!msg.isEmpty()) {
                sendChatMessage(msg);
                messageEditText.setText("");
            }

        });

    }

    /**
     * This method starts the battle activity when all players are ready
     */
    private void StartBattle() {

        Intent intent = new Intent(LobbyActivity.this, BattleActivity.class);
        intent.putExtra("battleKey", battleKey);
        startActivity(intent);

        String serverUrl = serverUrlBase + lobbyCode + "/" + username;
//        Intent disconnectIntent = new Intent(LobbyActivity.this, WebSocketServiceChat.class);
//        disconnectIntent.setAction("DISCONNECT");
//        disconnectIntent.putExtra("key", lobbyCode);
//        startService(disconnectIntent);
        Intent serviceIntent = new Intent(this, WebSocketService.class);
        Log.d("", "Starting service");
        serviceIntent.setAction("CONNECT");
        serviceIntent.putExtra("key", battleKey);
        serviceIntent.putExtra("url", serverUrl);
        startService(serviceIntent);


    }


    /**
     * This method gets the lobby info from the server
     * @param lobbyCode the lobby code of the lobby
     */
    private void getLobbyInfo(String lobbyCode) {
        JsonObjectRequest lobbyInfoRequest = new JsonObjectRequest(
                Request.Method.GET,
                URL_LOBBY + "/" + lobbyCode,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String nameOfLobby = response.getString("lobbyName");
                            String codeOfLobby = response.getString("lobbyCode");

                            lobbyName.setText("Name: " + nameOfLobby);
                            lobbyCodeTxt.setText("Code: " + codeOfLobby);

                            if (response.has("readyStatus")) {
                                JSONArray playersArray = response.getJSONArray("readyStatus");
                                players.clear();
                                readyMap.clear();

                                for (int i = 0; i < playersArray.length(); i++) {
                                    JSONObject playerObj = playersArray.getJSONObject(i);
                                    String username = playerObj.getString("username");
                                    boolean ready = playerObj.getBoolean("ready");

                                    players.add(username);
                                    readyMap.put(username, ready);
                                }

                                updateUI();
                            }

                        } catch (JSONException e) {

                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        Toast.makeText(getApplicationContext(), "Error parsing data", Toast.LENGTH_LONG).show();
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(lobbyInfoRequest);
    }

    /**
     * This DELETE method is the method that allows the user to leave the lobby
     * @param lobbyCode the lobby code of the lobby
     * @param playerId the id of the player that is leaving the lobby
     */
    private void leaveLobby(String lobbyCode, int playerId) {
        JsonObjectRequest leaveLobbyRequest = new JsonObjectRequest(
                Request.Method.DELETE,
                URL_LOBBY + "/" + lobbyCode + "/leave/" + playerId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        if (response.toString().contains("Host left, lobby closed")) {
                            Intent intent = new Intent(LobbyActivity.this, MainActivity.class);
                            intent.putExtra("option", 1);
                            startActivity(intent);
                            //deleteLobby(lobbyCode);
                        } else if (response.toString().contains("Player left lobby")) {
                            Intent intent = new Intent(LobbyActivity.this, MainActivity.class);
                            intent.putExtra("option", 1);
                            startActivity(intent);
                        } else {
                            Toast.makeText(getApplicationContext(), "Failed to leave lobby", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                        Toast.makeText(getApplicationContext(), "Error parsing data", Toast.LENGTH_LONG).show();
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(leaveLobbyRequest);
    }


//    private void deleteLobby(String lobbyCode) {
//        JsonObjectRequest deleteLobbyRequest = new JsonObjectRequest(
//                Request.Method.DELETE,
//                URL_LOBBY + "/delete/" + lobbyCode,
//                null,
//                new Response.Listener<JSONObject>() {
//                    @Override
//                    public void onResponse(JSONObject response) {
//                        if(response.toString().contains("Lobby deleted successfully")) {
//                            Intent intent = new Intent(LobbyActivity.this, MainActivity.class);
//                            intent.putExtra("option", 1);
//                            startActivity(intent);
//                        } else {
//                            Toast.makeText(getApplicationContext(), "Failed to delete lobby", Toast.LENGTH_LONG).show();
//                        }
//                    }
//                },
//                new Response.ErrorListener(){
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        Log.e("Volley Error", error.toString());
//                        Toast.makeText(getApplicationContext(), "failed to load data", Toast.LENGTH_LONG).show();
//                    }
//                }
//        );
//        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(deleteLobbyRequest);
//    }

    /**
     * This method is called when the activity is destroyed
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        LocalBroadcastManager lbm = LocalBroadcastManager.getInstance(this);
        lbm.unregisterReceiver(lobbyReceiver);
        lbm.unregisterReceiver(chatReceiver);
    }


    /**
     * This method sends a message to the chat
     * @param message the message to be sent
     */
    private void sendChatMessage(String message) {
        Intent intent = new Intent("SendWebSocketMessage"); // matches service receiver
        intent.putExtra("key", lobbyCode);   // ✅ target correct WebSocket
        intent.putExtra("message", message);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }

    /**
     * This method adds a message to the chat
     * @param text the text of the message
     */
    private void addChatMessage(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(12);
        tv.setPadding(8, 4, 8, 4);
        tv.setTextColor(Color.BLACK);
        chatLayout.addView(tv);

        // auto scroll
        chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
    }

    /**
     * This method handles the lobby update
     * @param msg the message that is sent to the lobby
     */
    private void handleLobbyUpdate(String msg) {
        if (msg.startsWith("[SYSTEM]")) msg = msg.substring(8).trim();

        addChatMessage("[SYSTEM] " + msg);

        if (msg.contains("has joined the lobby")) {
            String name = msg.split(" ")[0];
            addPlayer(name);
        } else if (msg.contains("has left the lobby")) {
            String name = msg.split(" ")[0];
            removePlayer(name);
        } else if(msg.contains("All players ready")) {
            StartBattle();
        }
    }

    /**
     * This method adds a player to the lobby
     * @param name the name of the player
     */
    private void addPlayer(String name) {
        if (players.size() < 4 && !players.contains(name)) {
            players.add(name);
            readyMap.put(name, false);
            updateUI();
        }
    }

    /**
     * This method removes a player from the lobby
     * @param name the name of the player
     */
    private void removePlayer(String name) {
        players.remove(name);
        readyMap.remove(name);
        updateUI();
    }

    /**
     * This method updates the UI of the lobby
     */
    private void updateUI() {
        for (int i = 0; i < 4; i++) {
            if (i < players.size()) {
                String name = players.get(i);
                playerNames[i].setText(name);
            } else {
                playerNames[i].setText("Empty Slot");
            }
        }
    }

    /**
     * This method toggles the ready status of the player
     * @param lobbyCode the lobby code of the lobby
     * @param playerId the id of the player
     */
    private void toggleReady(String lobbyCode, int playerId) {
        JsonObjectRequest readyRequest = new JsonObjectRequest(
                Request.Method.POST,
                URL_LOBBY + "/" + lobbyCode + "/ready/" + playerId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        if(response.toString().contains("All players ready!")) {
                            broadcastAllReady(lobbyCode);
                        } else if (response.toString().contains("Ready status updated")) {
                            Log.d("Volley Response", response.toString());
                        }
                        else {
                            Toast.makeText(getApplicationContext(), "Failed to update ready status", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(getApplicationContext(), "failed to load data", Toast.LENGTH_LONG).show();
                    }
                }
                );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(readyRequest);
    }

    /**
     * This method broadcasts the all players ready message to the lobby
     * @param lobbyCode the lobby code of the lobby
     */
    private void broadcastAllReady(String lobbyCode) {
        Intent intent = new Intent("SendWebSocketMessage");
        intent.putExtra("key", lobbyCode);
        intent.putExtra("message", "[SYSTEM] All players ready!");
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }

}