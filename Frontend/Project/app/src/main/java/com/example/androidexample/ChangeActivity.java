package com.example.androidexample;


import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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
 * This is the activity for changing the username and password
 * @author Grayson
 */
public class ChangeActivity extends AppCompatActivity {

    /**
     * This is the username edittext variable
     */
    private EditText oldUsernameEditText;  // define username edittext variable

    /**
     * This is the new username edittext variable
     */
    private EditText newUsernameEditText;     // define email edittext variable

    /**
     * This is the old password edittext variable
     */
    private EditText oldPasswordEditText;  // define password edittext variable

    /**
     * This is the new password edittext variable
     */
    private EditText newPasswordEditText;   // define confirm edittext variable

    /**
     * This is the update button variable
     */
    private Button updateButton;         // define login button variable

    /**
     * This is the old username textview variable
     */
    private TextView oldUsernameTxt;

    /**
     * This is the new username textview variable
     */
    private TextView newUsernameTxt;

    /**
     * This is the old password textview variable
     */
    private TextView oldPasswordTxt;

    /**
     * This is the new password textview variable
     */
    private TextView newPasswordTxt;

    /**
     * This is the message response variable
     */
    private String msgResponse;

    /**
     * This is the URL for the Persons endpoint
     */
    private static final String URL_PUT = "http://10.90.73.78:8080/Persons";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change);

        /* initialize UI elements */
        oldUsernameEditText = findViewById(R.id.old_username_edt);  // link to username edtext in the Signup activity XML
        newUsernameEditText = findViewById(R.id.new_username_edt);        // link to email edtext in the Signup activity XML
        oldPasswordEditText = findViewById(R.id.old_password_edt);  // link to password edtext in the Signup activity XML
        newPasswordEditText = findViewById(R.id.new_password_edt);    // link to confirm edtext in the Signup activity XML
        updateButton = findViewById(R.id.update_btn);    // link to login button in the Signup activity XML
        oldUsernameTxt = findViewById(R.id.old_username_txt);
        newUsernameTxt = findViewById(R.id.new_username_txt);
        oldPasswordTxt = findViewById(R.id.old_password_txt);
        newPasswordTxt = findViewById(R.id.new_password_txt);


        /* get isUsername from intent */
        boolean isUsername = getIntent().getBooleanExtra("isUsername", false);

        /* set text for username and password fields */
        if (isUsername) {
            newUsernameTxt.setText("New Username:");
            oldUsernameTxt.setText("Old Username:");
            oldPasswordTxt.setText("Password:");
            newPasswordTxt.setVisibility(View.INVISIBLE);
            newPasswordEditText.setVisibility(View.INVISIBLE);
        } else {
            newUsernameTxt.setText("Username:");
            oldPasswordTxt.setText("Old Password:");
            newPasswordTxt.setText("New Password:");
            oldUsernameTxt.setVisibility(View.INVISIBLE);
            oldUsernameEditText.setVisibility(View.INVISIBLE);
        }

        /* set click listener for login button */
        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isUsername) {

                        /* grab strings from user inputs */
                        String oldUsername = oldUsernameEditText.getText().toString();
                        String newUsername = newUsernameEditText.getText().toString();
                        String password = oldPasswordEditText.getText().toString();
                        try {
                            JSONObject jsonBody = new JSONObject();
                            jsonBody.put("oldUsername", oldUsername);
                            jsonBody.put("newUsername",newUsername);
                            jsonBody.put("password", password);
                            changeUsernameReq(jsonBody);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                } else {
                    /* grab strings from user inputs */
                    String username = newUsernameEditText.getText().toString();
                    String oldPassword = oldPasswordEditText.getText().toString();
                    String newPassword = newPasswordEditText.getText().toString();
                    try {
                        JSONObject jsonBody = new JSONObject();
                        jsonBody.put("username", username);
                        jsonBody.put("oldPassword", oldPassword);
                        jsonBody.put("newPassword", newPassword);
                        changePasswordReq(jsonBody);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

            }
        });



    }

    /**
     * This method is a PUT request that changes the username
     *
     * @param jsonBody the JSON body of the request
     */
    private void changeUsernameReq(JSONObject jsonBody) {
        String request = jsonBody.toString();
        StringRequest stringRequest = new StringRequest(
                Request.Method.PUT,
                URL_PUT + "/changeUsername",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Log response for debugging
                        Log.d("Volley Response", response);
                        msgResponse = response;
                        if (msgResponse.contains("message: Username updated successfully")) {
                            // Display response in TextView
                            Toast.makeText(getApplicationContext(), "Username updated", Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(ChangeActivity.this, SettingsActivity.class);
                            startActivity(intent);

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
     * This method is a PUT request that changes the password
     *
     * @param jsonBody the JSON body of the request
     */
    private void changePasswordReq(JSONObject jsonBody) {
        String request = jsonBody.toString();
        StringRequest stringRequest = new StringRequest(
                Request.Method.PUT,
                URL_PUT + "/changePassword",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Log response for debugging
                        Log.d("Volley Response", response);
                        msgResponse = response;
                        if (msgResponse.contains("message: Password updated successfully")) {
                            // Display response in TextView
                            Toast.makeText(getApplicationContext(), "password updated", Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(ChangeActivity.this, SettingsActivity.class);
                            startActivity(intent);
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
}
