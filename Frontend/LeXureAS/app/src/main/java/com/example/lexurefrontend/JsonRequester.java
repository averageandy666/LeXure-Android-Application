package com.example.lexurefrontend;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * File: JsonRequester.java
 *
 * Contains useful Json requests, POST, GET, DELETE etc.
 * @author Cade Collison
 * @author John Brittain
 * @date Febuary 25, 2025
 */
public class JsonRequester {

    public static int login(JSONObject user, Context ctx) {
        JsonObjectRequest jsonRequest = new JsonObjectRequest(
                Request.Method.POST,
                "http://coms-3090-034.class.las.iastate.edu:8080/users/login",
                user,
                response -> {
                    /* set static JSON obj to user JSON obj received from db */
                    HomeActivity.userInfo = response;
                    try {
                        /* set static id to user id received from db */
                        HomeActivity.userID = response.getInt("id");
                    } catch (JSONException e) {
                        Log.e("ERROR GETTING USER ID", e.toString());
                    }
                    //act.startActivity(new Intent(act, HomeActivity.class)); //to enable login without two step verification uncomment this line
                },
                error -> {
                    Log.e("LoginActivity", "Error: " + error.getMessage());

                    // Check if the error has a network response or not
                    if (error.networkResponse != null) {
                        Log.e("LoginActivity", "Status Code: " + error.networkResponse.statusCode);
                        Log.e("LoginActivity", "Response Body: " + new String(error.networkResponse.data));

                        Toast.makeText(ctx, "Wrong email/password. Try again.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(ctx, "Server error. Please try again.", Toast.LENGTH_LONG).show();
                    }
                });
        VolleySingleton.getInstance(ctx).addToRequestQueue(jsonRequest);

        return HomeActivity.userID;
    }

    public static void postReq(JSONObject jsonObj, String url, Context ctx) {
        JsonObjectRequest JsonReq = new JsonObjectRequest(
                Request.Method.POST, url, jsonObj,
                response -> {
                    Log.i("post req: ", url);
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

    public static void deleteReq(JSONObject jsonObj, String url, Context ctx) {
        JsonObjectRequest JsonReq = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                jsonObj,
                response -> {
                    Log.i("JsonReq", response.toString());
                },
                error -> {
                    Log.e("volley error while deleting user", error.toString());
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
