package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.view.inputmethod.InputMethodManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.view.Menu;
import android.view.MenuItem;

public class HomeActivity extends AppCompatActivity {

    private Button backButton;
    private Button postButton;
    private EditText postInput;
    private TextView postText;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize the views
        backButton = findViewById(R.id.back_btn);
        postButton = findViewById(R.id.post_button);
        postInput = findViewById(R.id.post_input);
        postText = findViewById(R.id.post_text);

        bottomNavigationView = findViewById(R.id.bottom_nav_menu);

        Menu menu = bottomNavigationView.getMenu();
        MenuItem homeItem = menu.findItem(R.id.nav_home);
        MenuItem classesItem = menu.findItem(R.id.nav_classes);
        MenuItem profileItem = menu.findItem(R.id.nav_profile);
        MenuItem menuItem = menu.findItem(R.id.nav_menu);

        Intent intent = getIntent();
        String username = intent.getStringExtra("USERNAME"); // Fetch username from login and signup

        // Set click listener for back button
        backButton.setOnClickListener(v -> {
            Intent intent1 = new Intent(HomeActivity.this, MainActivity.class);
            startActivity(intent1);
        });

        // Set click listener for post button
        postButton.setOnClickListener(v -> {
            // Handle the post button press
            String postContent = postInput.getText().toString();

            // Close the keyboard
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(postInput.getWindowToken(), 0);
            }

            // Append username to the post
            if (username != null) {
                postContent = username + ": " + postContent;
            }

            String currentText = postText.getText().toString();
            postText.setText(currentText + "\n\n" + postContent);

            // Clear the input field after posting
            postInput.setText("");
        });

        homeItem.setOnMenuItemClickListener(item -> {
            startActivity(new Intent(HomeActivity.this, HomeActivity.class));
            return true;
        });

        classesItem.setOnMenuItemClickListener(item -> {
            startActivity(new Intent(HomeActivity.this, ActivityClasses.class));
            return true;
        });

        profileItem.setOnMenuItemClickListener(item -> {
            startActivity(new Intent(HomeActivity.this, ActivityProfile.class));
            return true;
        });

        menuItem.setOnMenuItemClickListener(item -> {
            startActivity(new Intent(HomeActivity.this, MenuActivity.class));
            return true;
        });
    }
}
