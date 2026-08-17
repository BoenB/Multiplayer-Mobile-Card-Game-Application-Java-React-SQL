package com.example.androidexample;

import android.animation.ObjectAnimator;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;

import android.graphics.Color;
import android.graphics.Typeface;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;

import android.util.Log;

import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

/**
 * This is the activity for the battle screen and all of its functionality.
 *
 * There are two teams of two players and the battle is made up of multiple rounds, the first team to win four rounds
 * wins the battle. After the battle both teams user stats will be updated
 * based on their performance.
 *
 * Each round consists of two phases, placing and battling.
 *
 * During the placing phase, each player will choose a card from their battle
 * deck and pick a spot on their respective side of the field to place it,
 * once this is completed they will be able to toggle the ready button to
 * change their status to ready. Once every player is ready, the battling
 * phase will begin.
 *
 * During the battling phase, the characters that were placed on the field
 * move towards a character on the opposing team. Once the characters have
 * reached each other, they will attack each other, causing each character's
 * health to decrement until one character' health reaches zero. The character
 * with health remaining will then move towards any character's left on the
 * battlefield and attack them until only one team's characters remain. The
 * team with remaining characters wins the round.
 *
 * @author Casey
 */
public class BattleActivity extends AppCompatActivity {

    /**
     * This contains all of the elements of the battlefield
     */
    private FrameLayout battlefieldFrame;

    /**
     * This contains all of the buttons of the battlefield
     */
    private GridLayout battlefieldGrid;

    /**
     * This is the array of Buttons that represent the battlefield
     */
    private View battlefield[] = new View[160];

    /**
     * This array keeps track of where characters are placed
     */
    private boolean placed[] = new boolean[160];

    /**
     * This array keeps track of which character was placed by each user
     */
    private ImageView placedCharacters[] = new ImageView[4];

    /**
     * This is a placeholder for an ImageView
     */
    private ImageView currentImage;

    /**
     * This is the button that allows the user to forfeit the game
     */
    private Button forfeitButton;

    /**
     * This is the state the user is in, true if they have selected a card to place
     */
    private boolean placing = false;

    /**
     * This is the state the user is in, true if the round has started
     */
    private boolean battling = false;

    /**
     * This is the grid that contains the deck of cards
     */
    private GridLayout battleDeckGrid;

    /**
     * This is the array of buttons that represent the deck of cards
     */
    private Button battleDeck[] = new Button[5];

    /**
     * This is the array of card ids that represent the deck of cards
     */
    private int battleDeckIds[] = new int[5];

    /**
     * This is the text that tells the user where they can place their card
     */
    private TextView placingText;

    /**
     * This is the button that allows the user to cancel their placement
     */
    private Button cancelButton;

    /**
     * This is a placeholder for the current spot they are placing their card
     */
    private int placingSpot;

    /**
     * This is the text that appears on the screen during round start and round over
     */
    private TextView battleText;

    /**
     * This is the progress bar below the battlefield
     */
    private ProgressBar bottomWinBar;

    /**
     * This is the progress bar above the battlefield
     */
    private ProgressBar topWinBar;

    /**
     * This is the current round the game is in starting at round 1
     */
    private int roundNumber = 1;

    /**
     * This is the key that is used to identify the battle websocket
     */
    private String battleKey;

    /**
     * This is the size of the width of each card in the deck
     */
    private int deckButtonSize;

    /**
     * This is the side length of the squares on the battlefield
     */
    private int fieldButtonSize;

    /**
     * This is the url for the cards json object
     */
    private static final String URL_CARDS_JSON_OBJECT_REQ = "http://10.90.73.78:8080/Cards"; // define url for backend server

    /**
     * This is the url for the user stats json object
     */
    private static final String URL_STAT = "http://10.90.73.78:8080/PersonStat";

    /**
     * This is the button that allows the user to ready up
     */
    private Button readyButton;

    /**
     * This is a place holder for the users level
     */
    int level;

    /**
     * This is a place holder for the users games played
     */
    int gamesPlayed;

    /**
     * This is a place holder for the users games won
     */
    int gamesWon;

