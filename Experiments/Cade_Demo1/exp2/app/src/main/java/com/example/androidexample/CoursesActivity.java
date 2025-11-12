package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

/**
 * @author Cade N. Collison
 */
public class CoursesActivity extends AppCompatActivity {
    private LeXureUser user;
    private LinearLayout list;
    private AppCompatButton listToggle;
    private AppCompatButton usernameBtn;
    private AppCompatButton profileBtn;
    private AppCompatButton course_1_Btn;
    private AppCompatButton course_2_Btn;
    private AppCompatButton course_3_Btn;
    private AppCompatButton course_4_Btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_courses);

        /* initialize UI elements */
        list = findViewById(R.id.main_list);
        listToggle = findViewById(R.id.list_toggle);
        usernameBtn = findViewById(R.id.main_username);
        profileBtn = findViewById(R.id.profile_option);
        course_1_Btn = findViewById(R.id.courses_course_1);
        course_2_Btn = findViewById(R.id.courses_course_2);
        course_3_Btn = findViewById(R.id.courses_course_3);
        course_4_Btn = findViewById(R.id.courses_course_4);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            user = MainActivity.db.get(extras.getString("USERNAME"));
            usernameBtn.setText(user.getUsername());

            /* set course data and make buttons visible */
            course_1_Btn.setText(user.getCourse(0));
            course_2_Btn.setText(user.getCourse(1));
            course_3_Btn.setText(user.getCourse(2));
            course_4_Btn.setText(user.getCourse(3));
            course_2_Btn.setVisibility(View.VISIBLE);
            course_3_Btn.setVisibility(View.VISIBLE);
            course_4_Btn.setVisibility(View.VISIBLE);
            course_1_Btn.setVisibility(View.VISIBLE);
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
                Intent intent = new Intent(CoursesActivity.this, ProfileActivity.class);
                intent.putExtra("USERNAME", user.getUsername());
                startActivity(intent);
            }
        });
        /* lambda method for switching between intents */
        profileBtn.setOnClickListener(v -> {
            Intent intent = new Intent(CoursesActivity.this, ProfileActivity.class);
            intent.putExtra("USERNAME", user.getUsername());
            startActivity(intent);
        });
    }
}
