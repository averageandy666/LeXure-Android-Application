package com.example.lexurefrontend;

/**
 * File: CourseFragment.java
 * Author: John Brittain & Cade Collison
 * Date: February 12, 2025
 * Description: Displays course information in a fragment window
 */

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Cade N. Collison
 *
 * This is the fragment that holds a user's course where they can redirect to that course.
 */
public class CourseFragment extends Fragment {
    private TextView addBtn;
    private RecyclerView courseRecyclerView;
    List<Course> courseList;
    CourseAdapter courseAdapter;

    public CourseFragment() {  /* Required empty public constructor */  }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (HomeActivity.userInfo == null) { startActivity(new Intent(getContext(), LoginActivity.class)); }

        View view = inflater.inflate(R.layout.fragment_courses, container, false);

        addBtn = view.findViewById(R.id.add_course_button);
        courseRecyclerView = view.findViewById(R.id.courses_recycler_view);

        courseList = new ArrayList<Course>();
        courseAdapter = new CourseAdapter(courseList, position -> {
            Course course = courseList.get(position);
            startActivity(new Intent(getContext(), SingleCourseActivity.class).putExtra("courseName", course.getName()));
        });

        courseRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        courseRecyclerView.setAdapter(courseAdapter);

        CourseHelper.getCourses(HomeActivity.userID, getContext(), courseList, courseAdapter);

        addBtn.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), AddCourseActivity.class));
        });

        return view;
    }
}
