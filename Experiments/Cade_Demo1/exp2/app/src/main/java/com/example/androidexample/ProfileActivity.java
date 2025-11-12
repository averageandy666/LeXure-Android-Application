package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

/**
 * @author Cade N. Collison
 */
public class ProfileActivity extends AppCompatActivity {
    private LeXureUser user;
    private AppCompatButton coursesBtn;
    private AppCompatButton usernameBtn;
    private AppCompatButton signoutBtn;
    private TextView username;
    private TextView classString;
    private TextView creditHours;
    private TextView favoriteFood;
    private TextView course1Data;
    private TextView course2Data;
    private TextView course3Data;
    private TextView course4Data;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        /* initializing UI elements */
        coursesBtn = findViewById(R.id.courses_option);
        usernameBtn = findViewById(R.id.main_username);
        signoutBtn = findViewById(R.id.signout_button);
        username = findViewById(R.id.profile_info_username_data);
        classString = findViewById(R.id.profile_info_class_data);
        creditHours = findViewById(R.id.profile_info_credit_hours_data);
        favoriteFood = findViewById(R.id.profile_info_favorite_food_data);
        course1Data = findViewById(R.id.profile_info_course1_data);
        course2Data = findViewById(R.id.profile_info_course2_data);
        course3Data = findViewById(R.id.profile_info_course3_data);
        course4Data = findViewById(R.id.profile_info_course4_data);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            user = MainActivity.db.get(extras.getString("USERNAME"));
            usernameBtn.setText(user.getUsername());
            username.setText(user.getUsername());
            classString.setText(user.getClassString());
            creditHours.setText(String.valueOf(user.getCreditHours()));
            favoriteFood.setText(user.getFavoriteFood());
            course1Data.setText(user.getCourse(0));
            course2Data.setText(user.getCourse(1));
            course3Data.setText(user.getCourse(2));
            course4Data.setText(user.getCourse(3));
        }

        coursesBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ProfileActivity.this, CoursesActivity.class);
                intent.putExtra("USERNAME", user.getUsername());
                startActivity(intent);
            }
        });

        usernameBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ProfileActivity.this, ProfileActivity.class);
                intent.putExtra("USERNAME", user.getUsername());
                startActivity(intent);
            }
        });

        signoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }
}
