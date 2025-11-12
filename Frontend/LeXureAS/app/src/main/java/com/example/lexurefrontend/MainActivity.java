package com.example.lexurefrontend;

import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.view.View;
import android.widget.Button;

import android.Manifest;

/**
 * MainActivity.java
 *
 * Entry point of the application and handles user authentication (login and signup).
 * If the user is already logged in, they are redirected to the home page.
 * This activity serves as the app launcher and manages user sessions.
 *
 * @author John Brittain & Cade Collison
 * @date February 12, 2025
 */
public class MainActivity extends AppCompatActivity implements View.OnClickListener{

    /**
     * Called when the activity is first created.
     * Sets up the UI, button listeners, and requests notification permissions if needed.
     *
     * @param savedInstanceState The previously saved state, if any.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        1);
            }
        }


        //Login button
        //Button to initiate LoginActivity
        Button login_btn = findViewById(R.id.main_login_btn);
        login_btn.setOnClickListener(this);

        //Signup button
        //Button to initiate SignupActivity
        Button signup_btn = findViewById(R.id.main_signup_btn);
        signup_btn.setOnClickListener(this);
    }

    /**
     * Handles button click events.
     * Launches the LoginActivity or SignupActivity based on the button clicked.
     *
     * @param v The view that was clicked.
     */
    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.main_login_btn) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        } else if (id == R.id.main_signup_btn) {
            Intent intent = new Intent(this, SignupActivity.class);
            startActivity(intent);
        }
    }
}
