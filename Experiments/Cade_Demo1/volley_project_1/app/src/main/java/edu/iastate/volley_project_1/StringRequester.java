package edu.iastate.volley_project_1;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Cade N. Collison
 */
public class StringRequester {
    /**
     * This method is an abstraction of of the logic required for making a string request for the MainActivity
     *
     * @param URL       The URL address of the string
     * @param textView  The TextVIew object containing th image
     * @param ctx       Application context provided from MainActivity
     */
    public static void requestString(String URL, TextView textView, Context ctx) {
        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        textView.setText(response.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("volley string error", error.toString());
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                return headers;
            }
            @Override
            public Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                return params;
            }
        };
        VolleySingleton.getInstance(ctx).addToRequestQueue(stringRequest);

        /* set text view to visible as it is "gone" */
        textView.setVisibility(View.VISIBLE);
    }
}
