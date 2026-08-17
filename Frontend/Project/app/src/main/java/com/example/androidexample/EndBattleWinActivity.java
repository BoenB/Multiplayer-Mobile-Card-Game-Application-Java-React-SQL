package com.example.androidexample;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * This is the activity for the end battle win screen and all of its functionality.
 * It unlocks a random card for the user and displays it to them
 * It allows the user to go back to the home screen.
 *
 * @author Casey
 */
public class EndBattleWinActivity extends AppCompatActivity {

    /**
     * This is the text view that displays the card
     */
    TextView cardText;

    /**
     * This is the image view that displays the card
     */
    ImageView cardImage;
    /**
     * This is the button that allows the user to go back to the home screen
     */
    Button backToHomeButton;

    /**
     * ID of the person accessing this page
     */
    int personId;

    /**
     * Username of the person accessing this page
     */
    String username;

    /**
     * Name of the image for the card
     */
    String imageName;

    /**
     * URL for requests for the person cards table in the database
     */
    private static final String URL_PERSON_CARDS_JSON_OBJECT_REQ = "http://10.90.73.78:8080/PersonCards";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_end_battle_win);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        username = prefs.getString("username", "");
        personId = prefs.getInt("personId", -1);

        cardText = findViewById(R.id.card_text);
        cardImage = findViewById(R.id.card_image);
        backToHomeButton = findViewById(R.id.back_to_home_button);
        backToHomeButton.setOnClickListener(v -> {
            Intent intent = new Intent(EndBattleWinActivity.this, MainActivity.class);
            intent.putExtra("something", 0);
            startActivity(intent);
        });

        UnlockRandomCardRequest();
    }

    /**
     * This method unlocks a random card for the user and displays it to them
     */
    private void UnlockRandomCardRequest() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, URL_PERSON_CARDS_JSON_OBJECT_REQ + "/" + personId + "/UnlockRandom", null,
                response -> {
                    Log.d("PostRequest", "Response received: " + response.toString());
                    if(response.toString().contains("success")) {
                        try {
                            JSONObject cardResponse = response.getJSONObject("card");
                            String cardName = cardResponse.getString("name");
                            cardText.setText("You've unlocked " + cardName);
                            imageName = cardResponse.getString("pictureUrl").trim();
                            String noExtension = imageName;
                            if(imageName.contains(".")) {
                                noExtension = imageName.substring(0, imageName.indexOf("."));
                            }
                            Log.d("SetAvailableCard", "Preparing request...");
                            int resId = getResources().getIdentifier(noExtension, "drawable", getPackageName());
                            Log.d("SetAvailableCard", "Resource ID: " + resId);
                            Drawable drawable = ContextCompat.getDrawable(this, resId);
                            Log.d("SetAvailableCard", "Drawable: " + drawable);
                            cardImage.setBackground(drawable);
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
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
