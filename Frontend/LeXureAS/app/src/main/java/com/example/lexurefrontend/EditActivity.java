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

/**
 * EditActivity.java
 *
 * Edit user activity that allows users to edit their profile information. Such as firstname,lastname,email,password,and role.
 * @author John Brittain
 * @author Cade Collison
 * @date February 20, 2025
 */
public class EditActivity extends AppCompatActivity {
    private EditText firstnameInput;
    private EditText lastnameInput;
    private EditText emailInput;
    private EditText passwordInput;
    private RadioButton studentBtn;
    private RadioButton instructorBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_info);

        Button confirmBtn = findViewById(R.id.changes_confirm);
        firstnameInput = findViewById(R.id.firstname);
        lastnameInput = findViewById(R.id.lastname);
        emailInput = findViewById(R.id.email);
        passwordInput = findViewById(R.id.password);
        studentBtn = findViewById(R.id.studentRadio);
        instructorBtn = findViewById(R.id.instructorRadio);

        studentBtn.setOnClickListener(v -> {
            studentBtn.setActivated(true);
        });

        instructorBtn.setOnClickListener(v -> {
            instructorBtn.setActivated(true);
        });

        confirmBtn.setOnClickListener(v -> {
            int userID = -1;
            JSONObject newJSONObject = new JSONObject();
            try {
                newJSONObject.put("id", HomeActivity.userInfo.get("id"));
                userID = (int) HomeActivity.userInfo.get("id");
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }

            // Handle first name
            if (!firstnameInput.getText().toString().isEmpty()) {
                try {
                    newJSONObject.put("firstName", firstnameInput.getText().toString());
                } catch (JSONException e) {
                    Log.i("error putting firstname", e.toString());
                }
            } else {
                try {
                    newJSONObject.put("firstName", HomeActivity.userInfo.optString("firstName"));
                } catch (JSONException e) {
                    Log.i("error putting firstname", e.toString());
                }
            }

            // Handle last name
            if (!lastnameInput.getText().toString().isEmpty()) {
                try {
                    newJSONObject.put("lastName", lastnameInput.getText().toString());
                } catch (JSONException e) {
                    Log.i("error putting lastname", e.toString());
                }
            } else {
                try {
                    newJSONObject.put("lastName", HomeActivity.userInfo.optString("lastName"));
                } catch (JSONException e) {
                    Log.i("error putting lastname", e.toString());
                }
            }

            // Handle email
            if (!emailInput.getText().toString().isEmpty()) {
                try {
                    newJSONObject.put("email", emailInput.getText().toString());
                } catch (JSONException e) {
                    Log.i("error putting email", e.toString());
                }
            } else {
                try {
                    newJSONObject.put("email", HomeActivity.userInfo.optString("email"));
                } catch (JSONException e) {
                    Log.i("error putting email", e.toString());
                }
            }

            // Handle password
            if (!passwordInput.getText().toString().isEmpty()) {
                try {
                    newJSONObject.put("password", passwordInput.getText().toString());
                } catch (JSONException e) {
                    Log.i("error putting password", e.toString());
                }
            } else {
                try {
                    newJSONObject.put("password", HomeActivity.userInfo.optString("password"));
                } catch (JSONException e) {
                    Log.i("error putting password", e.toString());
                }
            }

            // Handle student or instructor selection
            if (studentBtn.isChecked() || instructorBtn.isChecked()) {
                Log.i("student or instructor", "√");
                if (studentBtn.isChecked()) {
                    Log.i("student", "√");
                    try {
                        newJSONObject.put("isStudent", true);
                    } catch (JSONException e) {
                        Log.i("error putting student status", e.toString());
                    }
                } else {
                    try {
                        newJSONObject.put("isStudent", false);
                    } catch (JSONException e) {
                        Log.i("error putting student status", e.toString());
                    }
                }
            } else {
                try {
                    newJSONObject.put("isStudent", HomeActivity.userInfo.optBoolean("isStudent"));
                } catch (JSONException e) {
                    Log.i("error putting student status", e.toString());
                }
            }

            UserHelper.editUser(newJSONObject, userID, getApplicationContext());

            HomeActivity.userInfo = newJSONObject;
            Log.i("user info", HomeActivity.userInfo.toString());
            Intent intent = new Intent(EditActivity.this, HomeActivity.class);
            startActivity(intent);
        });

    }
    }
