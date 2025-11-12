package com.example.androidexample;

import android.content.Context;
import android.util.Log;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Cade N. Collison
 */
public class JsonObjRequester {
    /**
     * This method is an abstraction for the main activity to call and receive a JSON object response.
     *
     * @param url The url that well return a JSON object response.
     * @param textView The text view passed in from the main activity which will have its text changed
     *                 to the response received.
     * @param ctx The context of the app passed in from the main activity.
     */
    public static void requestJsonObj(String url, TextView textView, Context ctx) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("volley response", response.toString());
                        textView.setText(response.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("volley error", error.toString());
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                /* potential put methods */
                return headers;
            }

            public Map<String, String> getParam() {
                Map<String, String> params = new HashMap<>();
                /* potential put methods */
                return params;
            }
        };
        VolleySingleton.getInstance(ctx).addToRequestQueue(jsonObjReq);

        /* make text view visible */
        textView.setVisibility(TextView.VISIBLE);
    }
}
