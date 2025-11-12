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
public class LoginActivity extends AppCompatActivity {

    private EditText usernameInput;
    private EditText passwordInput;
    private AppCompatButton loginBtn;
    private AppCompatButton signupBtn;
    private TextView warningText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        /* initializing UI elements */
        usernameInput = findViewById(R.id.username_input);
        passwordInput = findViewById(R.id.password_input);
        loginBtn = findViewById(R.id.login_button);
        signupBtn = findViewById(R.id.signup_button);
        warningText = findViewById(R.id.login_warning_text);

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = usernameInput.getText().toString();
                String password = passwordInput.getText().toString();
                LeXureUser user = MainActivity.db.get(username);

                if (user != null) {

                    /* user found and password matches provided password */
                    if (user.getPassword().equals(password)) {
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.putExtra("USERNAME", username.toString());
                        startActivity(intent);
                    } else {
                        warningText.setText("Incorrect username and password!");
                        warningText.setVisibility(View.VISIBLE);
                    }
                } else {
                    warningText.setText("User not found!");
                    warningText.setVisibility(View.VISIBLE);
                }

                /* reset username password edit text fields to contain no text */
                usernameInput.setText("");
                passwordInput.setText("");
            }
        });

        signupBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });
    }
}