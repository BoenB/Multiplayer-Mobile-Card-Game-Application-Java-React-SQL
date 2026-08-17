package com.example.androidexample;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.DnsResolver;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Activity for displaying friends list and allowing the user to add/delete friends
 * @author Grayson
 */
public class FriendsActivity extends AppCompatActivity {

    /**
     * This is the button that is used to add a friend
     */
    private Button addFriendButton;

    /**
     * This is the button that is used to delete a friend
     */
    private Button deleteFriendButton;

    /**
     * This is the button that is used to go back to the main menu
     */
    private Button backButton;

    /**
     * This is the URL for the Persons endpoint
     */
    private final String url = "http://10.90.73.78:8080/Persons/";

    /**
     * This is the URL for the server
     */
    private final String serverURL = "http://10.90.73.78:8080/";

    /**
     * This is the id of the user that is currently logged in
     */
    private int personId;

    /**
     * This is the username of the friend that is being added/deleted
     */
    private String friendUsername;

    /**
     * This is the RecyclerView that is used to display the friends list
     */
    private RecyclerView recyclerView;

    /**
     * This is the adapter that is used to display the friends list
     */
    private FriendsAdapter adapter;

    /**
     * This is the list of friends that are in the friends list
     */
    private List<String> friends;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friends);

        /* Initialize UI elements */
        addFriendButton  = findViewById(R.id.addFriendButton);
        deleteFriendButton = findViewById(R.id.deleteFriend);
        backButton = findViewById(R.id.backButton);
        recyclerView = findViewById(R.id.friendsRecyclerView);
        friends = new ArrayList<>();

        /* Gets the person id from the shared preferences */
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        personId = prefs.getInt("personId", -1);

        /* Initialize the adapter and set it to the recycler view */
        adapter = new FriendsAdapter(this, friends);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        /* Get the friends list */
        getFriends(personId);

        /* Set the click listener for add friend button */
        addFriendButton.setOnClickListener(v -> showFriendPrompt(true));

        /* Set the click listener for delete friend button */
        deleteFriendButton.setOnClickListener(v -> showFriendPrompt(false));

        /* Set the click listener for back button */
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(FriendsActivity.this, MainActivity.class);
            intent.putExtra("option", 1);
            startActivity(intent);
        });
    }

    /**
     * This method shows the friend prompt
     * @param isAdd whether the prompt is for adding or deleting a friend
     */
    private void showFriendPrompt(boolean isAdd) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isAdd ? "Add Friend" : "Delete Friend");

        final EditText input = new EditText(this);
        input.setHint("Enter friend username");
        builder.setView(input);

        builder.setPositiveButton(isAdd ? "Add" : "Delete", (dialog, which) -> {
            friendUsername = input.getText().toString().trim();
            if (!friendUsername.isEmpty()) {
                getIdFromUsername(friendUsername, isAdd);
            } else {
                Toast.makeText(this, "Please enter a username", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    /**
     * This method is a GET request that gets the id of the friend from the username
     * @param username the username of the friend
     * @param isAdd whether the friend is being added or deleted
     */
    private void getIdFromUsername(String username, boolean isAdd) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url + "getId/" + username,
                null,
                response -> {
                    try {
                        if (response.has("personId")) {
                            int friendId = response.getInt("personId");
                            if (isAdd) {
                                addFriendRequest(personId, friendId);
                            } else {
                                deleteFriendRequest(personId, friendId);
                            }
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
     * This method is a POST request adds a friend
     * @param personId the id of the user that is sending the request
     * @param friendId the id of the user that is being added
     */
    private void addFriendRequest(int personId, int friendId) {
        String endpoint = url + personId + "/" + friendId + "/friend";
        StringRequest request = new StringRequest(
                Request.Method.POST,
                endpoint,
                response -> {
                    if (response.contains("message: Success")) {
                        String msg ="Friend added";
                        Intent intent = new Intent(FriendsActivity.this, FriendsActivity.class);
                        startActivity(intent);

                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Something went wrong", Toast.LENGTH_LONG).show();
                    }
                    Log.d("Volley Response", response);
                },
                error -> {
                    Log.e("Volley Error", error.toString());
                    Toast.makeText(this, "Failed to load data", Toast.LENGTH_LONG).show();
                });
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * This method is a DELETE request that deletes a friend
     * @param personId the id of the user that is sending the request
     * @param friendId the id of the user that is being deleted
     */
    private void deleteFriendRequest(int personId, int friendId) {
        String endpoint = url + personId + "/" + friendId + "/unfriend";
        StringRequest request = new StringRequest(
                Request.Method.DELETE,
                endpoint,
                response -> {
                    if (response.contains("{\"message\":\"success\"}")) {
                        String msg = "Friend removed";
                        Intent intent = new Intent(FriendsActivity.this, FriendsActivity.class);
                        startActivity(intent);

                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Something went wrong", Toast.LENGTH_LONG).show();
                    }
                    Log.d("Volley Response", response);
                },
                error -> {
                    Log.e("Volley Error", error.toString());
                    Toast.makeText(this, "Failed to load data", Toast.LENGTH_LONG).show();
                });
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }


    /**
     * This method is a GET request that gets the friends of a user
     * @param personId the id of the user that is sending the request
     */
    private void getFriends(int personId) {
        JsonArrayRequest friendsRequest = new JsonArrayRequest(
                Request.Method.GET,
                url + personId + "/friends",
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        friends.clear();
                        for(int i = 0; i < response.length(); i++) {
                            try {
                                int friendId = response.getInt(i);
                                friends.add("Friend Id: " + friendId);
//                                getUsernameById(friendId);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                        adapter.notifyItemInserted(friends.size() - 1);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(getApplicationContext(), "Something went wrong", Toast.LENGTH_LONG).show();
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(friendsRequest);

    }

    /**
     * This method is a GET request that gets the stats of a user
     * @param userId the id of the user that is sending the request
     */
    public void getUserStats(int userId) {
        JsonObjectRequest stringRequest = new JsonObjectRequest(
                Request.Method.GET,
                serverURL + "PersonStat/" + userId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        if (response == null || response.length() == 0) {
                            Toast.makeText(getApplicationContext(), "No data found for this user", Toast.LENGTH_LONG).show();
                            return;
                        }
                        try {
                            int level = response.getInt("level");
                            int gamesPlayed = response.getInt("gamesPlayed");
                            int gamesWon = response.getInt("gamesWon");

                            // Show the stats in a popup
                            showStatsPopup(level, gamesPlayed, gamesWon);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Error parsing data", Toast.LENGTH_LONG).show();
                        }
                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                        Toast.makeText(getApplicationContext(), "Failed to load data", Toast.LENGTH_LONG).show();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(stringRequest);
    }

    /**
     * This method shows the stats popup
     *
     * @param level level of the user
     * @param gamesPlayed games played by the user
     * @param gamesWon games won by the user
     */
    private void showStatsPopup(int level, int gamesPlayed, int gamesWon) {
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.popup_stats, null);

        TextView title = dialogView.findViewById(R.id.popup_title);
        TextView message = dialogView.findViewById(R.id.popup_message);

        message.setText(
                "⭐ Level: " + level + "\n" +
                        "🎮 Games Played: " + gamesPlayed + "\n" +
                        "🏆 Games Won: " + gamesWon
        );

        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.RoundedDialogTheme);
        builder.setView(dialogView);
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());


        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        // Style the OK button
        Button okButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        okButton.setBackground(null); // removes the button border shape
        okButton.setTextColor(Color.parseColor("#FFD75C"));
        okButton.setAllCaps(false);   // keeps text as “Ok” instead of “OK”


    }

    /**
     * This method is a GET request that gets the username of a user
     * @param friendId the id of the user that is sending the request
     * @param callback the callback that is called when the username is received
     */
    public void getUsernameById(int friendId, Consumer<String> callback) {
        JsonObjectRequest usernameRequest = new JsonObjectRequest(
                Request.Method.GET,
                url + friendId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        try {
                            String username = jsonObject.getString("username");
                            callback.accept(username);
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Something went wrong", Toast.LENGTH_LONG).show();
                            callback.accept("unknown");
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        Toast.makeText(getApplicationContext(), "Something went wrong", Toast.LENGTH_LONG).show();
                        callback.accept("unknown");

                    }

                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(usernameRequest);
    }
}

/**
 * Helper class for the FriendsActivity
 * This class is used to display the friends list using a RecyclerView and an adapter
 * @author Grayson
 */
class FriendsAdapter extends RecyclerView.Adapter<FriendsAdapter.FriendViewHolder> {

    /**
     * This is the list of friends that are in the friends list
     */
    private List<String> friends;

    /**
     * This is the context of the activity that is using the adapter
     */
    private Context context;

    /**
     * This is the constructor for the adapter
     * @param context the context of the activity that is using the adapter
     * @param friends the list of friends that are in the friends list
     */
    public FriendsAdapter(Context context, List<String> friends) {
        this.context = context;
        this.friends = friends;
    }


    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_friend, parent, false);
        return new FriendViewHolder(view);
    }

    /**
     * This method is called by the RecyclerView to display the data at the specified position.
     *
     * @param holder   The ViewHolder which should be updated to represent the contents of the
     *                 item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        String name = friends.get(position);
        int colonIndex = name.indexOf(":");
        String idPart = name.substring(colonIndex + 1).trim();
        int personId = Integer.parseInt(idPart);

        if (context instanceof FriendsActivity) {
            ((FriendsActivity) context).getUsernameById(personId, username -> {
                if (!username.equals("unknown")) {
                    holder.friendButton.setText(username);
                }
            });
        }
        holder.friendButton.setText(name);

        holder.friendButton.setOnClickListener(v -> {
            if (context instanceof FriendsActivity) {
                ((FriendsActivity) context).getUserStats(personId);
            }
        });
    }

    /**
     * This method returns the number of items in the adapter
     * @return the number of items in the adapter
     */
    @Override
    public int getItemCount() {
        return friends.size();
    }

    /**
     * This is the ViewHolder for the adapter
     * This class is used to hold the view for each item in the RecyclerView
     */
    static class FriendViewHolder extends RecyclerView.ViewHolder {
        Button friendButton;

        public FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            friendButton = itemView.findViewById(R.id.friendButton);
        }
    }

}