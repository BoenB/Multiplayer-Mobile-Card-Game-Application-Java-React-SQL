package com.example.androidexample;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;



import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;


/**
 * This activity is the store activity. You can see how much currency you have
 * as well as buy cards with that same currency you have.
 */
public class StoreActivity extends AppCompatActivity {

    /**
     * Button that takes you back to the main page
     */
    private Button backButton;

    /**
     * amount of currency
     */
    private TextView currencyValue;

    /**
     * id of the person
     */
    private int personId;

    /**
     * URL for the server
     */
    private String serverURL = "http://10.90.73.78:8080/";

    /**
     * Grid Layout for holding store items
     */
    private GridLayout storeGrid;

    /**
     * Hash set storing all the owned cards by the player
     */
    private Set<Integer> ownedCardIds = new HashSet<>();



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store);
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        personId = prefs.getInt("personId", -1);

        //setup UI componenets
        backButton = findViewById(R.id.store_back_btn);
        currencyValue = findViewById(R.id.currencyValue);
        storeGrid = findViewById(R.id.storeGrid);

        //get the cards owned by the user which then calls load store
        //addCurrency();
        getCurrency(personId);
        getOwnedCards();

        /**
         * on click listener for the back button
         */
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StoreActivity.this, MainActivity.class);
                intent.putExtra("option", 1);
                startActivity(intent);
            }
        });
    }

    /**
     * Get Request that gets the cards already owned by the user and adds them to the hash set
     */
    private void getOwnedCards() {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                serverURL + "PersonCards/" + personId,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        ownedCardIds.clear();
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject card = response.getJSONObject(i);
                                int cardId = card.getInt("card_Id");
                                if (!ownedCardIds.contains(cardId)) {
                                    ownedCardIds.add(cardId);
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        getStoreItems();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();

                        ownedCardIds.clear();
                        getStoreItems();
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * POST request that is used to add currency so the player is able to buy cards with
     */
    private void addCurrency() {
        JSONObject body = new JSONObject();
        try {
            body.put("amount", 100);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                serverURL + "Persons/" + personId + "/addBalance",
                body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        Log.d("Volley Response", "Currency added");
                        getCurrency(personId);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * GET request that is used to get all the store items (cards)
     */
    private void getStoreItems() {
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                serverURL + "store/all",
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("Volley Response", response.toString());
                        fillRecyclerView(response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                        Toast.makeText(getApplicationContext(), "failed to load data", Toast.LENGTH_LONG).show();
                    }
                });

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrayRequest);
    }

    /**
     * method to display all the cards in the store
     * @param cards - JSONArray of the cards in the game
     */
    private void fillRecyclerView(JSONArray cards) {
        storeGrid.removeAllViews();

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        float density = getResources().getDisplayMetrics().density;
        int totalSpacing = (int) (16 * density * 4);
        int cellWidth = (screenWidth - totalSpacing) / 3;

        for (int i = 0; i < cards.length(); i++) {
            try {
                JSONObject card = cards.getJSONObject(i);
                int cardId = card.getInt("cardId");
                String pictureUrl = card.optString("pictureUrl", "");
                String cardName = card.optString("name", "");
                int price = card.optInt("price", 0);

                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = cellWidth;
                params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                int marginPx = (int) (8 * density);
                params.setMargins(marginPx, marginPx, marginPx, marginPx);
                cell.setLayoutParams(params);

                ImageView imageView = new ImageView(this);
                LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        (int) (cellWidth * 1.6f)
                );
                imageView.setLayoutParams(imageParams);
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

                String imageName = pictureUrl.substring(0, pictureUrl.indexOf('.')).trim();
                int resId = getResources().getIdentifier(imageName, "drawable", getPackageName());
                if (resId != 0) {
                    imageView.setImageDrawable(ContextCompat.getDrawable(this, resId));
                } else {
                    if (getResources().getIdentifier("placeholder", "drawable", getPackageName()) != 0) {
                        imageView.setImageResource(getResources().getIdentifier("placeholder", "drawable", getPackageName()));
                    } else {
                        imageView.setBackgroundColor(0xFFDDDDDD);
                    }
                }

//                TextView textViewName = new TextView(this);
//                textViewName.setText(cardName);
//                textViewName.setMaxLines(1);
//                textViewName.setEllipsize(android.text.TextUtils.TruncateAt.END);
//                textViewName.setTextColor(Color.WHITE);


                TextView textViewPrice = new TextView(this);
                textViewPrice.setText("Price: " + price);
                textViewPrice.setTextColor(Color.WHITE);

                Button buyBtn = new Button(this);

                if (ownedCardIds.contains(cardId)) {
                    buyBtn.setText("Owned");
                    buyBtn.setEnabled(false);
                } else {
                    buyBtn.setText("Buy");
                    buyBtn.setEnabled(true);
                    buyBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            attemptToBuyCard(personId, cardId, buyBtn);
                        }
                    });
                }

                cell.addView(imageView);
                //cell.addView(textViewName);
                cell.addView(textViewPrice);
                cell.addView(buyBtn);

                storeGrid.addView(cell);

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * GET request that checks to see if you can afford the card or already have it
     * @param personId - id of the person
     * @param cardId - id of the card being attempted to purchase
     * @param buyButton - button that is used to buy card
     */
    private void attemptToBuyCard(int personId, int cardId, Button buyButton) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                serverURL + "store/" + personId + "/canAfford/" + cardId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            boolean canAfford = response.getBoolean("canAfford");
                            if(canAfford) {
                                buyCard(personId, cardId, buyButton);
                            } else {
                                Toast.makeText(getApplicationContext(), "Not enough currency", Toast.LENGTH_LONG).show();
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        Toast.makeText(getApplicationContext(), "Error buying card", Toast.LENGTH_LONG).show();
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * POST request that is used to buy the card from the store. It takes away the currency
     * needed to buy the card and also adds the card to the players cards available to them
     * @param personId - id of the person
     * @param cardId - id of the card
     * @param buyButton - button that is used to buy the card
     */
    private void buyCard(int personId, int cardId, Button buyButton) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                serverURL + "store/" + personId + "/buy/" + cardId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String success = response.getString("message");
                            if(success.equals("success")) {
                                buyButton.setText("Purchased");
                                buyButton.setEnabled(false);
                                Toast.makeText(getApplicationContext(), "Card purchased", Toast.LENGTH_LONG).show();
                                getCurrency(personId);
                            } else {
                                Toast.makeText(getApplicationContext(), "Error buying card", Toast.LENGTH_LONG).show();
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        Toast.makeText(getApplicationContext(), "Error buying card", Toast.LENGTH_LONG).show();
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }


    /**
     * GET request that is used to get the amount of currency that a player had
     * @param userId - id of the user
     */
    private void getCurrency ( int userId){
        JsonObjectRequest stringRequest = new JsonObjectRequest(
                Request.Method.GET,
                serverURL + "Persons/" + userId + "/balance",
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        // Log response for debugging
                        Log.d("Volley Response", response.toString());
                        try {
                            int currency = response.getInt("currency");
                            currencyValue.setText(String.valueOf(currency));
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Error parsing data", Toast.LENGTH_LONG).show();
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





