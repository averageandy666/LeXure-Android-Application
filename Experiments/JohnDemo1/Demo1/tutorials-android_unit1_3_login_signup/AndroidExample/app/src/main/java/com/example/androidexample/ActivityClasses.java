package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ActivityClasses extends AppCompatActivity {

    private Button backButton;
    private LinearLayout classListLayout;

    private Button addClass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_classes);

        backButton = findViewById(R.id.classes_back_btn); // Assuming you have a back button in your layout
        classListLayout = findViewById(R.id.class_list);  // Assuming you have a LinearLayout for the class list

        String[] classNames = {"ME 3910", "CPRE 3110", "COMS 3090", "CPRE 3810"};

        for (String className : classNames) {
            TextView classTextView = new TextView(this);
            classTextView.setText(className);
            classTextView.setTextSize(18);
            classTextView.setPadding(8, 8, 8, 8);
            classTextView.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            classListLayout.addView(classTextView);
        }

        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(ActivityClasses.this, HomeActivity.class);  // Adjust as needed
            startActivity(intent);
        });
    }
}
