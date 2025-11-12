package com.example.lexurefrontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.atomic.AtomicReference;

/**
 * SignupActivity.java
 *
 * handles the user registration process, allowing users to input their personal
 * details, select a role, and submit their registration data to the backend.
 *
 * @author John Brittain & Cade Collison
 * @date February 12, 2025<
 */
public class SignupActivity extends AppCompatActivity {

    private JSONObject jsonObj;  // JSON object to store the user registration data
    private EditText firstname;  // EditText for user input of first name
    private EditText lastname;  // EditText for user input of last name
    private EditText email;  // EditText for user input of email
    private EditText password;  // EditText for user input of password

    /**
     * Called when the activity is first created.
     * Initializes UI elements, sets click listeners, and handles the role selection and signup process.
     *
     * @param savedInstanceState The previously saved state, if any.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);  // Set the layout for the activity

        // Initialize UI elements
        firstname = findViewById(R.id.firstname);
        lastname = findViewById(R.id.lastname);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        // RadioButton for selecting "Student" role
        RadioButton studentRadio = findViewById(R.id.studentRadio);
        // RadioButton for selecting "Instructor" role
        RadioButton instructorRadio = findViewById(R.id.instructorRadio);
        // RadioButton for selecting "TA" role
        RadioButton taRadio = findViewById(R.id.taRadio);
        // Button to submit the signup form
        Button signupButton = findViewById(R.id.signup_button);
        // Button to navigate to the LoginActivity
        Button loginBtn = findViewById(R.id.login_btn);

        // Atomic reference to store the selected role
        AtomicReference<String> role = new AtomicReference<>("");

        // Set click listeners for role selection
        studentRadio.setOnClickListener(v -> {
            role.set("s");  // Set role to "student" when studentRadio is selected
        });
        instructorRadio.setOnClickListener(v -> {
            role.set("i");  // Set role to "instructor" when instructorRadio is selected
        });
        taRadio.setOnClickListener(v -> {
            role.set("t");  // Set role to "ta" when taRadio is selected
        });

        // Set click listener for signup button
        signupButton.setOnClickListener(v -> {
            jsonObj = new JSONObject();  // Create a new JSON object for user data
            Log.i("role", role.toString());

            try {
                // Collect user input and put them into the JSON object
                jsonObj.put("firstName", firstname.getText().toString());
                jsonObj.put("lastName", lastname.getText().toString());
                jsonObj.put("email", email.getText().toString());
                jsonObj.put("password", password.getText().toString());
                jsonObj.put("role", role);  // Set the selected role

                // Send the JSON object to the backend for user registration
                JsonRequester.postReq(jsonObj, HomeActivity.URL + "/users", getApplicationContext());

                // Store the user data in HomeActivity and navigate to LoginActivity
                HomeActivity.userInfo = jsonObj;
                Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                startActivity(intent);
            } catch (JSONException e) {
                Log.e("ERROR WHILE SIGNING UP", e.toString());  // Log any errors during signup
            }
        });

        // Set click listener for login button to navigate to LoginActivity
        loginBtn.setOnClickListener(v -> {
            Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
            startActivity(intent);  // Go to LoginActivity
        });
    }
}
