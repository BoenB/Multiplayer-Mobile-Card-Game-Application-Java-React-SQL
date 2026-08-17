package com.example.androidexample;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Activity for requesting access to either the admin or moderator role.
 * The requests will be evaluated and either accepted or rejected by an admin on the
 * request evaluation page.
 */
public class RequestActivity extends AppCompatActivity {

    /**
     * URL for requests for the requests table in the database
     */
    private static final String URL_REQUESTS_JSON_OBJECT_REQ = "http://10.90.73.78:8080/RoleRequests";

    /**
     * Button to get back to the settings page
     */
    private Button backButton;

    /**
     * Button to get to the request evaluation page
     */
    private Button adminButton;

    /**
     * Checkbox that indicates that the user wants to have access to the admin role
     */
    private CheckBox adminCheckBox;

    /**
     * Checkbox that indicates that the user wants to have access to the moderator role
     */
    private CheckBox moderatorCheckBox;

    /**
     * EditText to enter a reason for the request
     */
    private EditText reasonText;

    /**
     * Button to create a new request with the filled in information
     */
    private Button createRequestButton;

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
        setContentView(R.layout.activity_requests);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        username = prefs.getString("username", "");
        personId = prefs.getInt("personId", -1);

        adminButton = findViewById(R.id.requests_admin_btn);
        backButton = findViewById(R.id.requests_back_btn);
        adminCheckBox = findViewById(R.id.requests_admin_checkbox);
        moderatorCheckBox = findViewById(R.id.requests_moderator_checkbox);
        reasonText = findViewById(R.id.requests_reason_edt);
        createRequestButton = findViewById(R.id.requests_create_btn);

        backButton.setText("Back");
        createRequestButton.setText("Create Request");
        adminCheckBox.setText("Admin");
        moderatorCheckBox.setText("Moderator");

        adminButton.setVisibility(View.INVISIBLE);


        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(RequestActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        createRequestButton.setOnClickListener(v -> {
            JSONObject requestBody = new JSONObject();
            try {
                requestBody.put("reason", reasonText.getText().toString());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            if(adminCheckBox.isChecked()) {
                makeAdminJsonObjReq(requestBody);
            }
            if(moderatorCheckBox.isChecked()) {
                makeModJsonObjReq(requestBody);
            }
        });

        getAdminRequest(personId);
    }

    /**
     * Makes a POST request to the requests table in the database to create a new request
     * @param requestBody the JSON object to send to the server
     */
    private void makeAdminJsonObjReq(JSONObject requestBody) {
        Log.d("PostRequest", "Preparing request...");
        Log.d("PostRequest", "Request body: " + requestBody.toString());


        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, URL_REQUESTS_JSON_OBJECT_REQ + "/" + personId + "/admin", requestBody,
                response -> {
                    Log.d("PostRequest", "Response received: " + response.toString());
                    if(response.toString().contains("success")) {
                        Toast.makeText(getApplicationContext(), "Request Sent for Approval", Toast.LENGTH_LONG).show();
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

    private void makeModJsonObjReq(JSONObject requestBody) {
        Log.d("PostRequest", "Preparing request...");
        Log.d("PostRequest", "Request body: " + requestBody.toString());


        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, URL_REQUESTS_JSON_OBJECT_REQ + "/" + personId + "/moderator", requestBody,
                response -> {
                    Log.d("PostRequest", "Response received: " + response.toString());
                    if(response.toString().contains("success")) {
                        Toast.makeText(getApplicationContext(), "Request Sent for Approval", Toast.LENGTH_LONG).show();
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
     * Gets the moderator status of the user with the given ID
     * @param id the ID of the user to get the moderator status for
     */
    private void getAdminRequest(int id) {
        Log.d("GetRequest", "Preparing request...");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_REQUESTS_JSON_OBJECT_REQ + "/" + id + "/roles", null,
                response -> {
                    Log.d("GetRequest", "Response received: " + response.toString());
                    if(response.toString().contains("\"admin\":true")) {
                        setAdminButton();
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

    /**
     * Displays the admin button
     */
    private void setAdminButton() {
        adminButton.setVisibility(View.VISIBLE);
        adminButton.setText("Admin");
        adminButton.setOnClickListener(v -> {
            Intent intent = new Intent(RequestActivity.this, RequestEvaluationActivity.class);
            startActivity(intent);
        });
    }
}
