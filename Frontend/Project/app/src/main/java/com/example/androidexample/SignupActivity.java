package com.example.androidexample;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

/**
 * This is the activity for the signup screen and all of its functionality.
 * It allows the user to create a new account with a username, email, and password.
 *
 * @author Casey
 */
public class SignupActivity extends AppCompatActivity {

    /**
     * This EditText is used to capture the new user's username
     */
    private EditText usernameEditText;  // define username edittext variable

    /**
     * This EditText is used to capture the new user's email
     */
    private EditText emailEditText;     // define email edittext variable

    /**
     * This EditText is used to capture the new user's password
     */
    private EditText passwordEditText;  // define password edittext variable

    /**
     * This EditText is used to capture the new user's password confirmation
     */
    private EditText confirmEditText;   // define confirm edittext variable

    /**
     * This Button is used to navigate to the login screen
     */
    private Button loginButton;         // define login button variable

    /**
     * This Button is used to create a new account using the information above
     */
    private Button signupButton;        // define signup button variable

    /**
     * This is the URL for the signup request
     */
    private static final String URL_STRING_REQ = "http://10.90.73.78:8080/Persons/Signup"; // define url for backend server
    // private static final String URL_STRING_REQ = "https://fd131189-5868-4f34-853c-75bb4b6b3411.mock.pstmn.io"; // define url for postman mock server

    //private static final String URL_STATS = "http://10.90.73.78:8080/PersonStat";

    /**
     * This is the ideal response from the server
     */
    private static final String idealResponse = "success";

    /**
     * This is a placeholder for a response message
     */
    private String msgResponse; // define message response variable


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        /* initialize UI elements */
        usernameEditText = findViewById(R.id.old_username_edt);  // link to username edtext in the Signup activity XML
        emailEditText = findViewById(R.id.new_username_edt);        // link to email edtext in the Signup activity XML
        passwordEditText = findViewById(R.id.old_password_edt);  // link to password edtext in the Signup activity XML
        confirmEditText = findViewById(R.id.new_password_edt);    // link to confirm edtext in the Signup activity XML
        loginButton = findViewById(R.id.update_btn);    // link to login button in the Signup activity XML
        signupButton = findViewById(R.id.signup_signup_btn);  // link to signup button in the Signup activity XML

        /* click listener on login button pressed */
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });

        /* click listener on signup button pressed */
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* grab strings from user inputs */
                String username = usernameEditText.getText().toString();
                String email = emailEditText.getText().toString();
                String password = passwordEditText.getText().toString();
                String confirm = confirmEditText.getText().toString();

                if (password.equals(confirm)) {

                    try {
                        // Create a JSON object with the username and password
                        JSONObject jsonBody = new JSONObject();
                        jsonBody.put("username", username);
                        jsonBody.put("emailId", email);
                        jsonBody.put("password", password);
                        Log.d("JSON Body", jsonBody.toString());
                        makeStringReqWithBody(jsonBody); // Send the JSON object to make a request and send it to the Volley queue
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                } else {
                    Toast.makeText(getApplicationContext(), "Password don't match", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * This method makes a POST request to add a new user to the person database
     * @param jsonBody the JSON object to send to the server
     */
    private void makeStringReqWithBody (JSONObject jsonBody){
        final String mRequestBody = jsonBody.toString();

        StringRequest stringRequest = new StringRequest(
                Request.Method.POST,
                URL_STRING_REQ,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Handle the successful response here
                        Log.d("Volley Response", response);
                        msgResponse = response.toString();
                        if(msgResponse.contains(idealResponse)) { // Checking to see if the response is what we expect
                            Toast.makeText(getApplicationContext(), "Signing up", Toast.LENGTH_LONG).show();
                            //userInputId();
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
            public byte[] getBody() throws AuthFailureError {
                try {
                    return mRequestBody == null ? null : mRequestBody.getBytes("utf-8");
                } catch (UnsupportedEncodingException uee) {
                    VolleyLog.d("Unsupported Encoding while trying to get the bytes of %s using %s", mRequestBody, "utf-8");
                    return null;
                }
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
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(stringRequest);
    }

        // POST request for User Stats table
//        private void createUserStats(int userId) {
//            StringRequest stats = new StringRequest(
//                    Request.Method.POST,
//                    URL_STATS + "/" + userId,
//                    new Response.Listener<String>() {
//                        @Override
//                        public void onResponse(String response) {
//                            Log.d("Volley Response", response);
//                            msgResponse = response;
//                            if(msgResponse.contains("{\"message\":\"success\"}")) { // Checking to see if the response is what we expect
//                                Toast.makeText(getApplicationContext(), "Creating User stats", Toast.LENGTH_LONG).show();
//                            } else {
//                                Toast.makeText(getApplicationContext(), "Unexpected Response", Toast.LENGTH_LONG).show();
//                            }
//                        }
//                    },
//                    new Response.ErrorListener() {
//                        @Override
//                        public void onErrorResponse(VolleyError error) {
//                            // Handle any errors that occur during the request
//                            Log.e("Volley Error", error.toString());
//                            msgResponse = error.toString();
//                        }
//                    }
//            ) {
//                @Override
//
//                public String getBodyContentType() {
//                    return "application/json; charset=utf-8";
//                }
//
//                @Override
//                public Map<String, String> getHeaders() {
//                    Map<String, String> headers = new HashMap<>();
//                    //                headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
//                    //                headers.put("Content-Type", "application/json");
//                    return headers;
//                }
//
//                @Override
//                protected Map<String, String> getParams() {
//                    Map<String, String> params = new HashMap<>();
//                    //                params.put("param1", "value1");
//                    //                params.put("param2", "value2");
//                    return params;
//                }
//            };
//
//            // Adding request to request queue
//            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(stats);
//        }

//    private void userInputId() {
//        // Create an EditText view for input
//        final EditText input = new EditText(this);
//
//        // Build the dialog
//        new AlertDialog.Builder(this)
//                .setTitle("Enter an ID")
//                .setMessage("Please type the ID of the account you wish to create the stats")
//                .setView(input)
//                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialog, int which) {
//                        String userInput = input.getText().toString();
//                        int id = Integer.parseInt(userInput);
//                        createUserStats(id);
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
}