package com.example.lexurefrontend;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * LoginActivity.java
 *
 * handles the login process for users, including verifying credentials
 * via a backend server and handling navigation to the HomeActivity or SignupActivity.
 *
 * @author John Brittain
 * @authro Cade Collison
 * @date February 12, 2025
 */
public class LoginActivity extends AppCompatActivity {

    private EditText emailEditText;  // EditText for user input of email (username)
    private EditText passwordEditText;  // EditText for user input of password

    /**
     * Called when the activity is first created.
     * Sets up the UI elements and button listeners for login, signup, and back actions.
     *
     * @param savedInstanceState The previously saved state, if any.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);  // Set the layout for the activity

        // Initialize UI elements
        emailEditText = findViewById(R.id.login_username_edt);  // Link to email EditText
        passwordEditText = findViewById(R.id.login_password_edt);  // Link to password EditText

        // Initialize login button and set its click listener
        Button loginButton = findViewById(R.id.login_login_btn);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Capture user input for login
                String email = emailEditText.getText().toString();
                String password = passwordEditText.getText().toString();

                // Authenticate user
                userAuthenticate(email, password);
            }
        });

        // Initialize signup button and set its click listener
        Button signupButton = findViewById(R.id.login_signup_btn);
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the SignupActivity
                Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });

        // Initialize back button and set its click listener
        Button backButton = findViewById(R.id.login_back_btn);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate back to MainActivity
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * Authenticates the user by sending the provided email and password to the backend server.
     *
     * @param email The user's email (username).
     * @param password The user's password.
     */
    private void userAuthenticate(String email, String password) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("email", email);  // Add email to the request JSON object
            jsonObject.put("password", password);  // Add password to the request JSON object
        } catch (JSONException e) {
            Log.e("LOGIN", e.toString());
            return;
        }

        String url = "http://coms-3090-034.class.las.iastate.edu:8080/users/login";  // Backend login URL

        // Create a request to send user credentials for authentication
        JsonObjectRequest loginRequest = new JsonObjectRequest(Request.Method.POST, url, jsonObject,
                response -> {
                    // Handle successful response
                    HomeActivity.userInfo = response;
                    try {
                        HomeActivity.userID = response.getInt("id");
                        loginWithoutOTP();
                    } catch (JSONException e) {
                        Log.e("LOGIN_RESPONSE", e.toString());
                        Toast.makeText(this, "Unexpected login response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    // Handle error response
                    if (error.networkResponse != null) {
                        Log.e("LoginActivity", "Status Code: " + error.networkResponse.statusCode);
                        Log.e("LoginActivity", "Response Body: " + new String(error.networkResponse.data));

                        Toast.makeText(getApplicationContext(), "Wrong email/password. Try again.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(getApplicationContext(), "Server error. Please try again.", Toast.LENGTH_LONG).show();
                    }
                });

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(loginRequest);
    }

    /**
     * Prompts the user to enter an OTP (One-Time Password) for two-factor authentication.
     *
     * @param userId The ID of the user requesting OTP verification.
     */
    private void promptForOTP(int userId) {
        // Initialize OTP input field
        final EditText otpEditText = new EditText(LoginActivity.this);
        otpEditText.setInputType(InputType.TYPE_CLASS_NUMBER);

        // Build an AlertDialog to prompt for OTP
        AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
        builder.setTitle("Enter OTP")
                .setMessage("An OTP has been sent to your email.")
                .setView(otpEditText)
                .setPositiveButton("Verify", null)
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        // Override the positive button click listener to handle OTP submission
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String otp = otpEditText.getText().toString().trim();
            if (otp.isEmpty()) {
                Toast.makeText(this, "Please enter the OTP", Toast.LENGTH_SHORT).show();
                return;
            }

            // Prepare the OTP request payload
            JSONObject otpJson = new JSONObject();
            try {
                otpJson.put("userId", userId);  // Add userId to OTP request
                otpJson.put("otp", otp);  // Add OTP entered by the user
            } catch (JSONException e) {
                Log.e("OTP_JSON", e.toString());
                return;
            }

            String url = "http://coms-3090-034.class.las.iastate.edu:8080/users/verify";  // OTP verification URL

            // Create and send OTP verification request
            StringRequest otpRequest = new StringRequest(Request.Method.POST, url,
                    response -> {
                        if (response.equals("1")) {
                            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                            finish();
                        } else {
                            Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        Log.e("OTP_ERROR", error.toString());
                        Toast.makeText(this, "Error verifying OTP", Toast.LENGTH_SHORT).show();
                    }) {
                @Override
                public byte[] getBody() {
                    return otpJson.toString().getBytes();  // Convert OTP JSON to byte array
                }

                @Override
                public String getBodyContentType() {
                    return "application/json";  // Set request content type to JSON
                }
            };

            // Add the OTP verification request to the Volley request queue
            Volley.newRequestQueue(this).add(otpRequest);
        });
    }

    /**
     * Handles the login process without requiring OTP (for testing or disabled 2FA).
     */
    private void loginWithoutOTP() {
        startActivity(new Intent(LoginActivity.this, HomeActivity.class));  // Navigate to HomeActivity
    }
}
