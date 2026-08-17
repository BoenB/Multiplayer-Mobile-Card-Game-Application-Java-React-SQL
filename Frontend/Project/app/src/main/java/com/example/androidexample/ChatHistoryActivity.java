package com.example.androidexample;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Activity for displaying chat history.
 * The lobby chats are under the lobby code
 * @author Grayson
 */
public class ChatHistoryActivity extends AppCompatActivity {

    /**
     * This is the container for the chat history
     */
    private LinearLayout container;

    /**
     * This is the URL for the lobbies endpoint
     */
    private static final String URL_LOBBIES = "http://10.90.73.78:8080/lobbies";

    /**
     * This is the URL for the chat history endpoint
     */
    private static final String URL_CHAT_HISTORY = "http://10.90.73.78:8080/chat/history/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_history);
        container = findViewById(R.id.chatHistoryContainer);

        fetchAllLobbies();
    }

    /**
     * This method is a GET request that gets all the lobbies
     */
    private void fetchAllLobbies() {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                URL_LOBBIES,
                null,
                response -> {
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject lobby = response.getJSONObject(i);
                            String code = lobby.getString("lobbyCode");
                            createLobbyPanel(code);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                error -> {
                    Log.e("AllChatHistory", "Failed to fetch lobbies", error);
                    Toast.makeText(this, "Failed to fetch lobbies", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * This method creates a panel for one lobby
     * @param lobbyCode the lobby code
     */
    private void createLobbyPanel( String lobbyCode) {
        LinearLayout lobbyLayout = new LinearLayout(this);
        lobbyLayout.setOrientation(LinearLayout.VERTICAL);
        lobbyLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        lobbyLayout.setPadding(8, 8, 8, 8);
        lobbyLayout.setBackgroundColor(0xFF333333);

        TextView header = new TextView(this);
        header.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        header.setText("▶ " + "(" + lobbyCode + ")");
        header.setTextColor(0xFFFFD75C);
        header.setTextSize(18);
        header.setPadding(16, 16, 16, 16);
        header.setBackgroundColor(0xFF444444);

        LinearLayout messageContainer = new LinearLayout(this);
        messageContainer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        messageContainer.setOrientation(LinearLayout.VERTICAL);
        messageContainer.setVisibility(View.GONE);
        messageContainer.setPadding(16, 16, 16, 16);
        messageContainer.setBackgroundColor(0xFF222222);

        header.setOnClickListener(v -> {
            if (messageContainer.getVisibility() == View.VISIBLE) {
                messageContainer.setVisibility(View.GONE);
                header.setText("▶ " + "(" + lobbyCode + ")");
            } else {
                messageContainer.setVisibility(View.VISIBLE);
                header.setText("▼ " + "(" + lobbyCode + ")");
                fetchChatHistory(lobbyCode, messageContainer);
            }
        });


        lobbyLayout.addView(header);
        lobbyLayout.addView(messageContainer);
        container.addView(lobbyLayout);
    }

    /**
     * This method is a GET request that gets the chat history for one lobby
     * @param lobbyCode the lobby code
     * @param messageContainer the message container
     */
    private void fetchChatHistory(String lobbyCode, LinearLayout messageContainer) {
        String url = URL_CHAT_HISTORY + lobbyCode;

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> displayLobbyHistory(messageContainer, response),
                error -> {
                    Log.e("ChatHistory", "Error fetching chat history for " + lobbyCode, error);
                    addMessageText(messageContainer, "Failed to load history");
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * This method displays the chat history for one lobby
     * @param messageContainer the message container
     * @param messages the messages
     */
    private void displayLobbyHistory(LinearLayout messageContainer, JSONArray messages) {
        messageContainer.removeAllViews();

        if (messages.length() == 0) {
            addMessageText(messageContainer, "[No messages in this lobby]");
            return;
        }

        for (int i = 0; i < messages.length(); i++) {
            try {
                JSONObject msg = messages.getJSONObject(i);
                String username = msg.getString("username");
                String content = msg.getString("content");
                String sent = msg.getString("sent");

                String formatted = "[" + sent.substring(11, 19) + "] " + username + ": " + content;
                addMessageText(messageContainer, formatted);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * This method adds a message to the chat history
     * @param layout the layout
     * @param text the text
     */
    private void addMessageText(LinearLayout layout, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(0xFFFFFFFF);
        tv.setTextSize(14);
        tv.setPadding(8, 4, 8, 4);
        layout.addView(tv);
    }
}
