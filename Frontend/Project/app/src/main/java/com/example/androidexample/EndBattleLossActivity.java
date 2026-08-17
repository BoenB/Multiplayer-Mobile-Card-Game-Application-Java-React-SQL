package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

/**
 * This activity displays the result of the match for the losing team
 */
public class EndBattleLossActivity extends AppCompatActivity {

    /**
     * This is the button that allows the user to go back to the home screen
     */
    Button backToHomeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_end_battle_loss);

        backToHomeButton = findViewById(R.id.back_to_home_button);
        backToHomeButton.setOnClickListener(v -> {
            Intent intent = new Intent(EndBattleLossActivity.this, MainActivity.class);
            intent.putExtra("something", 0);
            startActivity(intent);
        });
    }
}
