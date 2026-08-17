package com.example.androidexample;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Activity for displaying cards and the battle deck of the user.
 * Allows the user to switch cards from the available cards to the battle deck.
 * @author Casey
 */
public class CardsActivity extends AppCompatActivity {

    /**
     * URL for requests for the cards table in the database
     */
    private static final String URL_CARDS_JSON_OBJECT_REQ = "http://10.90.73.78:8080/Cards"; // define url for backend server

    /**
     * URL for requests for the person cards table in the database
     */
    private static final String URL_PERSON_CARDS_JSON_OBJECT_REQ = "http://10.90.73.78:8080/PersonCards"; // define url for backend server

    /**
     * URL for requests for the battle deck table in the database
     */
    private static final String URL_BATTLE_CARDS_JSON_OBJECT_REQ = "http://10.90.73.78:8080/BattleDeck"; // define url for backend server

    /**
     * URL for requests for the requests table in the database
     */
    private static final String URL_REQUEST_JSON_OBJECT_REQ = "http://10.90.73.78:8080/RoleRequests";

    /**
     * GridLayout for displaying the cards available to the user (unlocked cards)
     */
    private GridLayout cardsAvailableGrid;

    /**
     * GridLayout for displaying the cards in the battle deck of the user
     */
    private GridLayout cardsBattleGrid;

    /**
     * Buttons for displaying the cards available to the user (unlocked cards)
     */
    private Button availableCards[] = new Button[16];

    /**
     * Buttons for displaying the cards in the battle deck of the user
     */
    private Button battleCards[] = new Button[10];

    /**
     * Array of card IDs in the battle deck of the user
     */
    private int battleCardIds[] = new int[10];

    /**
     * Button for returning to the main menu
     */
    private Button backButton;

    /**
     * Button for switching to the admin cards page to create, update, and
     * delete cards from the database
     */
    private Button adminButton;

    /**
     * ID of the user whose cards are being displayed
     */
    private int personId;

    /**
     * Text view for instructing the user to pick a card to switch with in the
     * battle deck
     */
    private TextView selectText;

    /**
     * Boolean indicating whether the user is switching cards in the battle deck
     */
    private boolean switchWith = false;

    /**
     * ID of the card the user is switching with in the battle deck
     */
    private int toSwitchId;

    /**
     * The width of the buttons in the grid
     */
    private int buttonSize;

    /**
     * An array used to tell which spots are filled in the battle deck
     */
    private boolean filledSpot[] = new boolean[10];

