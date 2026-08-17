package com.example.androidexample;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import android.app.Person;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;


/**
 * This is the landing page after a user logs in to the application.
 * It has routing for the cards page, settings page, and lobby page.
 * It also shows the user's statistics.
 * @author Casey
 * @author Grayson
 */
public class MainActivity extends AppCompatActivity {


    /**
     * This Button is used to travel to the login page
     */
    private Button loginButton;     // define login button variable

    /**
     * This Button is used to travel to the signup page
     */
    private Button signupButton;    // define signup button variable

    /**
     * This Button is used to travel to the cards page
     */
    private Button cardsButton;     // define cards button variable

    /**
     * This Button is used to travel to the lobby page of an already created
     * lobby using a code
     */
    private Button joinLobbyButton;     // define lobby button variable

    /**
     * This Button is used to travel to the lobby page of a new lobby
     * that is created by the user
     */
    private Button createLobbyButton;     // define lobby button variable

    /**
     * This Button is used to travel to the settings page
     */
    private Button settingsButton;  // define settings button variable
    //private Button statsButton;

    /**
     * This Button is used to travel to the store page
     */
    private Button storeButton;

    /**
     * This Button is used to travel to the leaderboard page
     */
    private Button leaderboardButton;

    /**
     * This is the personId of the user who is logged in
     */
    private int personId;

    /**
     * This is the layout that holds the user's stats
     */
    private ConstraintLayout stats_layout;

    /**
     * This is the text view that holds the user's level
     */
    private TextView level_value;

    /**
     * This is the text view that holds the user's games played
     */
    private TextView games_played_value;

    /**
     * This is the text view that holds the user's games won
     */
    private TextView games_won_value;

    //private static final String URL_STAT_GET = "http://10.90.73.78:8080/PersonStat";

    /**
     * This is the URL for the user ID GET request
     */
    private static final String URL_ID_GET = "http://10.90.73.78:8080/Persons/username";

    /**
     * This is the URL for the server
     */
    private static final String serverURL = "http://10.90.73.78:8080/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);             // link to Main activity XML

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        personId = prefs.getInt("personId", -1);

        /* initialize UI elements */
        loginButton = findViewById(R.id.main_login_btn);    // link to login button in the Main activity XML
        signupButton = findViewById(R.id.main_signup_btn);  // link to signup button in the Main activity XML
        cardsButton = findViewById(R.id.main_cards_btn);    // link to cards button in the Main activity XML
        joinLobbyButton = findViewById(R.id.join_lobby_btn);    // link to lobby button in the Main activity XML
        createLobbyButton = findViewById(R.id.create_lobby_btn);    // link to lobby button in the Main activity XML
        settingsButton = findViewById(R.id.main_settings_btn); // link to settings button in the Main activity XML
        storeButton = findViewById(R.id.store_btn);         // link to store button in the Main activity XML
        leaderboardButton = findViewById(R.id.leaderboard_btn);
        stats_layout = findViewById(R.id.stats_layout);
        level_value = findViewById(R.id.level_value);
        games_played_value = findViewById(R.id.games_played_value);
        games_won_value = findViewById(R.id.games_won_value);





        /* extract data passed into this activity from another activity */
        Bundle extras = getIntent().getExtras();
        if(extras == null) {
            cardsButton.setVisibility(View.INVISIBLE);              // set cards button invisible
            joinLobbyButton.setVisibility(View.INVISIBLE);          // set lobby button invisible
            createLobbyButton.setVisibility(View.INVISIBLE);
            settingsButton.setVisibility(View.INVISIBLE);           // set settings button invisible
            stats_layout.setVisibility(View.INVISIBLE);
            storeButton.setVisibility(View.INVISIBLE);
            leaderboardButton.setVisibility(View.INVISIBLE);
        } else {
            loginButton.setVisibility(View.INVISIBLE);              // set login button invisible
            signupButton.setVisibility(View.INVISIBLE);             // set signup button invisible
        }

        getUserStats(personId);

        /* click listener on login button pressed */
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when login button is pressed, use intent to switch to Login Activity */
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });

        /* click listener on signup button pressed */
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when signup button is pressed, use intent to switch to Signup Activity */
                Intent intent = new Intent(MainActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });

        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when signup button is pressed, use intent to switch to Signup Activity */
                Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
                intent.putExtra("personId", personId);
                startActivity(intent);
            }
        });

        cardsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when signup button is pressed, use intent to switch to Signup Activity */
                Intent intent = new Intent(MainActivity.this, CardsActivity.class);
                intent.putExtra("personId", personId);
                startActivity(intent);
            }
        });

        joinLobbyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                joinLobbyPrompt();
            }
        });

        createLobbyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createLobby(personId);
            }
        });

        storeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when signup button is pressed, use intent to switch to Signup Activity */
                Intent intent = new Intent(MainActivity.this, StoreActivity.class);
                intent.putExtra("personId", personId);
                startActivity(intent);
            }
        });
        leaderboardButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when signup button is pressed, use intent to switch to Signup Activity */
                Intent intent = new Intent(MainActivity.this, LeaderboardActivity.class);
                startActivity(intent);
            }
        });
    }

