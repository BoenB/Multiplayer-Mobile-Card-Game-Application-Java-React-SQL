package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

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
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

/**
 * This is the activity for the login screen and all of its functionality.
 * It allows the user to login with a username and password.
 *
 * @author Grayson
 */

public class LoginActivity extends AppCompatActivity {

    /**
     * This button is used to return to the main menu
     */
    private Button backButton;

    /**
     * This EditText is used for the user's username
     */
    private EditText usernameEditText;

    /**
     * This EditText is used for the user's password
     */
    private EditText passwordEditText;

    /**
     * This button is used to login
     */
    private Button loginButton;

    /**
     * This String is used as the url for the login request
     */
    private final String url ="http://10.90.73.78:8080/Persons/login";

    /**
     * This string is the message response from the request
     */
    private String msgResponse;

    /**
     * This string is the username of the user
     */
    private String username;

    /**
     * This int is the id of the user
     */
    private int userId;

    /**
     * This is the URL for the bans table in the database
     */
    private static final String URL_JSON_OBJECT_REQ = "http://10.90.73.78:8080/Bans";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);            // link to Login activity XML

        /* initialize UI elements */
        usernameEditText = findViewById(R.id.login_username_edt);
        passwordEditText = findViewById(R.id.login_password_edt);
        loginButton = findViewById(R.id.login_login_btn);    // link to login button in the Login activity XML
        backButton = findViewById(R.id.login_back_btn);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        /* click listener on login button pressed */
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if(!usernameEditText.getText().toString().isEmpty() && !passwordEditText.getText().toString().isEmpty()) {


                    /* grab strings from user inputs */
                    username = usernameEditText.getText().toString();
                    String password = passwordEditText.getText().toString();
                    try {
                        JSONObject jsonBody = new JSONObject();
                        jsonBody.put("username", username);
                        jsonBody.put("password", password);
                        makeJsonObjReq(jsonBody);
                    } catch (JSONException e) {
                            e.printStackTrace();
                    }
                } else {
                    Toast.makeText(getApplicationContext(), "username or password too short", Toast.LENGTH_LONG).show();
                }
            }

        });
    }

    /**
     * This method makes a POST request to the login endpoint
     * @param jsonBody the JSON object to send to the server
     */
    private void makeJsonObjReq(JSONObject jsonBody) {
        String request = jsonBody.toString();
        StringRequest stringRequest = new StringRequest(
                Request.Method.POST,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Log response for debugging
                        Log.d("Volley Response", response);
                        msgResponse = response;
                        if (msgResponse.contains("{message: Login successful}")) {
                            // Display response in TextView
                            Toast.makeText(getApplicationContext(), "Logging in", Toast.LENGTH_LONG).show();
                            isBanned();
                            getPersonId(username);
                        } else {
                            Toast.makeText(getApplicationContext(), "Something went wrong", Toast.LENGTH_LONG).show();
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
            public byte[] getBody() throws AuthFailureError {
                try {
                    return request == null ? null : request.getBytes("utf-8");
                } catch (UnsupportedEncodingException uee) {
                    VolleyLog.d("Unsupported Encoding while trying to get the bytes of %s using %s", request, "utf-8");
                    return null;
                }
            }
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
     * This method makes a GET request from the server to get the id of a user by their username
     * @param username
     */
    private void getPersonId(String username) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                "http://10.90.73.78:8080/Persons/getId/" + username,
                null,
                response -> {
                    try {
                        if (response.has("personId")) {
                            userId = response.getInt("personId");
                            // Save user info to SharedPreferences
                            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("username", username);
                            editor.putInt("personId", userId);
                            editor.apply(); // or commit()

                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            intent.putExtra("option", 1);
                            startActivity(intent);
                        } else {
                            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.e("JSON Error", e.getMessage());
                        Toast.makeText(this, "Invalid response from server", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("Volley Error", error.toString());
                    Toast.makeText(this, "Failed to get user ID", Toast.LENGTH_SHORT).show();
                });
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * This method makes a GET request to the bans table to check if a user is banned
     */
    private void isBanned() {
        Log.d("GetRequest", "Preparing request...");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_JSON_OBJECT_REQ + "/" + username, null,
                response -> {
                    Log.d("GetRequest", "Response received: " + response.toString());
                    if (response.toString().contains("account banned")) {
                        Intent intent = new Intent(LoginActivity.this, BannedActivity.class);
                        try {
                            intent.putExtra("reason", response.getString("reason"));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        startActivity(intent);
                    } else if((response.toString().contains("Account Not Banned"))) {
                        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putString("username", username);
                        editor.putInt("personId", userId);
                        editor.apply();
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.putExtra("username", usernameEditText.getText().toString());
                        startActivity(intent);
                    }
                },
                error -> {
                    Log.e("GetRequest", "Error response received", error);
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
}
