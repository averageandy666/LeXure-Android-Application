package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

/**
 * @author Cade N. Collison
 */
public class SignupActivity extends AppCompatActivity {

    private EditText usernameInput;
    private EditText passwordInput;
    private EditText classInput;
    private EditText creditHoursInput;
    private EditText foodInput;
    private EditText course1Input;
    private EditText course2Input;
    private EditText course3Input;
    private EditText course4Input;
    private AppCompatButton loginBtn;
    private AppCompatButton signupBtn;
    private TextView warningText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        /* initializing UI elements */
        usernameInput = findViewById(R.id.new_username_input);
        passwordInput = findViewById(R.id.new_password_input);
        classInput = findViewById(R.id.class_input);
        creditHoursInput = findViewById(R.id.credit_hours_input);
        foodInput = findViewById(R.id.food_input);
        course1Input = findViewById(R.id.course_input_1);
        course2Input = findViewById(R.id.course_input_2);
        course3Input = findViewById(R.id.course_input_3);
        course4Input = findViewById(R.id.course_input_4);
        signupBtn = findViewById(R.id.signup_button);
        loginBtn = findViewById(R.id.login_button);
        warningText = findViewById(R.id.signup_warning_text);

        signupBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String new_username = usernameInput.getText().toString();
                String new_password = passwordInput.getText().toString();
                LeXureUser user = MainActivity.db.get(new_username);

                /* no user with this input username found */
                if (user == null) {
                    if (passwordInput.getText().length() > 0) {
                        try {
                            if (allFieldsFilled()) {
                                LeXureUser newUser = new LeXureUser(
                                        new_username, new_password, MainActivity.db.size(), classInput.getText().toString(),
                                        Integer.parseInt(creditHoursInput.getText().toString()), foodInput.getText().toString()
                                );
                                newUser.addCourse(course1Input.getText().toString());
                                newUser.addCourse(course2Input.getText().toString());
                                newUser.addCourse(course3Input.getText().toString());
                                newUser.addCourse(course4Input.getText().toString());

                                /* add user to database */
                                MainActivity.db.put(new_username, newUser);
                                Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                                intent.putExtra("USERNAME", new_username);
                                startActivity(intent);
                            } else {
                                /* not all fields were filled out */
                                warningText.setText("All fields are required.");
                                warningText.setVisibility(View.VISIBLE);
                            }
                        /* non-integer value was entered */
                        } catch (NumberFormatException NFE ) {
                            warningText.setText("Credit hourse must be a number.");
                            warningText.setVisibility(View.VISIBLE);
                            creditHoursInput.setText("");
                        }
                    }
                /* entered a username already in the database */
                } else {
                    warningText.setText("Username already exists.");
                    warningText.setVisibility(View.VISIBLE);

                }

                /* reset the username and password text boxes */
                usernameInput.setText("");
                passwordInput.setText("");
            }
        });

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * This method returns whether all fields in the signup page have been filled.
     *
     * @return boolean of whether all boxes have been filled out or not
     */
    private boolean allFieldsFilled() {
        return (!classInput.getText().toString().isEmpty()) &&
               (!creditHoursInput.getText().toString().isEmpty()) &&
               (!foodInput.getText().toString().isEmpty()) &&
               (!course1Input.getText().toString().isEmpty()) &&
               (!course2Input.getText().toString().isEmpty()) &&
               (!course3Input.getText().toString().isEmpty()) &&
               (!course4Input.getText().toString().isEmpty());
    }
}