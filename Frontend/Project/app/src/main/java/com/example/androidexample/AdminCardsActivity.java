package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Activity for manipulating the cards with admin access allowing for
 * full CRUD operations and other features
 * @author Casey
 */
public class AdminCardsActivity extends AppCompatActivity {

    /**
     * Button to show the add card dialog alert
     */
    private Button addCardButton;

    /**
     * Button to show the delete card dialog alert
     */
    private Button deleteCardButton;

    /**
     * Button to show the update card dialog alert
     */
    private Button updateCardButton;

    /**
     * Button to return to the main menu
     */
    private Button backButton;

    /**
     * Button to unlock all cards in the database
     */
    private Button unlockAllButton;

    /**
     * Button to display the ID of the last card added
     */
    private Button cardIdButton;

    /**
     * ID of the user whose cards are being displayed
     */
    private int personId;

    private static final String URL_JSON_OBJECT_REQ = "http://10.90.73.78:8080/Cards"; // define url for backend server
    private static final String URL_Person_JSON_OBJECT_REQ = "http://10.90.73.78:8080/PersonCards";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_cards);

        Intent passedIntent = getIntent();
        personId = passedIntent.getIntExtra("personId", 0);

        addCardButton = findViewById(R.id.cards_add_btn);
        addCardButton.setOnClickListener(v -> {
            showAddCardPrompt();
        });

        deleteCardButton = findViewById(R.id.cards_delete_btn);
        deleteCardButton.setOnClickListener(v -> {
            showDeleteCardPrompt();
        });
        updateCardButton = findViewById(R.id.cards_update_btn);
        updateCardButton.setOnClickListener(v -> {
            showUpdateCardPrompt();
        });
        backButton = findViewById(R.id.cards_back_btn);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(AdminCardsActivity.this, CardsActivity.class);
            intent.putExtra("personId", personId);
            startActivity(intent); // Closes the activity
        });
        unlockAllButton = findViewById(R.id.cards_unlock_all_btn);
        unlockAllButton.setOnClickListener(v -> {
            UnlockAllRequest();
        });
        cardIdButton = findViewById(R.id.card_id_btn);
        cardIdButton.setOnClickListener(v -> {
            PersonCardsListRequest();
        });
    }

    /**
     * POST Request to unlock all cards in the database
     */
    private void UnlockAllRequest() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, URL_Person_JSON_OBJECT_REQ + "/" + personId + "/UnlockAll", null,
                response -> {
                    Log.d("PostRequest", "Response received: " + response.toString());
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
     * POST Request to add a card to the database
     *
     * @param requestBody the JSON object containing the stats
     */
    private void cardStatsRequestPost(JSONObject requestBody) {
        Log.d("PostRequest", "Preparing request...");
        Log.d("PostRequest", "Request body: " + requestBody.toString());


        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, URL_JSON_OBJECT_REQ, requestBody,
                response -> {
                    Log.d("PostRequest", "Response received: " + response.toString());
                    if(response.toString().contains("success")) {
                        Toast.makeText(getApplicationContext(), "Card Added", Toast.LENGTH_LONG).show();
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
     * PUT Request to update a card in the database
     *
     * @param requestBody the JSON object containing the updated stats
     * @param id the ID of the card to update
     */
    private void cardStatsRequestUpdate(JSONObject requestBody, int id) {
        Log.d("PutRequest", "Preparing request...");
        Log.d("PutRequest", "URL: " + URL_JSON_OBJECT_REQ + "/" + id);


        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, URL_JSON_OBJECT_REQ + "/" + id, requestBody,
                response -> {
                    Log.d("PutRequest", "Response received: " + response.toString());
                    if(response.toString().contains("success")) {
                        Toast.makeText(getApplicationContext(), "Card Updated", Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    Log.e("PutRequest", "Error response received", error);
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json"); // Set content type
                Log.d("PutRequest", "Headers set: " + headers.toString());
                return headers;
            }
        };
        Log.d("PutRequest", "Sending request...");
        Volley.newRequestQueue(this).add(request); // Add request to queue
    }

    /**
     * DELETE Request to delete a card from the database
     *
     * @param id the ID of the card to delete
     */
    private void cardStatsRequestDelete(int id) {
        Log.d("DelRequest", "Preparing request...");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, URL_JSON_OBJECT_REQ + "/" + id, null,
                response -> {
                    Log.d("DelRequest", "Response received: " + response.toString());
                    if(response.toString().contains("success")) {
                        Toast.makeText(getApplicationContext(), "Card Deleted", Toast.LENGTH_LONG).show();
                    }

                },
                error -> {
                    Log.e("DelRequest", "Error response received", error);
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json"); // Set content type
                Log.d("DelRequest", "Headers set: " + headers.toString());
                return headers;
            }
        };
        Log.d("DelRequest", "Sending request...");
        Volley.newRequestQueue(this).add(request); // Add request to queue
    }

    /**
     * Shows a dialog to prompt the user to enter stats and make a post request
     */
    private void showAddCardPrompt() {
        // Create an EditText view for input
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText inputName = new EditText(this);
        inputName.setHint("Name");

        final EditText inputAttack = new EditText(this);
        inputAttack.setHint("Attack");

        final EditText inputDefense = new EditText(this);
        inputDefense.setHint("Defense");

        final EditText inputHealth = new EditText(this);
        inputHealth.setHint("Health");

        final EditText cardImage = new EditText(this);
        cardImage.setHint("Card Image");

        final EditText characterImage = new EditText(this);
        characterImage.setHint("Character Image");

        inputName.setId(R.id.card_name);
        inputAttack.setId(R.id.card_attack);
        inputDefense.setId(R.id.card_defense);
        inputHealth.setId(R.id.card_health);
        cardImage.setId(R.id.card_image);
        characterImage.setId(R.id.character_image);
        // Add them all to the layout
        layout.addView(inputName);
        layout.addView(inputAttack);
        layout.addView(inputDefense);
        layout.addView(inputHealth);
        layout.addView(cardImage);
        layout.addView(characterImage);

        JSONObject requestBody = new JSONObject();


        // Build the dialog
        new AlertDialog.Builder(this)
                .setTitle("Enter Card Info")
                .setView(layout)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            requestBody.put("name", inputName.getText().toString());
                            requestBody.put("attack", Integer.parseInt(inputAttack.getText().toString()));
                            requestBody.put("defense", Integer.parseInt(inputDefense.getText().toString()));
                            requestBody.put("health", Integer.parseInt(inputHealth.getText().toString()));
                            requestBody.put("pictureUrl", cardImage.getText().toString());
                            requestBody.put("battlePictureUrl", characterImage.getText().toString());
                            Log.d("PostRequest", "Request body: " + requestBody.toString());
                            cardStatsRequestPost(requestBody);
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }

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
     * Shows a dialog to prompt the user to enter an ID and stats and make an update request
     */
    private void showUpdateCardPrompt() {
        // Create an EditText view for input
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        // Create all EditTexts
        final EditText inputId = new EditText(this);
        inputId.setHint("ID");

        final EditText inputName = new EditText(this);
        inputName.setHint("Name");

        final EditText inputAttack = new EditText(this);
        inputAttack.setHint("Attack");

        final EditText inputDefense = new EditText(this);
        inputDefense.setHint("Defense");

        final EditText inputHealth = new EditText(this);
        inputHealth.setHint("Health");

        final EditText cardImage = new EditText(this);
        cardImage.setHint("Card Image");

        final EditText characterImage = new EditText(this);
        characterImage.setHint("Character Image");

        // Set the IDs
        inputId.setId(R.id.card_id);
        inputName.setId(R.id.card_name);
        inputAttack.setId(R.id.card_attack);
        inputDefense.setId(R.id.card_defense);
        inputHealth.setId(R.id.card_health);
        cardImage.setId(R.id.card_image);
        characterImage.setId(R.id.character_image);
        // Add them all to the layout
        layout.addView(inputId);
        layout.addView(inputName);
        layout.addView(inputAttack);
        layout.addView(inputDefense);
        layout.addView(inputHealth);
        layout.addView(cardImage);
        layout.addView(characterImage);

        JSONObject requestBody = new JSONObject();


        // Build the dialog
        new AlertDialog.Builder(this)
                .setTitle("Enter Card Info")
                .setView(layout)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            int id = Integer.parseInt(inputId.getText().toString());
                            requestBody.put("name", inputName.getText().toString());
                            requestBody.put("attack", Integer.parseInt(inputAttack.getText().toString()));
                            requestBody.put("defense", Integer.parseInt(inputDefense.getText().toString()));
                            requestBody.put("health", Integer.parseInt(inputHealth.getText().toString()));
                            requestBody.put("pictureUrl", cardImage.getText().toString());
                            requestBody.put("battlePictureUrl", characterImage.getText().toString());
                            Log.d("UpdateRequest", "Request body: " + requestBody.toString());
                            cardStatsRequestUpdate(requestBody, id);
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }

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
     * Shows a dialog to prompt the user to enter an ID and make a delete request
     */
    private void showDeleteCardPrompt() {
        // Create an EditText view for input
        final EditText input = new EditText(this);

        input.setId(R.id.card_id);
        JSONObject requestBody = new JSONObject();


        // Build the dialog
        new AlertDialog.Builder(this)
                .setTitle("Enter Card ID")
                .setMessage("ID:")
                .setView(input)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        int id = Integer.parseInt(input.getText().toString());
                        cardStatsRequestDelete(id);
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
     * GET Request to display the cards in the person cards table of the user and
     * set a TextView to the ID of the last card added
     */
    private void PersonCardsListRequest() {
        Log.d("ListRequest", "Preparing request...");

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL_Person_JSON_OBJECT_REQ + "/" + personId, null,
                response -> {
                    Log.d("ListRequest", "Response received: " + response.toString());
                    if(response.length() != 0) {
                        TextView textId = findViewById(R.id.card_id_id);
                        try {
                            textId.setText(String.valueOf(response.getJSONObject(response.length() - 1).getInt("card_Id")));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                },
                error -> {
                    Log.e("ListRequest", "Error response received", error);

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
