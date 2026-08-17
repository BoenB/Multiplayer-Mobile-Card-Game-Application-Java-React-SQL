package com.example.androidexample;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

/**
 * This is the settings page of the application
 * On this page, the user has the ability to do things like logout,
 * change their username, reset their password, delete their account,
 * delete their current stats, create new stats, navigate to the friends page,
 * and view their chat history.
 *
 * @author Grayson
 * @author Casey
 */
public class SettingsActivity extends AppCompatActivity {

    /**
     * This is the title of the page
     */
    private TextView titleText;

    /**
     * This is the logout button
     */
    private Button logoutButton;

    /**
     * This is the change username button
     */
    private Button changeUsernameButton;

    /**
     * This is the reset password button
     */
    private Button resetPasswordButton;

    /**
     * This is the delete account button
     */
    private Button deleteAccountButton;

    /**
     * This is the back button
     */
    private Button backButton;

    /**
     * This is the delete stats button
     */
    private Button deleteStatsButton;

    /**
     * This is the create stats button
     */
    private Button createStatsButton;

    /**
     * This is the friends button
     */
    private Button friendsButton;

    /**
     * This is the chat history button
     */
    private Button chatHistoryButton;

    /**
     * This is the button to request moderator or admin access
     */
    private Button requestAccessButton;

    /**
     * This is the button to view bans and ban accounts that only has access for moderators
     */
    private Button bansButton;

    // private static final String URL_DELETE_POSTMAN = "https://fd131189-5868-4f34-853c-75bb4b6b3411.mock.pstmn.io/Persons/"; // define url for postman mock server

    /**
     * This is the URL for the delete request
     */
    private static final String URL_DELETE_BACKEND = "http://10.90.73.78:8080/Persons/";

    /**
     * This is the URL for the user stats request
     */
    private static final String URL_STAT = "http://10.90.73.78:8080/PersonStat";

    /**
     * This is the message response
     */
    private String msgResponse; // define message response variable

    /**
     *
     */
    private static final String URL_REQUEST_JSON_OBJECT_REQ = "http://10.90.73.78:8080/RoleRequests";
    //private AlertDialog deleteAlert;

    /**
     * Username of the user that is currently logged in
     */
    String username;

    /**
     * ID of the user that is currently logged in
     */
    int personId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        username = prefs.getString("username", "");
        personId = prefs.getInt("personId", -1);

        titleText = findViewById(R.id.settings_title_txt);
        logoutButton = findViewById(R.id.settings_logout_btn);
        changeUsernameButton = findViewById(R.id.settings_change_username_btn);
        resetPasswordButton = findViewById(R.id.settings_reset_password_btn);
        deleteAccountButton = findViewById(R.id.settings_delete_account_btn);
        backButton = findViewById(R.id.settings_back_btn);
        deleteStatsButton = findViewById(R.id.delete_stats_btn);
        createStatsButton = findViewById(R.id.create_stats_btn);
        friendsButton = findViewById(R.id.friendsBtn);
        chatHistoryButton = findViewById(R.id.chatHistoryBtn);
        requestAccessButton = findViewById(R.id.request_access_btn);
        bansButton = findViewById(R.id.bans_btn);

        bansButton.setVisibility(View.INVISIBLE);
        titleText.setText("Settings");
        logoutButton.setText("Logout");
        changeUsernameButton.setText("Change Username");
        resetPasswordButton.setText("Reset Password");
        deleteAccountButton.setText("Delete Account");
        backButton.setText("Back");
        deleteStatsButton.setText("Delete Stats");
        createStatsButton.setText("Create Stats");
        friendsButton.setText("Friends");
        chatHistoryButton.setText("Chat history");
        requestAccessButton.setText("Request Access");

        getModeratorRequest(personId);

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        changeUsernameButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, ChangeActivity.class);
                intent.putExtra("isUsername", true);
                startActivity(intent);
            }
        });

        resetPasswordButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, ChangeActivity.class);
                intent.putExtra("isUsername", false);
                startActivity(intent);
            }
        });

        deleteAccountButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makeDeleteRequest(personId);
            }
        });

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
                intent.putExtra("option", 1);
                startActivity(intent);
            }
        });

        deleteStatsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteStatsPrompt();
            }
        });

        createStatsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCreateStatsPrompt();
            }
        });
        friendsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, FriendsActivity.class);
                startActivity(intent);
            }
        });

        chatHistoryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, ChatHistoryActivity.class);
                startActivity(intent);
            }
        });

        requestAccessButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, RequestActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * Sets the ban button if the user is a moderator
     */
    private void setBanButton() {
        bansButton.setVisibility(View.VISIBLE);
        bansButton.setText("Bans");
        bansButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, BanActivity.class);
                startActivity(intent);
            }
        });
    }


    /**
     * Makes a DELETE request to the backend server
     * @param id the ID of the account to delete
     */
    private void makeDeleteRequest (int id) {

        StringRequest stringRequest = new StringRequest(
                Request.Method.DELETE,
                URL_DELETE_BACKEND + id + "/delete",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Handle the successful response here
                        Log.d("Volley Response", response);
                        msgResponse = response.toString();
                        if(msgResponse.contains("success")) { // Checking to see if the response is what we expect
                            Toast.makeText(getApplicationContext(), "Account Deleted", Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
                            startActivity(intent);
                        } else {
                            Toast.makeText(getApplicationContext(), "Unexpected Response", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle any errors that occur during the request
                        Log.e("Volley Error", error.toString());
                        msgResponse = error.toString();
                    }
                }
        ) {

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                //                headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
                //                headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                //                params.put("param1", "value1");
                //                params.put("param2", "value2");
                return params;
            }
        };

        // Adding request to request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(stringRequest);
    }

    /**
     * Shows a prompt for the user to enter an ID to delete
     */
