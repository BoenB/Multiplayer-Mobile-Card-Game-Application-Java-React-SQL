package com.example.androidexample;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity for displaying the ban text and image to banned users upon login
 */
public class BannedActivity extends AppCompatActivity {

    /**
     * Text for displaying the ban text
     */
    private final String banText = "You have been banned from the application.";

    /**
     * TextView for displaying the ban text
     */
    private TextView banTextView;

    /**
     * ImageView for displaying the ban image
     */
    private ImageView banImageView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_banned);


        String reason = getIntent().getStringExtra("reason");

        banTextView = findViewById(R.id.banned_text);
        banImageView = findViewById(R.id.banned_image);
        banImageView.setImageResource(R.drawable.banned);
        banTextView.setTextSize(20);
        banTextView.setText(banText + reason);
    }
}
