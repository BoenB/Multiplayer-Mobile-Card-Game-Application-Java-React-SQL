package com.example.androidexample;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;


/**
 * This is the leaderboard activity. It has two different options for dispalying,
 * all players or just friends. It will display the players in descending order
 * based on the amount of wins each player has.
 */
public class LeaderboardActivity extends AppCompatActivity {

    /**
     * Button that takes you back to the main activity
     */
    private Button backButton;

    /**
     * Button that shows you all player stats on the leaderboard
     */
    private Button allButton;

    /**
     * Button that shows just your friends stats on the leaderboard
     */
    private Button friendsButton;

    /**
     * Container that holds the leaderboard
     */
    private LinearLayout leaderboardContainer;

    /**
     * Array List that holds all player stats
     */
    private List<JSONObject> allStats = new ArrayList<>();

    /**
     * Array List that holds all friends stats
     */
    private List<JSONObject> friendsStats = new ArrayList<>();

    private Map<Integer, Integer> statIdToPersonId = new HashMap<>();
    private Map<Integer, String> personIdToUsername = new HashMap<>();
    private List<JSONObject> allPersons = new ArrayList<>();


    /**
     * The URL for the server
     */
    private String serverURL = "http://10.90.73.78:8080/";



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        // setup UI components
        backButton = findViewById(R.id.backButton);
        allButton = findViewById(R.id.all_btn);
        friendsButton = findViewById(R.id.friends_btn);
        leaderboardContainer = findViewById(R.id.leaderboard_container);

        // call get leaderboard data to load in the leaderboard
        fetchPersonsThenStats();