//    private void showDeletePrompt() {
//        // Create an EditText view for input
//        final EditText input = new EditText(this);
//
//        // Build the dialog
//        new AlertDialog.Builder(this)
//                .setTitle("Enter an ID")
//                .setMessage("Please type the ID of the account and account stats you wish to delete below:")
//                .setView(input)
//                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialog, int which) {
//                        String userInput = input.getText().toString();
//                        int id = Integer.parseInt(userInput);
//                        makeDeleteRequest(id);
//                    }
//                })
//                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialog, int which) {
//                        dialog.cancel();
//                    }
//                })
//                .show();
//    }

    /**
     * Shows a prompt for the user to enter an ID to delete their stats
     */
    private void showDeleteStatsPrompt() {
        // Create an EditText view for input
        final EditText input = new EditText(this);

        // Build the dialog
        new AlertDialog.Builder(this)
                .setTitle("Enter an ID")
                .setMessage("Please type the ID of the account and account stats you wish to delete below:")
                .setView(input)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String userInput = input.getText().toString();
                        int id = Integer.parseInt(userInput);
                        deleteStats(id);
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                })
                .show();
    }


    /**
     * Deletes the stats of the user with the given ID
     *
     * @param id the ID of the user to delete stats for
     */
    private void deleteStats(int id) {
        StringRequest stringRequest = new StringRequest(
                Request.Method.DELETE,
                URL_STAT + "/" + id,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Handle the successful response here
                        Log.d("Volley Response", response);
                        msgResponse = response.toString();
                        if(msgResponse.contains("{\"message\":\"success\"}")) { // Checking to see if the response is what we expect
                            Toast.makeText(getApplicationContext(), "Stats Deleted", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(getApplicationContext(), "Unexpected Response", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle any errors that occur during the request
                        Log.e("Volley Error", error.toString());
                        msgResponse = error.toString();
                    }
                }
        ) {

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                //                headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
                //                headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                //                params.put("param1", "value1");
                //                params.put("param2", "value2");
                return params;
            }
        };

        // Adding request to request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(stringRequest);
    }


    /**
     * Shows a prompt for the user to enter an ID to create their stats
     */
    private void showCreateStatsPrompt() {
        // Create an EditText view for input
        final EditText input = new EditText(this);

        // Build the dialog
        new AlertDialog.Builder(this)
                .setTitle("Enter an ID")
                .setMessage("Please type the ID of the account and account stats you wish to delete below:")
                .setView(input)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String userInput = input.getText().toString();
                        int id = Integer.parseInt(userInput);
                        createUserStats(id);
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                })
                .show();
    }

    /**
     * Creates the stats for the user with the given ID
     *
     * @param userId the ID of the user to create stats for
     */
    private void createUserStats(int userId) {
        StringRequest stats = new StringRequest(
                Request.Method.POST,
                URL_STAT + "/" + userId,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("Volley Response", response);
                        msgResponse = response;
                        if(msgResponse.contains("{\"message\":\"success\"}")) { // Checking to see if the response is what we expect
                            Toast.makeText(getApplicationContext(), "Creating User stats", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(getApplicationContext(), "Unexpected Response", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle any errors that occur during the request
                        Log.e("Volley Error", error.toString());
                        msgResponse = error.toString();
                    }
                }
        ) {
            @Override

            public String getBodyContentType() {
                return "application/json; charset=utf-8";
            }

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                //                headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
                //                headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                //                params.put("param1", "value1");
                //                params.put("param2", "value2");
                return params;
            }
        };

        // Adding request to request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(stats);
    }

    /**
     * Gets the moderator status of the user with the given ID
     * @param id the ID of the user to get the moderator status for
     */
    private void getModeratorRequest(int id) {
        Log.d("GetRequest", "Preparing request...");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_REQUEST_JSON_OBJECT_REQ + "/" + id + "/roles", null,
                response -> {
                    Log.d("GetRequest", "Response received: " + response.toString());
                    if(response.toString().contains("\"moderator\":true")) {
                        setBanButton();
                    }
                },
                error -> {
                    Log.e("GetRequest", "Error response received", error);

                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json"); // Set content type
                Log.d("GetRequest", "Headers set: " + headers.toString());
                return headers;
            }
        };
        Log.d("GetRequest", "Sending request...");
        Volley.newRequestQueue(this).add(request); // Add request to queue
    }
}