    /**
     * Placeholder for the ID of a card
     */
    private int someCardId;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cards);

        adminButton = findViewById(R.id.cards_admin_btn);
        adminButton.setVisibility(View.INVISIBLE);

        Intent passedIntent = getIntent();
        personId = passedIntent.getIntExtra("personId", 0);

        getAdminRequest();

        cardsAvailableGrid = findViewById(R.id.cards_available_grid);  // Creates grid and corresponding ID for XML file

        cardsBattleGrid = findViewById(R.id.cards_battle_grid);  // Creates grid and corresponding ID for XML file

        buttonSize = (int) (60 * getResources().getDisplayMetrics().density); // 50dp in pixels

        for(int i = 0; i < 10; i++) {
            battleCards[i] = new Button(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(i / 5), GridLayout.spec(i % 5));
            params.width = buttonSize;
            params.height = buttonSize * 3 / 2;
            params.setMargins(10, 10, 10, 10);
            battleCards[i].setLayoutParams(params);
            cardsBattleGrid.addView(battleCards[i]);
        }

        buttonSize = (int) (80 * getResources().getDisplayMetrics().density); // 50dp in pixels

        for(int i = 0; i < 16; i++) {
            availableCards[i] = new Button(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(GridLayout.spec(i / 4),
                    GridLayout.spec(i % 4));  // Sets the row and column
            params.width = buttonSize;
            params.height = buttonSize * 3/2;
            params.setMargins(10, 10, 10, 10); // gives space in between
            availableCards[i].setLayoutParams(params); // sets the parameters
            cardsAvailableGrid.addView(availableCards[i]);
        }

        battleCards[0].setId(R.id.cards_battlezero_btn);
        battleCards[9].setId(R.id.cards_battlenine_btn);
        availableCards[0].setId(R.id.cards_availablezero_btn);
        availableCards[9].setId(R.id.cards_availablenine_btn);
        availableCards[10].setId(R.id.cards_availableten_btn);
        availableCards[11].setId(R.id.cards_availableeleven_btn);


        selectText = findViewById(R.id.cards_select_txt);
        selectText.setVisibility(View.INVISIBLE);

        BattleDeckListRequest();

        PersonCardsListRequest();

        backButton = findViewById(R.id.cards_back_btn);
        backButton.setOnClickListener(v -> {
            if(switchWith) {
                switchWith = false;
                selectText.setVisibility(View.INVISIBLE);
                cardsAvailableGrid.setVisibility(View.VISIBLE);
            } else {
                Intent intent = new Intent(CardsActivity.this, MainActivity.class);
                intent.putExtra("personId", personId);
                startActivity(intent); // Closes the activity when the back button is pressed
            }
        });
    }

    /**
     * GET Request to display the card stats for the card with the given ID
     * @param spot the spot in the grid to display the stats in
     * @param id the ID of the card to display the stats for
     */
    private void cardStatsRequestGet(int spot, int id) {
        Log.d("GetRequest", "Preparing request...");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_CARDS_JSON_OBJECT_REQ + "/" + id, null,
                response -> {
                    Log.d("GetRequest", "Response received: " + response.toString());
                    if(response.toString().contains("Card not found")) {
                        availableCards[spot].setText("Card not found"); // Display response
                    } else {
                        showCardStats(response, id, true);
                    }

                },
                error -> {
                    Log.e("GetRequest", "Error response received", error);

                    availableCards[spot].setText("Error: " + (error.getMessage() != null ? error.getMessage() : "Unknown error")); // Handle error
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
     * GET Request to display the card image for the card with the given ID
     * @param spot the spot in the grid to display the image in
     * @param id the ID of the card to display the image for
     * @param isAvailable whether the card is available to be selected
     * @param isEmpty whether the card is empty
     */
    private void cardImageRequestGet(int spot, int id, boolean isAvailable, boolean isEmpty) {
        Log.d("GetRequest", "Preparing request...");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_CARDS_JSON_OBJECT_REQ + "/" + id, null,
                response -> {
                    Log.d("GetRequest", "Response received: " + response.toString());
                    if(response.toString().contains("Card not found")) {
                        availableCards[spot].setText("Card not found"); // Display response
                    } else {
                        JSONObject card = response;
                        String imageName = null;
                        try {
                            imageName = card.getString("pictureUrl");
                            if(isAvailable) {
                                setAvailableCard(spot, card.getInt("cardId"), imageName.trim());
                            } else {
                                setBattleCard(spot, card.getInt("cardId"), imageName.trim(), isEmpty);
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }

                    }

                },
                error -> {
                    Log.e("GetRequest", "Error response received", error);

                    availableCards[spot].setText("Error: " + (error.getMessage() != null ? error.getMessage() : "Unknown error")); // Handle error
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

//    private void BattleCardStatsRequestGet(int spot, int id) {
//        Log.d("GetRequest", "Preparing request...");
//
//        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_BATTLE_CARDS_JSON_OBJECT_REQ + "/" + id, null,
//                response -> {
//                    Log.d("GetRequest", "Response received: " + response.toString());
//                    if(response.toString().contains("Card not found")) {
//                        battleCards[spot].setText("Card not found"); // Display response
//                    } else {
//                        showCardStats(response, id, false);
//                    }
//
//                },
//                error -> {
//                    Log.e("GetRequest", "Error response received", error);
//
//                    battleCards[spot].setText("Error: " + (error.getMessage() != null ? error.getMessage() : "Unknown error")); // Handle error
//                }) {
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                HashMap<String, String> headers = new HashMap<>();
//                headers.put("Content-Type", "application/json"); // Set content type
//                Log.d("GetRequest", "Headers set: " + headers.toString());
//                return headers;
//            }
//        };
//        Log.d("GetRequest", "Sending request...");
//        Volley.newRequestQueue(this).add(request); // Add request to queue
//    }

    /**
     * GET Request to display the cards in the battle deck of the user
     */
    private void BattleDeckListRequest() {
        Log.d("ListRequest", "Preparing request...");

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL_BATTLE_CARDS_JSON_OBJECT_REQ + "/" + personId, null,
                response -> {
                    Log.d("ListRequest", "Response received: " + response.toString());
                    try {
                        // int buttonSize = (int) (80 * getResources().getDisplayMetrics().density);
                        if(response.length() != 0) {
                            for (int i = 0; i < 10; i++) {
                                if(i < response.length()) {
                                    filledSpot[i] = true;
                                    JSONObject card = response.getJSONObject(i);
                                    int cardId = card.getInt("card_Id");
                                    cardImageRequestGet(i, cardId, false, false);
                                } else {
                                    filledSpot[i] = false;
                                    setBattleCard(i, 0, "", true);
                                }
                            }
                        } else {
                            for(int i = 0; i < 10; i++) {
                                BattleDeckAddRequest(personId, someCardId);
                            }
                        }
                    } catch (JSONException e) {
                        Log.e("ListRequest", "JSON parsing error", e);
                    }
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
     * GET Request to display the cards in the person cards table of the user
     */
    private void PersonCardsListRequest() {
        Log.d("ListRequest", "Preparing request...");

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL_PERSON_CARDS_JSON_OBJECT_REQ + "/" + personId, null,
                response -> {
                    Log.d("ListRequest", "Response received: " + response.toString());
                    try {
                        for(int i = 0; i < response.length(); i++) {
                            Log.d("ListRequest", "Response received: " + response.toString());
                            JSONObject card = response.getJSONObject(i);
                            cardImageRequestGet(i, card.getInt("card_Id"), true, false);
                        }
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    if(response.length() == 0) {
                        UnlockRandomCardRequest();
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

    /**
     * POST Request to unlock a random card from the cards table
     */
    private void UnlockRandomCardRequest() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, URL_PERSON_CARDS_JSON_OBJECT_REQ + "/" + personId + "/UnlockRandom", null,
                response -> {
                    Log.d("PostRequest", "Response received: " + response.toString());
                    if(response.toString().contains("success")) {
                        try {
                            someCardId = response.getJSONObject("card").getInt("cardId");
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        PersonCardsListRequest();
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

//    private void BattleDeckAddRequest(int userId, int cardId) {
//        Log.d("PutRequest", "Preparing request...");
//        Log.d("POST", "http://10.90.73.78:8080/BattleDeck/" + userId + "/" + cardId + "/Add");
//        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, URL_BATTLE_CARDS_JSON_OBJECT_REQ + "/" + userId + "/" + cardId + "/Add", null,
//                response -> {
//                    Log.d("PutRequest", "Response received: " + response.toString());
//                },
//                error -> {
//                    Log.e("PutRequest", "Error response received", error);
//
//                }) {
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                HashMap<String, String> headers = new HashMap<>();
//                headers.put("Content-Type", "application/json"); // Set content type
//                Log.d("GetRequest", "Headers set: " + headers.toString());
//                return headers;
//            }
//        };
//        Log.d("GetRequest", "Sending request...");
//        Volley.newRequestQueue(this).add(request); // Add request to queue
//    }

    /**
     * POST Request to add a card to the battle deck of the user
     * @param userId the ID of the user whose battle deck is being modified
     * @param cardId the ID of the card to add to the battle deck
     */
    private void BattleDeckAddRequest(int userId, int cardId) {
        Log.d("PutRequest", "Preparing request...");
        StringRequest request = new StringRequest(Request.Method.POST, URL_BATTLE_CARDS_JSON_OBJECT_REQ + "/" + userId + "/" + cardId + "/Add",
                response -> {
                    Log.d("PutRequest", "Response received: " + response);
                    BattleDeckListRequest();
                }, error -> {
                    Log.e("PutRequest", "Error response received", error);
                }
        ) {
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
     * POST Request to switch a card in the battle deck of the user
     * @param spot the spot in the battle deck to switch
     * @param imageName the name of the card to switch to
     * @param id the ID of the card to switch from
     * @param isEmpty whether the card is empty
     */
    private void BattleDeckSwitchRequest(int spot, String imageName, int id, boolean isEmpty) {
        Log.d("PutRequest", "Preparing request...");
        Log.d("POST", "ToSwitch: " + id + " ToSwitchTo: " + toSwitchId);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, URL_BATTLE_CARDS_JSON_OBJECT_REQ + "/" + personId + "/" + "switch" + "/" + id + "/" + toSwitchId, null,
                response -> {
                    Log.d("PutRequest", "Response received: " + response.toString());
                    setBattleCard(spot, toSwitchId, imageName, false);
                    BattleDeckListRequest();
                    // cardsBattleGrid.addView(battleCards[spot]);
                },
                error -> {
                    Log.e("PutRequest", "Error response received", error);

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
     * Sets the card in the battle deck of the user
     * @param spot the spot in the grid to set the card in
     * @param id the ID of the card to set
     * @param imageName the name of the image of the card to set
     * @param isEmpty whether the card is empty
     */
    private void setBattleCard(int spot, int id, String imageName, boolean isEmpty) {
        battleCardIds[spot] = id;
        if(!isEmpty) {
            String noExtension = imageName;
            if (imageName.contains(".")) {
                noExtension = imageName.substring(0, imageName.indexOf("."));
            }
            int resId = getResources().getIdentifier(noExtension, "drawable", getPackageName());
            Drawable drawable = ContextCompat.getDrawable(this, resId);
            battleCards[spot].setBackground(drawable);
        }
        battleCards[spot].setOnClickListener(v -> {
            if(switchWith == false) {
                if(isEmpty == false) {
//                    JSONObject requestBody = new JSONObject();
//                    Log.d("GetRequest", "Request body: " + requestBody.toString());
//                    BattleCardStatsRequestGet(spot, id);
                }
            } else {
                switchWith = false;
                if (!filledSpot[spot]) {
                    filledSpot[spot] = true;
                    BattleDeckAddRequest(personId, toSwitchId);
                } else {
                    BattleDeckSwitchRequest(spot, imageName, battleCardIds[spot], false);
                }
                selectText.setVisibility(View.INVISIBLE);
                cardsAvailableGrid.setVisibility(View.VISIBLE);
            }
        });
    }

    /**
     * Sets the card in the available cards grid of the user
     * @param spot the spot in the grid to set the card in
     * @param id the ID of the card to set
     * @param imageName the name of the image of the card to set
     */
    private void setAvailableCard(int spot, int id, String imageName) {
        String noExtension = imageName;
        if(imageName.contains(".")) {
            noExtension = imageName.substring(0, imageName.indexOf("."));
        }
        Log.d("SetAvailableCard", "Preparing request...");
        int resId = getResources().getIdentifier(noExtension, "drawable", getPackageName());
        Log.d("SetAvailableCard", "Resource ID: " + resId);
        Drawable drawable = ContextCompat.getDrawable(this, resId);
        Log.d("SetAvailableCard", "Drawable: " + drawable);
        availableCards[spot].setBackground(drawable);
        availableCards[spot].setOnClickListener(v -> {
            JSONObject requestBody = new JSONObject();
            Log.d("GetRequest", "Request body: " + requestBody.toString());
            cardStatsRequestGet(spot, id);
        });
    }

    /**
     * Displays the stats of the selected card
     * @param response the response from the GET request
     * @param id the ID of the card to display the stats for
     * @param isAvailable whether the card is in the available cards or the battle deck
     */
    private void showCardStats(JSONObject response, int id, boolean isAvailable) {
        try {
            String name = response.getString("name");
            int attack = response.getInt("attack");
            int defense = response.getInt("defense");
            int health = response.getInt("health");
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle(name);
            builder.setMessage("Attack: " + attack + "\nDefense: " + defense + "\nHealth: " + health);
            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
            if(isAvailable) {
                builder.setNeutralButton("Switch to Battle Deck", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        cardsAvailableGrid.setVisibility(View.INVISIBLE);
                        selectText.setVisibility(View.VISIBLE);
                        switchWith = true;
                        toSwitchId = id;
                    }
                });
            }
            AlertDialog dialog = builder.create();
            dialog.show();

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * GET Request to determine whether the user has admin access
     */
    private void getAdminRequest() {
        Log.d("GetRequest", "Preparing request...");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_REQUEST_JSON_OBJECT_REQ + "/" + personId + "/roles", null,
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
     * Displays the admin Button
     */
    private void setAdminButton() {
        adminButton.setVisibility(View.VISIBLE);
        adminButton.setText("Admin");
        adminButton.setOnClickListener(v -> {
            Intent intent = new Intent(CardsActivity.this, AdminCardsActivity.class);
            intent.putExtra("personId", personId);
            startActivity(intent);
        });
    }
}
