package com.example.lexurefrontend;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.widget.ImageView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import okio.ByteString;

/**
 * File: ImageHelper.java
 *
 * ImageHelper class contains helpful methods for working with images: upload, decode, encode, etc.
 * @author John Brittain
 * @date April 28, 2025
 */
public class ImageHelper {

    /**
     * Resizes a Bitmap to the dimensions of an ImageView and updates the ImageView.
     *
     * Note: This method does not return the resized Bitmap because resizing is done asynchronously.
     *
     * @param bitmap The Bitmap to resize.
     * @param imageView The ImageView to fit the Bitmap into.
     */
    public static void resizeBitmapToFitImageView(Bitmap bitmap, ImageView imageView) {
        imageView.post(() -> {
            int targetWidth = imageView.getWidth();
            int targetHeight = imageView.getHeight();

            if (targetWidth > 0 && targetHeight > 0) {
                Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, false);
                imageView.setImageBitmap(resizedBitmap);
            } else {
                Log.e("ImageHelper", "Invalid ImageView dimensions: " + targetWidth + "x" + targetHeight);
            }
        });
    }

    /**
     * Encodes a Bitmap image into a Base64 String.
     *
     * @param bitmap The Bitmap to encode.
     * @return A Base64-encoded String representing the image.
     */
    public static String encodeImageToBase64(Bitmap bitmap) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream);
        byte[] imageBytes = outputStream.toByteArray();
        return Base64.encodeToString(imageBytes, Base64.NO_WRAP);
    }

    public static byte[] encodeImageToByteArray(Bitmap bitmap) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream);
        return outputStream.toByteArray();
    }

    /**
     * Decodes a Base64 String into a Bitmap.
     *
     * @param base64String The Base64-encoded String to decode.
     * @return A Bitmap, or null if decoding fails.
     */
    public static Bitmap decodeBase64ToBitmap(String base64String) {
        try {
            byte[] decodedBytes = Base64.decode(base64String, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        } catch (Exception e) {
            Log.e("ImageHelper", "Failed to decode Base64 string.", e);
            return null;
        }
    }

    public static Bitmap decodeByteArrayToBitmap(byte[] byteArray) {
        try {
            return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
        } catch (Exception e) {
            Log.e("ImageHelper", "Failed to decode Base64 string.", e);
            return null;
        }
    }


    /**
     * Loads an image from a URL and sets it into an ImageView.
     *
     * @param context The Context for Volley.
     * @param url The URL of the image.
     */
    public static void loadImageFromUrl(Context context, String url, ImageView targetView) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        String base64Image = response.optString("image", "");
                        Bitmap bitmap = decodeBase64ToBitmap(base64Image);
                        targetView.setImageBitmap(bitmap);
                    } catch (Exception e) {
                        Log.e("ImageHelper", "Error decoding image", e);
                    }
                },
                error -> Log.e("ImageHelper", "Failed to load image: " + error.toString())
        );

        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }

    /**
     * Uploads a Base64-encoded image to a server using a POST request.
     *
     * @param context The Context for Volley.
     * @param base64Image The Base64-encoded image string.
     * @param url The URL to POST the image to.
     */
    public static void uploadImage(Context context, String base64Image, String url) {
        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("image", base64Image);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    requestBody,
                    response -> Log.d("ImageHelper", "Image uploaded successfully: " + response.toString()),
                    error -> Log.e("ImageHelper", "Image upload failed: " + error.toString())
            );

            VolleySingleton.getInstance(context).addToRequestQueue(request);
        } catch (Exception e) {
            Log.e("ImageHelper", "Failed to create upload request", e);
        }
    }

    /**
     * Converts a URI to a Bitmap.
     *
     * @param context The context used to access content resolver.
     * @param uri The URI of the image.
     * @return The Bitmap representation of the image, or null if an error occurs.
     */
    public static Bitmap getBitmapFromUri(Context context, Uri uri) {
        try {
            // Get the bitmap from the URI using the content resolver
            return MediaStore.Images.Media.getBitmap(context.getContentResolver(), uri);
        } catch (IOException e) {
            Log.e("ImageHelper", "Error converting URI to Bitmap", e);
            return null;
        }
    }


}
