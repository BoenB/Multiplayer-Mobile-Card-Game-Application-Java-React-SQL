package com.example.androidexample;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Activity for moderators to ban and unban people from a list of all of the people in the database
 */
public class BanActivity extends AppCompatActivity {

    /**
     * Button to get back to the settings page
     */
    private Button backButton;

    /**
     * URL for requests to ban a person from the database
     */
    private static final String URL_PERSON_JSON_OBJECT_REQ = "http://10.90.73.78:8080/Persons";

    /**
     * URL for requests to ban a person from the database
     */
    private static final String URL_JSON_OBJECT_REQ = "http://10.90.73.78:8080/Bans";

    /**
     * Username of the user that is currently logged in
     */
    private String username;

    /**
     * ID of the user that is currently logged in
     */
    private int personId;

    /**
     * Container for the list of people and their ban status
     */
    private LinearLayout container;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bans);

        container = findViewById(R.id.container);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        username = prefs.getString("username", "");
        personId = prefs.getInt("personId", -1);

        backButton = findViewById(R.id.bans_back_btn);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(BanActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        getBanList();
    }

    /**
     * Gets the list of people and their ban status from the database
     */
    void getBanList() {
        Log.d("ListRequest", "Preparing request...");

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL_PERSON_JSON_OBJECT_REQ, null,
                response -> {
                    Log.d("ListRequest", "Response received: " + response.toString());
                    addToBanList(response);
                },
                error -> {
                    Log.e("ListRequest", "Error response received", error);
                }) {

            @Override
            public Map<String, String> getHeaders() {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        Volley.newRequestQueue(this).add(request);

    }

    /**
     * Adds the ban status of each person to the list
     * @param personList the list of all people in the database
     */
    void addToBanList(JSONArray personList) {
        Log.d("ListRequest", "Preparing request...");

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL_JSON_OBJECT_REQ, null,
                response -> {
                    Log.d("ListRequest", "Response received: " + response.toString());

                    try {
                        for(int i = 0; i < personList.length(); i++) {
                            personList.getJSONObject(i).put("ban", false);
                        }
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }

                    for(int i = 0; i < personList.length(); i++) {
                        String name;
                        try {
                            JSONObject person = personList.getJSONObject(i);
                            name = person.getString("username");
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        if(!response.toString().trim().equals("[{}]")) {
                            for (int j = 0; j < response.length(); j++) {
                                try {
                                    if (response.getJSONObject(j).getString("banUsername").equals(name)) {
                                        personList.getJSONObject(i).put("ban", true);
                                    }
                                } catch (JSONException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                        }
                    }
                    createBanList(personList);
                },
                error -> {
                    Log.e("ListRequest", "Error response received", error);
                }) {

            @Override
            public Map<String, String> getHeaders() {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }


    /**
     * Creates the list of people and their ban status
     * @param response the response from the database
     */
    void createBanList(JSONArray response) {
        LayoutInflater inflater = LayoutInflater.from(this);
        boolean first = true;
        try {
            for(int i = 0; i < response.length(); i++) {
                JSONObject person = response.getJSONObject(i);
                String name = person.getString("username");
                boolean isBanned = person.getBoolean("ban");

                View itemView = inflater.inflate(R.layout.item_ban, container, false);

                TextView textView = itemView.findViewById(R.id.username);
                Button banButton = itemView.findViewById(R.id.banButton);
                if(isBanned) {
                    banButton.setText("Unban");
                    if(first) {
                        banButton.setTag("unbanButton");
                        first = false;
                    }
                    banButton.setBackgroundColor(Color.parseColor("#00CC00"));
                } else {
                    banButton.setText("Ban");
                    if(first) {
                        banButton.setTag("thebanButton");
                        first = false;
                    }
                    banButton.setBackgroundColor(Color.parseColor("#CC0000"));
                }
                textView.setText(name);

                banButton.setOnClickListener(v -> {
                    if(isBanned) {
                        UnBanRequest(name);
                    } else {
                        AlertDialog.Builder builder = new AlertDialog.Builder(BanActivity.this);
                        builder.setTitle("Enter Reason");

                        final EditText input = new EditText(BanActivity.this);
                        input.setHint("Reason");
                        input.setInputType(InputType.TYPE_CLASS_TEXT);
                        input.setId(R.id.dialogReason);
                        builder.setView(input);

                        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                String reason = input.getText().toString().trim();
                                BanRequest(name, reason);
                            }
                        });

                        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.cancel();
                            }
                        });

                        builder.show();
                    }
                });

                container.addView(itemView);
            }

        } catch (JSONException e) {
            Log.e("Creating Ban List", "JSON parsing error", e);
        }
    }

    /**
     * Sends a request to ban a person from the database
     * @param name the username of the person to ban
     * @param reason the reason for the ban
     */
    void BanRequest(String name, String reason) {
        Log.d("PostRequest", "Preparing request...");

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("reason", reason);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, URL_JSON_OBJECT_REQ + "/" + name + "/" + personId, requestBody,
                response -> {
                    Log.d("PostRequest", "Response received: " + response.toString());
                    if(response.toString().contains("success")) {
                        Toast.makeText(getApplicationContext(), "Ban Status Updated", Toast.LENGTH_LONG).show();
                        container.removeAllViews();
                        getBanList();
                    }
                },
                error -> {
                    Log.e("PostRequest", "Error response received", error);
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json"); // Set content type
                Log.d("PostRequest", "Headers set: " + headers.toString());
                return headers;
            }
        };
        Log.d("PostRequest", "Sending request...");
        Volley.newRequestQueue(this).add(request); // Add request to queue
    }

    /**
     * Sends a request to unban a person from the database
     * @param name the username of the person to unban
     */
    void UnBanRequest(String name) {
        Log.d("DeleteRequest", "Preparing request...");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, URL_JSON_OBJECT_REQ + "/" + name, null,
                response -> {
                    Log.d("DeleteRequest", "Response received: " + response.toString());
                    if(response.toString().contains("success")) {
                        Toast.makeText(getApplicationContext(), "Ban Status Updated", Toast.LENGTH_LONG).show();
                        container.removeAllViews();
                        getBanList();
                    }
                },
                error -> {
                    Log.e("DeleteRequest", "Error response received", error);
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json"); // Set content type
                Log.d("DeleteRequest", "Headers set: " + headers.toString());
                return headers;
            }
        };
        Log.d("DeleteRequest", "Sending request...");
        Volley.newRequestQueue(this).add(request); // Add request to queue
    }
}
