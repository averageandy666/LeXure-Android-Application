package com.example.androidexample;

import android.content.Context;
import android.util.Log;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Cade N. Collison
 */
public class JsonArrRequester {
    /**
     * This method is an abstraction for the main activty to be called which requests a JSON array
     * and sets the text for the text view passed in to the response.
     *
     * @param url The url that will return a JSON array.
     * @param textView The text view passed in from the main activity which will have it text set to
     *                 the response of the url.
     * @param ctx The context of the app passed in from the main activity.
     */
    public static void requestJsonArr(String url, TextView textView, Context ctx) {
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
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
                /* possible put methods */
                return headers;
            }

            @Override
            public Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                /* possible put methods */
                return params;
            }
        };

        VolleySingleton.getInstance(ctx).addToRequestQueue(jsonArrReq);

        /* make text view visible */
        textView.setVisibility(TextView.VISIBLE);
    }
}
