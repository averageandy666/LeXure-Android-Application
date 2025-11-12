package com.example.lexurefrontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * CourselistFragment.java
 *
 * Fragment for displaying a list of courses associated with a user.
 * @author John Brittain
 * @author Cade Collison
 * @date March 21, 2025
 */
public class CourselistFragment extends Fragment {

    private static final String ARG_USER_ID = "user_id";

    public CourselistFragment() {
        // Required empty public constructor
    }

    /**
     * Method to create a new instance of CourselistFragment.
     * @param userId
     * @return
     */
    public static CourselistFragment newInstance(int userId) {
        CourselistFragment fragment = new CourselistFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_USER_ID, userId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_courselists, container, false);

        int userId;
        if (getArguments() != null) {
            userId = getArguments().getInt(ARG_USER_ID, HomeActivity.userID);
        } else {
            userId = HomeActivity.userID;
        }

        // Initialize RecyclerView for displaying courses
        RecyclerView courseRecyclerView = view.findViewById(R.id.courselist_recyclerview);
        courseRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize the list of courses and set up the adapter
        List<Course> courseList = new ArrayList<>();

        CourseAdapter.OnItemClickListener clickListener = position -> {
            Course clickedCourse = courseList.get(position);
            onCourseClick(clickedCourse);
        };

        CourseAdapter courseAdapter = new CourseAdapter(courseList, clickListener);
        courseRecyclerView.setAdapter(courseAdapter);

        //Fetch courses from the server
        CourseHelper.getCourses(userId, getContext(), courseList, courseAdapter);

        return view;
    }

    /**
     * Method to handle the click event on a course. Brings user to the associated CourseActivity
     * @param Course
     */
    private void onCourseClick(Course Course) {
        Log.d("Course Clicked", "Course Name: " + Course.getName());
        startActivity(new Intent(getContext(), SingleCourseActivity.class).putExtra("courseName", Course.getName()));
    }

}

