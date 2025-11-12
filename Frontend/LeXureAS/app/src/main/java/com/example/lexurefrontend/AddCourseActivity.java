package com.example.lexurefrontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author Cade N. Collison
 *
 * Activity for adding a course into the database, adding a user to that course, and adding that course to the user.
 */
public class AddCourseActivity extends AppCompatActivity {
    private TextInputEditText courseNameInput;
    private TextInputEditText creditHoursInput;
    private String[] daysChecked;
    private Map<String, Integer> dayToIndex;
    private final String ADD_COURSE_URL = "http://coms-3090-034.class.las.iastate.edu:8080/courses";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_course);

        /* map for matching index to day character */
        dayToIndex = new HashMap<String, Integer>();
        dayToIndex.put("M", 0);
        dayToIndex.put("T", 1);
        dayToIndex.put("W", 2);
        dayToIndex.put("R", 3);
        dayToIndex.put("F", 4);

        Button backBtn = findViewById(R.id.back_button);
        courseNameInput = findViewById(R.id.course_name_input);
        creditHoursInput = findViewById(R.id.credit_hours_input);
        Button confirmBtn = findViewById(R.id.confirm_button);

        /* initializing arraylist for checkboxes and adding them while simultaneously initializing those checkboxes */
        ArrayList<CheckBox> daysCheckBoxes = new ArrayList<CheckBox>();
        CheckBox mondayCheckBox;
        daysCheckBoxes.add(  mondayCheckBox =    findViewById(R.id.mondayCheckbox)  );
        CheckBox tuesdayCheckBox;
        daysCheckBoxes.add(  tuesdayCheckBox =   findViewById(R.id.tuesdayCheckbox)  );
        CheckBox wednesdayCheckBox;
        daysCheckBoxes.add(  wednesdayCheckBox = findViewById(R.id.wednesdayCheckbox)  );
        CheckBox thrusdayCheckBox;
        daysCheckBoxes.add(  thrusdayCheckBox =  findViewById(R.id.thursdayCheckbox)  );
        CheckBox fridayCheckBox;
        daysCheckBoxes.add(  fridayCheckBox =    findViewById(R.id.fridayCheckbox)  );

        daysChecked = new String[5];
        for (int i = 0; i < 5; i++) {  daysChecked[i] = "-"; }

        backBtn.setOnClickListener(v -> {
            startActivity(new Intent(AddCourseActivity.this, HomeActivity.class));
        });

        daysCheckBoxes.forEach(box -> {
            box.setOnClickListener(v -> {
                String day = (String) box.getTag();
                StringBuilder days = new StringBuilder();
                int index = dayToIndex.get(day);

                if (!box.isChecked()) {
                    day = "-";
                }

                daysChecked[index] = day;
                for (int i = 0; i < 5; i++) {
                    days.append(daysChecked[i]);
                }
            });
        });

        confirmBtn.setOnClickListener(v -> {
            StringBuilder days = new StringBuilder();
            JSONObject newCourseJSONObj = new JSONObject();

            for (String d : daysChecked) { days.append(d); }

            try {
                newCourseJSONObj.put("name", Objects.requireNonNull(courseNameInput.getText()).toString());
                newCourseJSONObj.put("creditHours", Objects.requireNonNull(creditHoursInput.getText()).toString());
                newCourseJSONObj.put("days", days.toString());
            } catch (JSONException e) {
                Log.i("ERROR MAKING JSON", e.toString());
            }

            int userID = -1;
            try {
                userID = HomeActivity.userInfo.getInt("id");
            } catch (JSONException e) {
                Log.e("error getting user id", e.toString());
            }

            /* POST request for adding course to courses table */
            CourseHelper.addCourse(newCourseJSONObj, ADD_COURSE_URL, getApplicationContext(), Objects.requireNonNull(courseNameInput.getText()).toString(), userID);

            startActivity(new Intent(AddCourseActivity.this, HomeActivity.class));
        });
    }
}