//    private void IdGetRequest(String username) {
//        JsonObjectRequest stringRequest = new JsonObjectRequest(
//                Request.Method.GET,
//                URL_ID_GET + "/" + username,
//                null,
//                new Response.Listener<JSONObject>() {
//                    @Override
//                    public void onResponse(JSONObject response) {
//                        // Log response for debugging
//                        Log.d("Volley Response", response.toString());
//                        try {
//                            int personId = response.getInt("id");
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                            Toast.makeText(getApplicationContext(), "Error parsing data", Toast.LENGTH_LONG).show();
//                        }
//                    }
//                },
//
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        // Log error details
//                        Log.e("Volley Error", error.toString());
//
//                        // Display an error message in UI
//                        Toast.makeText(getApplicationContext(), "failed to load data", Toast.LENGTH_LONG).show();
//
//                    }
//                }
//        ) {
//
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                HashMap<String, String> headers = new HashMap<>();
//                // headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
//                headers.put("Content-Type", "application/json");
//                return headers;
//            }
//
//            @Override
//            protected Map<String, String> getParams() {
//                Map<String, String> params = new HashMap<>();
//                // params.put("param1", "value1");
//                // params.put("param2", "value2");
//                return params;
//            }
//        };
//
//        // adding request to volley request queue
//        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(stringRequest);
//    }

    /**
     * Gets the user's stats from the server using a GET request
     *
     * @param userId the ID of the user to get stats for
     */
    private void getUserStats(int userId) {
        JsonObjectRequest stringRequest = new JsonObjectRequest(
                Request.Method.GET,
                serverURL + "PersonStat/" + userId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        // Log response for debugging
                        Log.d("Volley Response", response.toString());
                        try {
                            int level = response.getInt("level");
                            int gamesPlayed = response.getInt("gamesPlayed");
                            int gamesWon = response.getInt("gamesWon");

                            level_value.setText(String.valueOf(level));
                            games_played_value.setText(String.valueOf(gamesPlayed));
                            games_won_value.setText(String.valueOf(gamesWon));
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Error parsing data", Toast.LENGTH_LONG).show();
                        }
                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Log error details
                        Log.e("Volley Error", error.toString());

                        // Display an error message in UI
                        Toast.makeText(getApplicationContext(), "failed to load data", Toast.LENGTH_LONG).show();

                    }
                }
        ) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                // headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
                headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                // params.put("param1", "value1");
                // params.put("param2", "value2");
                return params;
            }
        };

        // adding request to volley request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(stringRequest);
    }

    /**
     * Prompts the user for a lobby code to join
     */
    private void joinLobbyPrompt(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle( "Enter lobby Code");

        final EditText input = new EditText(this);
        input.setHint("Enter lobby code");
        builder.setView(input);

        builder.setPositiveButton("Join", (dialog, which) -> {
            String lobbyCode = input.getText().toString().trim();
            if (!lobbyCode.isEmpty()) {
                joinLobby(personId, lobbyCode);
            } else {
                Toast.makeText(this, "Please enter a code", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();


    }


    /**
     * Joins a lobby with the given lobby code
     * @param playerId the ID of the player joining the lobby
     * @param lobbyCode the code of the lobby to join
     */
    private void joinLobby(int playerId, String lobbyCode) {
        JsonObjectRequest joinLobbyRequest = new JsonObjectRequest(
                Request.Method.POST,
                serverURL + "lobbies/join/" + playerId + "/" + lobbyCode,

                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        if(response.toString().contains("Joined lobby")) {
                            Intent intent = new Intent(MainActivity.this, LobbyActivity.class);
                            intent.putExtra("lobbyCode", lobbyCode);
                            startActivity(intent);
                        } else {
                            Toast.makeText(getApplicationContext(), "Failed to join lobby", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                        Toast.makeText(getApplicationContext(), "failed to load data", Toast.LENGTH_LONG).show();
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(joinLobbyRequest);
    }


    /**
     * Creates a new lobby with the given host ID
     * @param hostId the ID of the host creating the lobby
     */
    private void createLobby(int hostId) {
        JsonObjectRequest createLobbyRequest = new JsonObjectRequest(
                Request.Method.POST,
                serverURL + "lobbies/create/" + hostId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String lobbyCode = response.getString("lobbyCode");
                            if(response.toString().contains("Lobby created")) {
                                Intent intent = new Intent(MainActivity.this, LobbyActivity.class);
                                intent.putExtra("lobbyCode", lobbyCode);
                                startActivity(intent);
                            } else {
                                Toast.makeText(getApplicationContext(), "Lobby creation failed", Toast.LENGTH_LONG).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                        Toast.makeText(getApplicationContext(), "failed to load data", Toast.LENGTH_LONG).show();
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(createLobbyRequest);
    }

}