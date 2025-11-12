package com.example.lexurefrontend;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.app.Activity;
import android.widget.Toast;
import androidx.recyclerview.widget.RecyclerView;


import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * File: UserHelper.java
 *
 * UserHelper which contains helper methods for working with users
 * @author John Brittain
 * @date April 28, 2025
 */
public class UserHelper {

    /**
     * Method to edit a user.
     * @param changedJSONObj
     * @param userID
     * @param ctx
     */
    public static void editUser(JSONObject changedJSONObj, int userID, Context ctx) {
        // Send a PUT request to edit the user
        JsonObjectRequest putReq = new JsonObjectRequest(
                Request.Method.PUT,
                "http://coms-3090-034.class.las.iastate.edu:8080/users/" + userID,
                changedJSONObj,
                response -> {
                    Log.i("editUser", "User updated successfully => " + changedJSONObj.toString());
                },
                error -> {
                    Log.e("volley error editUser", error.toString());
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        // Add the request to the queue
        VolleySingleton.getInstance(ctx).addToRequestQueue(putReq);
    }

    /**
     * Method to add a course to a user.
     * @param userJSON
     * @param courseName
     * @param userID
     */
    public static void addCourseToUser(JSONObject userJSON, String courseName, int userID, Context ctx) {
        // Send a PUT request to edit the user
        JsonObjectRequest putReq = new JsonObjectRequest(
                Request.Method.PUT,
                "http://coms-3090-034.class.las.iastate.edu:8080/courses/" + courseName + "/users/" + userID,
                userJSON,
                response -> {
                    Log.i("editUser", "User updated successfully => " + userJSON.toString());
                },
                error -> {
                    Log.e("volley error addCourseToUser", error.toString());
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        // Add the request to the queue
        VolleySingleton.getInstance(ctx).addToRequestQueue(putReq);
    }

    /**
     * Method to visit another user.
     * @param idOrEmail
     * @param ctx
     * @param act
     */
    public static void visitOtherUser(Object idOrEmail, Context ctx, Activity act) {
        if (idOrEmail instanceof Integer) {
            // If it's an Integer, treat it as a user ID
            int id = (Integer) idOrEmail;
            fetchUserById(id, ctx, act);
        } else if (idOrEmail instanceof String) {
            // If it's a String, treat it as an email
            String email = (String) idOrEmail;
            fetchUserByEmail(email, ctx, act);
        } else {
            throw new IllegalArgumentException("visitOtherUser expects an Integer (ID) or String (email).");
        }
    }

    /**
     * Method to fetch a user by their ID.
     * @param id
     * @param ctx
     * @param act
     */
    private static void fetchUserById(int id, Context ctx, Activity act) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                "http://coms-3090-034.class.las.iastate.edu:8080/users/" + id,
                null,
                response -> {
                    try {
                        if (response != null) {
                            HomeActivity.otherUserInfo = response;
                            HomeActivity.otherUserID = response.getInt("id");
                            Log.i("OTHER USER", response.toString());
                            act.startActivity(new Intent(act, OtherProfileActivity.class));
                        } else {
                            Toast.makeText(ctx, "Invalid user. Try again.", Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Log.e("ERROR", e.toString());
                    }
                },
                error -> {
                    Log.e("ERROR GETTING USER BY ID", error.toString());
                }
        );
        VolleySingleton.getInstance(ctx).addToRequestQueue(jsonObjReq);
    }

    /**
     * Method to fetch a user by their email.
     * @param email
     * @param ctx
     * @param act
     */
    private static void fetchUserByEmail(String email, Context ctx, Activity act) {
        StringRequest jsonObjReq = new StringRequest(
                Request.Method.GET,
                "http://coms-3090-034.class.las.iastate.edu:8080/users/getID/" + email,
                response -> {
                    Log.i("GET USER ID FROM EMAIL", response);
                    int id = Integer.parseInt(response.trim());
                    fetchUserById(id, ctx, act);
                },
                error -> {
                    Log.e("ERROR GETTING USER BY EMAIL", error.toString());
                }
        );
        VolleySingleton.getInstance(ctx).addToRequestQueue(jsonObjReq);
    }

    /**
     * Method to fetch posts for a user.
     * @param userID
     * @param ctx
     * @param postList
     */
    public static void fetchUserPosts(int userID, Context ctx, List<Post> postList, RecyclerView.Adapter<?> adapter, String email) {
        String GET_POSTS_URL = "http://coms-3090-034.class.las.iastate.edu:8080/posts/user/" + userID;

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, GET_POSTS_URL, null,
                response -> {
                    postList.clear();

                    for (int i = response.length() - 1; i >= 0; i--) {
                        try {
                            JSONObject postObject = response.getJSONObject(i);
                            String timestamp = postObject.optString("timestamp", "");
                            String message = postObject.optString("message", "");
                            String author = postObject.optString("author", "");
                            String authorEmail = postObject.optString("authorEmail", "");
                            int id = postObject.optInt("id", -1);
                            String imageBase64 = postObject.optString("image", "");
                            int likes = postObject.optInt("likes", 0);
                            int dislikes = postObject.optInt("dislikes", 0);

                            List<Comment> comments = new ArrayList<>();
                            JSONArray commentJSONArray = postObject.optJSONArray("comments");
                            if (commentJSONArray != null) {
                                for (int j = 0; j < commentJSONArray.length(); j++) {
                                    JSONObject commentObj = commentJSONArray.optJSONObject(j);
                                    if (commentObj != null) {
                                        String commentMessage = commentObj.optString("message", "");
                                        String commentTimestamp = commentObj.optString("timestamp", "");
                                        String commentAuthor = commentObj.optString("author", "");
                                        comments.add(new Comment(commentMessage, commentTimestamp, commentAuthor));
                                    }
                                }
                            }

                            Post post = new Post(author, authorEmail, timestamp, message, id, imageBase64, likes, dislikes, comments, false);
                            postList.add(post);

                        } catch (JSONException e) {
                            Log.e("ERROR GETTING POSTS", e.toString());
                        }
                    }

                    adapter.notifyDataSetChanged();
                },
                error -> {
                    Log.e("ERROR GETTING POSTS", error.toString());
                }
        );

        VolleySingleton.getInstance(ctx).addToRequestQueue(jsonArrayRequest);
    }

}
