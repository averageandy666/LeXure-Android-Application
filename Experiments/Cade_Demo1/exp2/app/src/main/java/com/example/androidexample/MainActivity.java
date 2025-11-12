package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Cade N. Collison
 */
public class MainActivity extends AppCompatActivity {
    public LeXureUser user;
    public static Map<String, LeXureUser> db;
    private LinearLayout list;
    private AppCompatButton listToggle;
    private AppCompatButton usernameBtn;
    private AppCompatButton coursesBtn;
    private AppCompatButton profileBtn;
    private AppCompatButton course1Btn;
    private AppCompatButton course2Btn;
    private AppCompatButton course3Btn;
    private AppCompatButton course4Btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        /* make a mock database if one doesn't exist */
        if (db == null) {
            db = new HashMap<String, LeXureUser>();
        }

        /* hardcoded for demo */
        db.put("ccolli", new LeXureUser("ccolli", "4", 1, "Junior", 14, "Apple Fritter"));
        db.get("ccolli").addCourse("MATH 1660");
        db.get("ccolli").addCourse("PHYS 2310");
        db.get("ccolli").addCourse("COMS 2300");
        db.get("ccolli").addCourse("COMS 3900");

        /* initializing UI elements */
        list = findViewById(R.id.main_list);
        listToggle = findViewById(R.id.list_toggle);
        usernameBtn = findViewById(R.id.main_username);
        coursesBtn = findViewById(R.id.courses_option);
        profileBtn = findViewById(R.id.profile_option);
        course1Btn = findViewById(R.id.main_course_1);
        course2Btn = findViewById(R.id.main_course_2);
        course3Btn = findViewById(R.id.main_course_3);
        course4Btn = findViewById(R.id.main_course_4);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            user = MainActivity.db.get(extras.getString("USERNAME"));
            usernameBtn.setText(extras.getString("USERNAME"));
            course1Btn.setVisibility(View.VISIBLE);
            course1Btn.setText(user.getCourse(0));
            course2Btn.setVisibility(View.VISIBLE);
            course2Btn.setText(user.getCourse(1));
            course3Btn.setVisibility(View.VISIBLE);
            course3Btn.setText(user.getCourse(2));
            course4Btn.setVisibility(View.VISIBLE);
            course4Btn.setText(user.getCourse(3));
        }

        listToggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (list.getVisibility() == View.GONE) {
                    list.setVisibility(View.VISIBLE);
                } else {
                    list.setVisibility(View.GONE);
                }
            }
        });
        usernameBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!usernameBtn.getText().toString().equals("login")) {
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    startActivity(intent);
                } else {
                    Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                    startActivity(intent);
                }
            }
        });
        coursesBtn.setOnClickListener(v -> {
            if (usernameBtn.getText().toString().equals("Login")) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            } else {
                Intent intent = new Intent(MainActivity.this, CoursesActivity.class);
                try {
                    intent.putExtra("USERNAME", extras.getString("USERNAME"));
                } catch (Exception e) {
                    Log.i("FETCH USERNAME FAIL", "no username found");
                }
                startActivity(intent);
            }
        });
        profileBtn.setOnClickListener(v -> {
            if (user == null) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            } else {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                try {
                    intent.putExtra("USERNAME", extras.getString("USERNAME"));
                    intent.putExtra("CLASSSTRING", extras.getString("CLASSSTRING"));
                    intent.putExtra("CREDITHOURS", extras.getString("CREDITHOURS"));
                    intent.putExtra("FAVOURITEFOOD", extras.getString("FAVOURITEFOOD"));
                } catch (Exception e) {
                    Log.i("FETCH USERNAME FAIL", "no username found");
                }
                startActivity(intent);
            }
        });
    }
}