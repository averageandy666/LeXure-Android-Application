package edu.iastate.volley_proj_2;

import android.content.Context;
import android.graphics.Bitmap;
import android.media.Image;
import android.util.Log;
import android.widget.ImageView;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.ImageRequest;

public class Imager {
    public static void initializeImage(String URL, ImageView imageView, Context ctx) {
        ImageRequest imgReq = new ImageRequest(
                URL,
                /* suggested lambda function for overriding onResponse */
                (Response.Listener<Bitmap>) response -> {
                    imageView.setImageBitmap(response);
                },
                0,
                0,
                ImageView.ScaleType.FIT_XY,
                Bitmap.Config.RGB_565,
                /* suggested lambda function for overriding onErrorResponse */
                (Response.ErrorListener) error -> {
                    Log.e("volley error", error.toString());
                }
        );
        VolleySingleton.getInstance(ctx).addToRequestQueue(imgReq);
    }
}
