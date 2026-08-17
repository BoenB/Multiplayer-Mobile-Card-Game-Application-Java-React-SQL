package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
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
 * Activity for evaluating requests for access to either the admin or moderator role.
 */
public class RequestEvaluationActivity extends AppCompatActivity {

    /**
     * URL for requests to a role for a person in the database
     */
    private static final String URL_JSON_OBJECT_REQ = "http://10.90.73.78:8080/RoleRequests";

    /**
     * Button to get back to the requests page
     */
    private Button backButton;

    /**
     * Container for the requests
     */
    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_evaluations);
        container = findViewById(R.id.container);
        backButton = findViewById(R.id.eval_back_btn);

        backButton.setText("Back");
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(RequestEvaluationActivity.this, RequestActivity.class);
            startActivity(intent);
        });

        getRequestList();
    }

    /**
     * Gets a list of requests for a role for a person in the database
     */
    void getRequestList() {
        Log.d("ListRequest", "Preparing request...");

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL_JSON_OBJECT_REQ, null,
                response -> {
                    Log.d("ListRequest", "Response received: " + response.toString());
                    createRequestList(response);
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
     * Creates a list of requests for a role for a person in the database
     *
     * @param response the JSON array of requests to create a list of
     */
    void createRequestList(JSONArray response) {
        LinearLayout container = findViewById(R.id.container);
        LayoutInflater inflater = LayoutInflater.from(this);

        boolean first = true;
        try {
            for(int i = 0; i < response.length(); i++) {
                JSONObject person = response.getJSONObject(i);
                String username = person.getString("username");
                int requestId = person.getInt("requestId");

                View itemView = inflater.inflate(R.layout.item_request, container, false);

                TextView name = itemView.findViewById(R.id.requestUsername);
                TextView reason = itemView.findViewById(R.id.requestReason);
                Button acceptButton = itemView.findViewById(R.id.acceptButton);
                Button rejectButton = itemView.findViewById(R.id.rejectButton);

                name.setText(username);
                reason.setText(person.getString("reason"));

                if(first) {
                    rejectButton.setTag("rejectButton");
                    acceptButton.setTag("acceptButton");
                    first = false;
                }
                acceptButton.setOnClickListener(v -> {
                    EvaluateRequest(requestId, true);
                });

                rejectButton.setOnClickListener(v -> {
                    EvaluateRequest(requestId, false);
                });

                container.addView(itemView);
            }

        } catch (JSONException e) {
            Log.e("Creating Ban List", "JSON parsing error", e);
        }
    }

    /**
     * Evaluates a request for a role for a person in the database
     *
     * @param id the ID of the request to evaluate
     * @param accepted whether the request was accepted or not
     */
    void EvaluateRequest(int id, boolean accepted) {
        Log.d("PostRequest", "Preparing request...");
        Log.d("PostRequest", "URL: " + URL_JSON_OBJECT_REQ + "/" + id);

        String decision;
        if(accepted) {
            decision = "approve";
        } else {
            decision = "disprove";
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, URL_JSON_OBJECT_REQ + "/" + decision + "/" + id, null,
                response -> {
                    Log.d("PostRequest", "Response received: " + response.toString());
                    if(response.toString().contains("success")) {
                        Toast.makeText(getApplicationContext(), "Request Evaluated", Toast.LENGTH_LONG).show();
                        container.removeAllViews();
                        getRequestList();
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
}


