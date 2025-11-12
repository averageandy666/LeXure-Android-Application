package com.example.lexurefrontend;

import android.content.Context;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * File: CourseHelper.java
 *
 * CourseHelper which contains helper methods for courses
 * @author John Brittain
 * @author Cade Collison
 * @date April 28, 2025
 */
public class CourseHelper {

    /**
     * Method to retrieve courses associated with a user.
     * @param id
     * @param ctx
     * @param courseList
     * @param adapter
     */
    public static void getCourses(int id, Context ctx, List<Course> courseList, CourseAdapter adapter) {
        /* change to JSON array request */
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                "http://coms-3090-034.class.las.iastate.edu:8080/courses/users/" + id,
                null,
                response -> {
                    courseList.clear();
                    Log.i("JSON COURSES ARR", String.valueOf(response));
                    for (int i = 0; i < response.length(); i++) {
                        Course course = null;
                        try {
                            course = new Course((String) response.get(i));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        courseList.add(course);
                    }
                    adapter.notifyDataSetChanged();
                },
                error -> {
                    Log.e("ERROR RETRIEVING COURSES", error.toString());
                }
        );
        VolleySingleton.getInstance(ctx).addToRequestQueue(jsonArrReq);
    }

    /**
     * Method to add a course to the database.
     * @param jsonObj
     * @param url
     * @param ctx
     * @param courseName
     * @param userID
     */
    public static void addCourse(JSONObject jsonObj, String url, Context ctx, String courseName, int userID) {
        JsonObjectRequest JsonReq = new JsonObjectRequest(
                Request.Method.POST, url, jsonObj,
                response -> {
                    UserHelper.addCourseToUser(HomeActivity.userInfo, courseName, userID, ctx);
                },
                error -> {
                    Log.e("volley error postReq", error.toString());
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<String, String>();
                headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            public Map<String, String> getParams() throws AuthFailureError {
                return new HashMap<String, String>();
            }
        };
        VolleySingleton.getInstance(ctx).addToRequestQueue(JsonReq);
    }
}