    /**
     * This is the users id
     */
    private int personId;

    /**
     * This is users character number and it decides what team they are on
     * 0 and 2 are on bottom and 1 and 3 are on top
     */
    private int personNumber;

    /**
     * This is the state of the user's placement
     */
    private boolean alreadyPlaced = false;

    /**
     * This is a placeholder for the number of people
     */
    private int numberOfPeople = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_battle);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        personId = prefs.getInt("personId", -1);

        deckButtonSize = (int) (64 * getResources().getDisplayMetrics().density); // 64dp in pixels
        fieldButtonSize = (int) (40 * getResources().getDisplayMetrics().density); // 40dp in pixels
        Log.d("onCreate", "fieldButtonSize: " + fieldButtonSize);
        Log.d("onCreate", "deckButtonSize: " + deckButtonSize);

        if(getIntent().hasExtra("battleKey")) {
            battleKey = getIntent().getStringExtra("battleKey");
        }
        battlefieldFrame = findViewById(R.id.battle_frame);
        battlefieldGrid = findViewById(R.id.battlefield);
        battlefieldGrid.setColumnCount(10);
        battlefieldGrid.setRowCount(16);
        forfeitButton = findViewById(R.id.battle_forfeit_btn);
        cancelButton = findViewById(R.id.battle_cancel_btn);
        readyButton = findViewById(R.id.readyButton);
        battleDeckGrid = findViewById(R.id.battledeck);
        placingText = findViewById(R.id.placing_text);
        battleText = findViewById(R.id.battle_text);
        bottomWinBar = findViewById(R.id.own_win_bar);
        topWinBar = findViewById(R.id.opponent_win_bar);

        battleText.setVisibility(View.INVISIBLE);
        placingText.setVisibility(View.INVISIBLE);
        cancelButton.setVisibility(View.INVISIBLE);

        forfeitButton.setOnClickListener(v -> {
            Intent intent = new Intent("SendForfeitMessage");
            intent.putExtra("type", "forfeit");
            intent.putExtra("key", battleKey);
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
            forfeitButton.setBackgroundColor(Color.GREEN);
        });

        cancelButton.setOnClickListener(v -> {
            placing = false;
            placingText.setVisibility(View.INVISIBLE);
            cancelButton.setVisibility(View.INVISIBLE);
        });

        readyButton.setOnClickListener(v -> {
            if(alreadyPlaced) {
                Intent intent = new Intent("SendReadyMessage");
                intent.putExtra("type", "ready");
                intent.putExtra("key", battleKey);
                LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
                readyButton.setBackgroundColor(Color.parseColor("#00CC00"));
            }
        });



        // Creates the battlefield
        for(int i = 0; i < 160; i++) {
            battlefield[i] = new View(this);
            int row = i / 10;
            int col = i % 10;
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(GridLayout.spec(row),
                    GridLayout.spec(col));  // Sets the row and column of the dot
            params.width = fieldButtonSize;
            params.height = fieldButtonSize;
            battlefield[i].setLayoutParams(params); // sets the parameters
            int spot = i;
            battlefield[i].setOnClickListener(v -> {
                if(!battling) {
                    if(placing && !placed[spot]) {
                        if(((personNumber == 0 || personNumber == 2) && (spot >= 80) || (personNumber == 1 || personNumber == 3) && (spot < 80))) {
                            Intent intent = new Intent("SendPlacementMessage");
                            intent.putExtra("type", "placement");
                            intent.putExtra("key", battleKey);
                            intent.putExtra("xcoord", (double)col);
                            intent.putExtra("ycoord", (double)row);
                            intent.putExtra("cardId", battleDeckIds[placingSpot]);
                            intent.putExtra("placingSpot", placingSpot);
                            intent.putExtra("fieldSpot", spot);
                            alreadyPlaced = true;
                            placedCharacters[personNumber] = currentImage;
                            intent.putExtra("characterId", personNumber);
                            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
                            Log.d("onCreate", "Placement sent");
                            // placeCard(spot, battleDeckIds[placingSpot]);
                            placed[spot] = true;
                            placing = false;
                            placingText.setVisibility(View.INVISIBLE);
                            cancelButton.setVisibility(View.INVISIBLE);
                        }
                    }
                }

            });
            battlefieldGrid.addView(battlefield[i]);
        }
        battlefieldGrid.invalidate();
        battlefieldGrid.requestLayout();

        // Create the deck of cards
        for(int i = 0; i < 5; i++) {
            battleDeck[i] = new Button(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(GridLayout.spec(i / 5),
                    GridLayout.spec(i % 5));  // Sets the row and column of the dot
            params.width = deckButtonSize;
            params.height = deckButtonSize * 3/2;
            params.setGravity(Gravity.TOP | Gravity.START);
            params.setMargins(0,0,0,0);
            battleDeck[i].setLayoutParams(params); // sets the parameters
            int tempSpot = i;
            battleDeck[i].setOnClickListener(v -> {
                if(!alreadyPlaced) {
                    if(personNumber == 0 || personNumber == 2) {
                        placingText.setText("Choose a square on the bottom half of the grid");
                    } else {
                        placingText.setText("Choose a square on the top half of the grid");
                    }
                    placingSpot = tempSpot;
                    placing = true;
                    setCurrentImage(battleDeckIds[tempSpot]);
                    placingText.setVisibility(View.VISIBLE);
                    cancelButton.setVisibility(View.VISIBLE);
                    forfeitButton.setVisibility(View.INVISIBLE);
                    readyButton.setVisibility(View.INVISIBLE);
                }
            });
            battleDeckGrid.addView(battleDeck[i]);
        }
    }

    /**
     * This method starts the round by putting the battle text on the screen
     * and processing the next message in each of the character's queues
     * @param characterId the id of the character used for the queue
     */
    private void startRound(int characterId) {
        battling = true;
        battleText.setVisibility(View.VISIBLE);
        battleText.setText("Round " + roundNumber);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            battleText.setText("Mayhem!");

            // After 2 more seconds, hide the text
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                battleText.setVisibility(View.INVISIBLE);
                Log.d("placedCharacters", "Placed characters: " + placedCharacters.toString());
                for(int i = 0; i < 4; i++) {
                    placedCharacters[i].setVisibility(View.VISIBLE);
                }
                Log.d("Process", "startRound");
                Intent intent = new Intent("ProcessNextMessage");
                intent.putExtra("characterId", characterId);
                LocalBroadcastManager.getInstance(this).sendBroadcast(intent);

            }, 2000);
        }, 3000);
    }

    /**
     * This method ends the round by putting the battle text on the screen
     * and incrementing the progress bar of the winning team
     * @param winner true if the winner is the user, false otherwise
     * @param characterId the id of the character used for the queue
     */
    private void endRound(boolean winner, int characterId) {
        battleText.setVisibility(View.VISIBLE);
        numberOfPeople = 0;
        if(winner) {
            battleText.setText("Won Round " + roundNumber);
            if(personNumber == 0 || personNumber == 2) {
                incrementWinBar(bottomWinBar);
            } else {
                incrementWinBar(topWinBar);
            }
        } else {
            battleText.setText("Lost Round " + roundNumber);
            if (personNumber == 0 || personNumber == 2) {
                incrementWinBar(topWinBar);
            } else {
                incrementWinBar(bottomWinBar);
            }
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            battleText.setVisibility(View.INVISIBLE);
            readyButton.setBackgroundColor(Color.parseColor("#D4A300"));
            for(int i = 0; i < 160; i++) {
                placed[i] = false;
            }
            roundNumber++;
            battling = false;
            removeAllCharacters();
            alreadyPlaced = false;
            Log.d("Process", "endRound");
            Intent intent = new Intent("ProcessNextMessage");
            intent.putExtra("characterId", characterId);
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
        }, 3000);
    }

    /**
     * This method ends the game by putting the battle text on the screen
     * and updating the user stats before returning the user to the main page
     * @param winner true if the winner is the user, false otherwise
     * @param reason the reason for the game ending (forfeit or round number)
     */
    private void endGame(boolean winner, String reason) {
        battleText.setVisibility(View.VISIBLE);
        getUserStats(personId, winner);
        battling = false;
        Intent serviceIntent = new Intent(this, WebSocketService.class);
        serviceIntent.setAction("DISCONNECT");
        serviceIntent.putExtra("key", battleKey);
        startService(serviceIntent);
        if(winner) {
            Intent intent = new Intent(BattleActivity.this, EndBattleWinActivity.class);
            startActivity(intent);
        } else {
            Intent intent = new Intent(BattleActivity.this, EndBattleLossActivity.class);
            startActivity(intent);
        }
    }

    /**
     * Fills the next quarter of the progress bar
     * @param bar the progress bar to fill
     */
    private void incrementWinBar(ProgressBar bar) {
        int currentProgress = bar.getProgress();
        int newProgress = Math.min(100, currentProgress + 25);

        ObjectAnimator animation = ObjectAnimator.ofInt(bar, "progress", currentProgress, newProgress);
        animation.setDuration(500);
        animation.setInterpolator(new DecelerateInterpolator());
        animation.start();
    }

    /**
     * This method places a card on the battlefield
     * @param spot the index of the button on the battlefield
     * @param cardId the id of the card that is being placed
     * @param characterId the id of the character that needs to be created
     */
    private void placeCard(int spot, int cardId, int characterId) {
        int xcoord = getXCoord(spot);
        int ycoord = getYCoord(spot);
        getCharacterImage(cardId, xcoord, ycoord, characterId);
    }

    /**
     * This method moves a character on the battlefield to the given x and
     * y coordinates with the given time using animations
     * @param xcoord the x coordinate of the destination
     * @param ycoord the y coordinate of the destination
     * @param time the time it takes to move the character
     * @param character the character to move
     * @param characterId the id of the character to move
     */
    private void moveCharacter(double xcoord, double ycoord, double time, ImageView character, int characterId) {
        Log.d("" + characterId, "moveCharacter called for " + time);
        float targetX = (float) xcoord * fieldButtonSize;
        float targetY = (float) ycoord * fieldButtonSize;

        character.animate().x(targetX).y(targetY).setDuration((int)time).withEndAction(() -> {
            Log.d("Process", "moveCharacter");
            Intent intent = new Intent("ProcessNextMessage");
            intent.putExtra("characterId", characterId);
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
        }).start();
    }

    /**
     * This method attacks a character with the given damage for the given time,
     * displaying the amount of health they are losing every second using a
     * CountDownTimer
     * @param damage the amount of damage the character is losing per second
     * @param time the time the character is taking damage for
     * @param character the character to attack
     * @param characterId the id of the character to attack
     */
    private void attackCharacter(int damage, int time, ImageView character, int characterId) {
        Log.d("" + characterId, "attackCharacter called");
        new CountDownTimer(time, 1000) {
            public void onTick(long millisUntilFinished) {
                TextView damageText = new TextView(BattleActivity.this);
                damageText.setText("-" + damage);
                Log.d("Coordinates", "x: " + character.getX() + " y: " + character.getY());
                damageText.setX(character.getX());
                if(characterId == 0 || characterId == 2) {
                    damageText.setY(character.getY() + (3 * fieldButtonSize / 2));
                } else {
                    damageText.setY(character.getY() - fieldButtonSize / 2);
                }
                damageText.setTextColor(Color.WHITE);
                damageText.setTextSize(18);
                damageText.setTypeface(null, Typeface.BOLD);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT
                );
                battlefieldFrame.addView(damageText, params);
                damageText.animate().alpha(0).setDuration(1000).withEndAction(
                        () -> battlefieldFrame.removeView(damageText)
                ).start();
            }

            public void onFinish() {
                waitForAll(characterId);
//                Log.d("Process", "attackCharacter");
//                Intent intent = new Intent("ProcessNextMessage");
//                intent.putExtra("characterId", characterId);
//                LocalBroadcastManager.getInstance(BattleActivity.this).sendBroadcast(intent);
            }
        }.start();
    }

    /**
     * This method waits for all of the characters to finish attacking before moving on
     * @param characterId the id of the character that is done attacking
     */
    void waitForAll(int characterId) {
        Log.d("WaitFor: " + characterId, "waitForAll called" + numberOfPeople);
        numberOfPeople++;
        if(numberOfPeople == 4) {
            numberOfPeople = 2;
            for(int i = 0; i < 4; i++) {
                Log.d("Process", "attackCharacter");
                Intent intent = new Intent("ProcessNextMessage");
                intent.putExtra("characterId", i);
                LocalBroadcastManager.getInstance(BattleActivity.this).sendBroadcast(intent);
            }
        }
    }

    /**
     * This method gets the x coordinate of a spot on the battlefield
     * @param spot the index of the button on the battlefield
     * @return the x coordinate of the button
     */
    private int getXCoord(int spot) {
        return (fieldButtonSize * (spot % 10));
    }

    /**
     * This method gets the y coordinate of a spot on the battlefield
     * @param spot the index of the button on the battlefield
     * @return the y coordinate of the button
     */
    private int getYCoord(int spot) {
        return (fieldButtonSize * (spot / 10));
    }

    /**
     * This method removes all of the characters from the battlefield
     */
    private void removeAllCharacters() {
        for(int i = 0; i < 4; i++) {
            battlefieldFrame.removeView(placedCharacters[i]);
        }
    }

    /**
     * This method removes a character from the battlefield
     * @param num the player number of the character to remove
     */
    private void removeCharacter(int num) {
        Log.d("" + num, "removeCharacter called");
        placedCharacters[num].setVisibility(View.INVISIBLE);
        battlefieldFrame.removeView(placedCharacters[num]);
        Log.d("Process", "removeCharacter");
        Intent intent = new Intent("ProcessNextMessage");
        intent.putExtra("characterId", num);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }





    // Step 4: Register it (you already have this)
    @Override
    protected void onStart() {
        Log.d("Broadcast", "onStart");
        super.onStart();
        LocalBroadcastManager.getInstance(this).registerReceiver(nextCardMessageReceiver, new IntentFilter("ReceiveNextCardMessage"));
        LocalBroadcastManager.getInstance(this).registerReceiver(forfeitLossMessageReceiver, new IntentFilter("ReceiveForfeitLossMessage"));
        LocalBroadcastManager.getInstance(this).registerReceiver(forfeitWinMessageReceiver, new IntentFilter("ReceiveForfeitWinMessage"));
        LocalBroadcastManager.getInstance(this).registerReceiver(DirectionMessageReceiver, new IntentFilter("ReceiveDirectionMessage"));
        LocalBroadcastManager.getInstance(this).registerReceiver(AttackMessageReceiver, new IntentFilter("ReceiveAttackMessage"));
        LocalBroadcastManager.getInstance(this).registerReceiver(RoundLossMessageReceiver, new IntentFilter("ReceiveRoundLossMessage"));
        LocalBroadcastManager.getInstance(this).registerReceiver(RoundWinMessageReceiver, new IntentFilter("ReceiveRoundWinMessage"));
        LocalBroadcastManager.getInstance(this).registerReceiver(RoundStartMessageReceiver, new IntentFilter("ReceiveRoundStartMessage"));
        LocalBroadcastManager.getInstance(this).registerReceiver(GameWonMessageReceiver, new IntentFilter("ReceiveGameWonMessage"));
        LocalBroadcastManager.getInstance(this).registerReceiver(GameLostMessageReceiver, new IntentFilter("ReceiveGameLostMessage"));
        LocalBroadcastManager.getInstance(this).registerReceiver(CharacterDiedMessageReceiver, new IntentFilter("ReceiveCharacterDiedMessage"));
        LocalBroadcastManager.getInstance(this).registerReceiver(PlayerNumberMessageReceiver, new IntentFilter("ReceivePlayerNumberMessage"));
        LocalBroadcastManager.getInstance(this).registerReceiver(placeCardMessageReceiver, new IntentFilter("ReceivePlaceCardMessage"));
    }

    // Step 5: Unregister it when done
    @Override
    protected void onStop() {
        super.onStop();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(nextCardMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(forfeitLossMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(forfeitWinMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(DirectionMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(AttackMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(RoundLossMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(RoundWinMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(RoundStartMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(GameWonMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(GameLostMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(CharacterDiedMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(PlayerNumberMessageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(placeCardMessageReceiver);
    }

    /**
     * Broadcast Receiver to receive the next card message from the websocket
     * and call getCardImage with the id of the card
     */
    private final BroadcastReceiver nextCardMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            // Step 2: Check that the action matches (optional)
            if ("ReceiveNextCardMessage".equals(intent.getAction())) {
                // Step 3: Automatically run your code here
                Log.d("Broadcast", "Received message: ReceiveNextCardMessage");
                runOnUiThread(() -> {
                    getCardImage(intent.getIntExtra("cardId", 0), intent.getIntExtra("placingSpot", 0));
                });
            }
        }
    };

    /**
     * Broadcast Receiver to receive the forfeit message from the websocket
     * and call endgame with false as the argument
     */
    private final BroadcastReceiver forfeitLossMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            // Step 2: Check that the action matches (optional)
            if ("ReceiveForfeitLossMessage".equals(intent.getAction())) {
                // Step 3: Automatically run your code here
                Log.d("Broadcast", "Received message: ReceiveForfeitLossMessage");
                runOnUiThread(() -> {
                    endGame(false, "You Forfeited");
                });
            }
        }
    };

    /**
     * Broadcast Receiver to receive the forfeit message from the websocket
     * and call endgame with true as the argument
     */
    private final BroadcastReceiver forfeitWinMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("ReceiveForfeitWinMessage".equals(intent.getAction())) {
                Log.d("Broadcast", "Received message: ReceiveForfeitWinMessage");
                runOnUiThread(() -> {
                    endGame(true, "Opponent Forfeited");
                });
            }
        }
    };

    /**
     * Broadcast Receiver to receive the direction message from the websocket
     * and call moveCharacter with the x and y coordinates
     */
    private final BroadcastReceiver DirectionMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("ReceiveDirectionMessage".equals(intent.getAction())) {
                Log.d("Broadcast", "Received message: ReceiveDirectionMessage");
                runOnUiThread(() -> {
                    ImageView character = placedCharacters[intent.getIntExtra("characterId", 0)];
                    moveCharacter(intent.getDoubleExtra("xcoord", 0), intent.getDoubleExtra("ycoord", 0), intent.getDoubleExtra("time", 0), character, intent.getIntExtra("characterId", 0));
                });
            }
        }
    };

    /**
     * Broadcast Receiver to receive the attack message from the websocket
     * and call attackCharacter with the damage and time taken to attack
     */
    private final BroadcastReceiver AttackMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("ReceiveAttackMessage".equals(intent.getAction())) {
                Log.d("Broadcast", "Received message: ReceiveAttackMessage");
                runOnUiThread(() -> {
                    Log.d("CharacterId", "CharacterId:" + (intent.getIntExtra("characterId", 0)));
                    attackCharacter(intent.getIntExtra("damageTakenPerSecond", 0), intent.getIntExtra("time", 0), placedCharacters[intent.getIntExtra("characterId", 0)], intent.getIntExtra("characterId", 0));
                });
            }
        }
    };

    /**
     * Broadcast Receiver to receive the round loss message from the websocket
     * and call endRound with false as the argument
     */
    private final BroadcastReceiver RoundLossMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("ReceiveRoundLossMessage".equals(intent.getAction())) {
                Log.d("Broadcast", "Received message: ReceiveRoundLossMessage");
                runOnUiThread(() -> {
                    endRound(false, intent.getIntExtra("characterId", 0));
                });
            }
        }
    };

    /**
     * Broadcast Receiver to receive the round win message from the websocket
     * and call endRound with true as the argument
     */
    private final BroadcastReceiver RoundWinMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("ReceiveRoundWinMessage".equals(intent.getAction())) {
                Log.d("Broadcast", "Received message: ReceiveRoundWinMessage");
                runOnUiThread(() -> {
                    endRound(true, intent.getIntExtra("characterId", 0));
                });
            }
        }
    };

    /**
     * Broadcast Receiver to receive the round start message from the websocket
     * and call startRound with the character id
     */
    private final BroadcastReceiver RoundStartMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("ReceiveRoundStartMessage".equals(intent.getAction())) {
                Log.d("Broadcast", "Received message: ReceiveRoundStartMessage");
                runOnUiThread(() -> {
                    startRound(intent.getIntExtra("characterId", 0));
                });
            }
        }
    };

    /**
     * Broadcast Receiver to receive the game won message from the websocket
     * and call endGame with true as the argument
     */
    private final BroadcastReceiver GameWonMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("ReceiveGameWonMessage".equals(intent.getAction())) {
                Log.d("Broadcast", "Received message: ReceiveGameWonMessage");
                runOnUiThread(() -> {
                    roundNumber -= 1;
                    endGame(true, "You Won after Round " + roundNumber);
                });
            }
        }
    };

    /**
     * Broadcast Receiver to receive the game lost message from the websocket
     * and call endGame with false as the argument
     */
    private final BroadcastReceiver GameLostMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("ReceiveGameLostMessage".equals(intent.getAction())) {
                Log.d("Broadcast", "Received message: ReceiveGameLostMessage");
                runOnUiThread(() -> {
                    roundNumber -= 1;
                    endGame(false, "You Lost after Round " + roundNumber);
                });
            }
        }
    };

    /**
     * Broadcast Receiver to receive the character died message from the websocket
     * and call removeCharacter with the character id
     */
    private final BroadcastReceiver CharacterDiedMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("ReceiveCharacterDiedMessage".equals(intent.getAction())) {
                Log.d("Broadcast", "Received message: ReceiveCharacterDiedMessage");
                runOnUiThread(() -> {
                    removeCharacter(intent.getIntExtra("characterId", 0));
                });
            }
        }
    };

    /**
     * Broadcast Receiver to receive the player number message from the websocket
     * and call setPersonNumber with the player number
     */
    private final BroadcastReceiver PlayerNumberMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("ReceivePlayerNumberMessage".equals(intent.getAction())) {
                Log.d("Broadcast", "Received message: ReceivePlayerNumberMessage");
                personNumber = intent.getIntExtra("playerNumber", 0);
            }
        }
    };

    /**
     * Broadcast Receiver to receive the place card message from the websocket
     * and call placeCard with the spot, card id, and character id
     */
    private final BroadcastReceiver placeCardMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("ReceivePlaceCardMessage".equals(intent.getAction())) {
                Log.d("Broadcast", "Received message: ReceivePlacementMessage");
                runOnUiThread(() -> {
                    placeCard(intent.getIntExtra("fieldSpot", 0), intent.getIntExtra("cardId", 0), intent.getIntExtra("characterId", 0));
                });
            }
        }
    };


    /**
     * This method gets the image of the card from the server using a GET request
     * and sets it to the background of the given button in the deck
     * @param id the id of the card
     * @param placespot the index of the button in the deck
     */
    private void getCardImage(int id, int placespot) {
        Log.d("GetRequest", "Preparing request...");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_CARDS_JSON_OBJECT_REQ + "/" + id, null,
                response -> {
                    Log.d("GetRequest", "Response received: " + response.toString());
                    String imagePath = null;
                    try {
                        imagePath = response.getString("pictureUrl");
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    Log.d("GetRequest", "Image path: " + imagePath);
                    String noExtension = imagePath.substring(0, imagePath.length() - 4);
                    battleDeckIds[placespot] = id;
                    battleDeck[placespot].setBackgroundResource(getResources().getIdentifier(noExtension, "drawable", getPackageName()));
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
     * This method gets the character image based on the card id in a GET request
     * and creates an ImageView with the image and places it on the battlefield
     * @param id the id of the card
     * @param xcoord the x coordinate of the button
     * @param ycoord the y coordinate of the button
     * @param characterId the id of the character to create
     */
    private void getCharacterImage(int id, int xcoord, int ycoord, int characterId) {
        Log.d("GetRequest", "Id: " + id);


        Log.d("GetRequest", "Preparing request...");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_CARDS_JSON_OBJECT_REQ + "/" + id, null,
                response -> {
                    Log.d("GetRequest", "Response received: " + response.toString());
                    runOnUiThread(() -> {
                        try {
                            String imagePath = response.getString("battlePictureUrl");
                            String noExtension = imagePath.substring(0, imagePath.length() - 4);
                            ImageView imageView = new ImageView(this);
                            if(((personNumber == 0 || personNumber == 2) && (characterId == 1 || characterId == 3)) || ((personNumber == 1 || personNumber == 3) && (characterId == 0 || characterId == 2))) {
                                imageView.setVisibility(View.INVISIBLE);
                            }
                            Log.d("GetRequest", "Image path: " + noExtension);
                            int resId = getResources().getIdentifier(noExtension, "drawable", getPackageName());
                            imageView.setImageResource(getResources().getIdentifier(noExtension, "drawable", getPackageName()));
                            imageView.setLayoutParams(new FrameLayout.LayoutParams(fieldButtonSize, fieldButtonSize * 3 / 2));
                            battlefieldFrame.post(() -> {
                                imageView.setX(xcoord);
                                imageView.setY(ycoord);
                                battlefieldFrame.addView(imageView);
                                placedCharacters[characterId] = imageView;
                                readyButton.setVisibility(View.VISIBLE);
                                forfeitButton.setVisibility(View.VISIBLE);
                                Log.d("GetRequest", "Image added to battlefield at " + xcoord + ", " + ycoord + " with " + resId);
                                Log.d("Process", "placedCard");
                                Intent intent = new Intent("ProcessNextMessage");
                                intent.putExtra("characterId", characterId);
                                LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
                            });
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    });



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
     * This method sets the currentImage variable to the given image from
     * a GET request with the card id
     * @param id the id of the card
     */
    private void setCurrentImage(int id) {
        Log.d("GetRequest", "Preparing request...");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_CARDS_JSON_OBJECT_REQ + "/" + id, null,
                response -> {
                    Log.d("GetRequest", "Response received: " + response.toString());

                    if (currentImage == null) {
                        currentImage = new ImageView(this);
                        currentImage.setLayoutParams(new FrameLayout.LayoutParams(fieldButtonSize, fieldButtonSize * 3/2));
                    }

                    try {
                        String imagePath = response.getString("pictureUrl");
                        String noExtension = imagePath.substring(0, imagePath.length() - 4);
                        Log.d("GetRequest", "Image path: " + noExtension);
                        currentImage.setImageResource(getResources().getIdentifier(noExtension, "drawable", getPackageName()));
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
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
     * This method updates the user stats in the database using a PUT request
     * @param requestBody the request body to send to the server
     * @param userId the id of the user to update
     */
    private void updateUserStats(JSONObject requestBody, int userId) {
        String request = requestBody.toString();
        StringRequest stringRequest = new StringRequest(
                Request.Method.PUT,
                URL_STAT + "/" + userId,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Log response for debugging
                        Log.d("Volley Response", response);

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
     * Uses a GET request to get the user stats from the server to increment
     * them based on their performance. Then it calls the updateUserStats method
     * with the updated stats.
     * @param userId the id of the user to update
     * @param isWinner true if the user won, false otherwise
     */
    private void getUserStats(int userId, boolean isWinner) {
        JsonObjectRequest stringRequest = new JsonObjectRequest(
                Request.Method.GET,
                URL_STAT + "/" + userId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        // Log response for debugging
                        Log.d("Volley Response", response.toString());
                        try {
                            level = response.getInt("level");
                            gamesPlayed = response.getInt("gamesPlayed");
                            gamesWon = response.getInt("gamesWon");

                            if((level * (level + 1) / 2) == gamesWon) {
                                level++;
                            }
                            if(isWinner) {
                                gamesWon++;
                            }
                            gamesPlayed++;
                            JSONObject requestBody = new JSONObject();
                            requestBody.put("level", level);
                            requestBody.put("gamesPlayed", gamesPlayed);
                            requestBody.put("gamesWon", gamesWon);
                            updateUserStats(requestBody, userId);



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
