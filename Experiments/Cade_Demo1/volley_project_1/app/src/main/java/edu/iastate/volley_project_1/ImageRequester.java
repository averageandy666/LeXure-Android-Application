package edu.iastate.volley_project_1;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import android.widget.ImageView;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.ImageRequest;

/**
 * @author Cade N. Collison
 */
public class ImageRequester {
    /**
     * This method is an abstraction of of the logic required for making an image request for the MainActivity
     *
     * @param URL       The URL address of the image
     * @param imgView   The ImageVIew object containing th image
     * @param ctx       Application context provided from MainActivity
     */
    public static void requestImage(String URL, ImageView imgView, Context ctx) {
        ImageRequest imageRequest = new ImageRequest(
                URL,
                new Response.Listener<Bitmap>() {
                    @Override
                    public void onResponse(Bitmap response) {
                        imgView.setImageBitmap(response);
                    }
                },
                0,
                0,
                ImageView.ScaleType.FIT_XY,
                Bitmap.Config.RGB_565,

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("volley error", error.toString());
                    }
                }
        );
        VolleySingleton.getInstance(ctx).addToRequestQueue(imageRequest);

        /* make image view visible since it starts as "gone" */
        imgView.setVisibility(ImageView.VISIBLE);
    }
}