        /**
         * On click listener for the back button
         */
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when signup button is pressed, use intent to switch to Signup Activity */
                Intent intent = new Intent(LeaderboardActivity.this, MainActivity.class);
                intent.putExtra("option", 1);
                startActivity(intent);
            }
        });

        /**
         * On click listener for the all stats button
         */
        allButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadLeaderboard(allStats);
            }
        });

        /**
         * On click listener for the friends button
         */
        friendsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadLeaderboard(friendsStats);
            }
        });
    }

    private void fetchPersonsThenStats() {
        JsonArrayRequest personRequest = new JsonArrayRequest(
                Request.Method.GET,
                serverURL + "Persons",
                null,
                response -> {
                    allPersons.clear();
                    statIdToPersonId.clear();
                    personIdToUsername.clear();

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject person = response.getJSONObject(i);
                            int personId = person.getInt("id");
                            String username = person.getString("username");

                            allPersons.add(person);
                            personIdToUsername.put(personId, username);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    // Now fetch stats
                    fetchStats();
                },
                error -> error.printStackTrace()
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(personRequest);
    }

    private void fetchStats() {
        JsonArrayRequest statsRequest = new JsonArrayRequest(
                Request.Method.GET,
                serverURL + "PersonStats",
                null,
                response -> {
                    allStats.clear();
                    friendsStats.clear();

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject stat = response.getJSONObject(i);

                            // Attach the correct personId from allPersons
                            int personId = allPersons.get(i).getInt("id");
                            stat.put("personId", personId);

                            allStats.add(stat);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    // Load leaderboard
                    loadLeaderboard(allStats);

                    // Load friends
                    getFriends();
                },
                error -> error.printStackTrace()
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(statsRequest);
    }

    /**
     * This method loads the leaderboard with the players who have the highest win count at the
     * beginning and then goes in descending order
     * @param stats - Array list of the stats of the players
     */
    private void loadLeaderboard(List<JSONObject> stats) {
        leaderboardContainer.removeAllViews();

        Collections.sort(stats, (o1, o2) -> {
            try {
                int gamesWon1 = o1.getInt("gamesWon");
                int gamesWon2 = o2.getInt("gamesWon");
                return Integer.compare(gamesWon2, gamesWon1);
            } catch (Exception e) {
                e.printStackTrace();
                return 0;
            }
        });

        int ranking = 1;

        for(JSONObject stat : stats) {
            try {
                int gamesWon = stat.getInt("gamesWon");
                int personId = stat.getInt("personId");

                Button row = new Button(this);
                row.setText(ranking + ". Loading..."); // temporary text
                row.setTextSize(18);
                row.setTypeface(null, Typeface.BOLD);
                row.setTextColor(Color.BLACK);
                row.setBackgroundResource(R.drawable.leaderboard_button);
                row.setPadding(16, 16, 16, 16);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(0, 0, 0, 16);
                row.setLayoutParams(params);

                final int currentRanking = ranking;
                getUsernameById(personId, username -> {
                    row.setText(currentRanking + ". " + username + " - Wins: " + gamesWon);
                });

                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        getUserStats(personId);
                    }
                });

                leaderboardContainer.addView(row);

                ranking++;

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    /**
     * This method is a GET request that gets just the person stats for the input userID
     * @param userId - user Id of the person
     */
    public void getUserStats(int userId) {
        JsonObjectRequest stringRequest = new JsonObjectRequest(
                Request.Method.GET,
                serverURL + "PersonStat/" + userId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        if (response == null || response.length() == 0) {
                            Toast.makeText(getApplicationContext(), "No data found for this user", Toast.LENGTH_LONG).show();
                            return;
                        }
                        try {
                            int level = response.getInt("level");
                            int gamesPlayed = response.getInt("gamesPlayed");
                            int gamesWon = response.getInt("gamesWon");

                            // Show the stats in a popup
                            showStatsPopup(level, gamesPlayed, gamesWon, userId);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Error parsing data", Toast.LENGTH_LONG).show();
                        }
                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                        Toast.makeText(getApplicationContext(), "Failed to load data", Toast.LENGTH_LONG).show();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(stringRequest);
    }


    /**
     * This shows a popup of player stats in a neat formatted popup
     * @param level - level of the player
     * @param gamesPlayed - games played by the player
     * @param gamesWon - games won by the player
     * @param personId - id of the player
     */
    private void showStatsPopup(int level, int gamesPlayed, int gamesWon, int personId) {
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.popup_stats, null);

        TextView title = dialogView.findViewById(R.id.popup_title);
        TextView message = dialogView.findViewById(R.id.popup_message);

        title.setText("Player Stats");

        getUsernameById(personId, username -> {
            title.setText(username + "'s Stats");
        });


        message.setText(
                "⭐ Level: " + level + "\n" +
                        "🎮 Games Played: " + gamesPlayed + "\n" +
                        "🏆 Games Won: " + gamesWon
        );

        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.RoundedDialogTheme);
        builder.setView(dialogView);
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());


        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        // Style the OK button
        Button okButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        okButton.setBackground(null); // removes the button border shape
        okButton.setTextColor(Color.parseColor("#FFD75C"));
        okButton.setAllCaps(false);   // keeps text as “Ok” instead of “OK”


    }

    /**
     * This method is a get request that gets the username of the user by their ID
     * @param friendId - id of the person they are trying to get username for
     * @param callback - the name of the user in String format
     */
    public void getUsernameById(int friendId, Consumer<String> callback) {
        JsonObjectRequest usernameRequest = new JsonObjectRequest(
                Request.Method.GET,
                serverURL + "Persons/" + friendId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        try {
                            String username = jsonObject.getString("username");
                            callback.accept(username);
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Something went wrong", Toast.LENGTH_LONG).show();
                            callback.accept("unknown");
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        Toast.makeText(getApplicationContext(), "Something went wrong", Toast.LENGTH_LONG).show();
                        callback.accept("unknown");

                    }

                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(usernameRequest);

    }

    /**
     * This method is a GET request that gets all the friends for the user
     */
    private void getFriends() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        int personId = prefs.getInt("personId", -1);

        JsonArrayRequest friendsRequest = new JsonArrayRequest(
                Request.Method.GET,
                serverURL + "Persons/" + personId + "/friends",
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        friendsStats.clear();
                        List<Integer> friendIds = new ArrayList<>();
                        for(int i = 0; i < response.length(); i++) {
                            try {
                                friendIds.add(response.getInt(i));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }

                        for(JSONObject stat : allStats) {
                            try {
                                int friendId = stat.getInt("personId");
                                if(friendIds.contains(friendId)) {
                                    friendsStats.add(stat);
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                        if(friendsButton.isPressed()) {
                            loadLeaderboard(friendsStats);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                    }
                }

        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(friendsRequest);
    }
}


