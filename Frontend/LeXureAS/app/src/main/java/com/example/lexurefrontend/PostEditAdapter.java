package com.example.lexurefrontend;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PostAdapterEdit.java
 *
 * Binds post data to the post_item_edit view in a RecyclerView
 * @author John Brittain
 * @date March 3, 2025
 */
public class PostEditAdapter extends RecyclerView.Adapter<PostEditAdapter.PostViewHolder> {

    private List<Post> postList; // List to hold data for posts

    private PostAdapter.OnItemClickListener clickListener;

    private Context context;

    /**
     * Constructor to initialize the PostAdapter with the list of posts.
     *
     * @param postList List of posts to be displayed in the RecyclerView
     */
    public PostEditAdapter(List<Post> postList) {

        this.postList = postList;
    }

    /**
     * Constructor to initialize the PostAdapter with the list of posts.
     *
     * @param postList List of posts to be displayed in the RecyclerView
     */
    public PostEditAdapter(List<Post> postList, Context context, PostAdapter.OnItemClickListener clickListener) {
        this.postList = postList;
        this.clickListener = clickListener;
        this.context = context;
    }

    /**
     * Creates a new ViewHolder for a post item.
     * This method inflates the post_item layout and returns the ViewHolder.
     *
     * @param parent   The parent ViewGroup that the new view will be added to
     * @param viewType The type of view to create
     * @return A new ViewHolder that holds the post item layout
     */
    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the post_item layout
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.post_item_edit, parent, false);
        return new PostViewHolder(view, clickListener);
    }

    /**
     * Binds the data from the post at the given position to the views inside the ViewHolder.
     *
     * @param holder   The ViewHolder that holds the views for the current post item
     * @param position The position of the post in the list
     */
    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        // Get the post at the given position
        Post post = postList.get(position);

        // Set the data for username, timestamp, and content
        holder.username.setText(post.getAuthor());
        holder.timestamp.setText(post.getTimestamp());
        holder.content.setText(post.getContent());
        holder.likes.setText(String.valueOf(post.getLikes()));
        holder.dislikes.setText(String.valueOf(post.getDislikes()));

        holder.commentsRecycler.setLayoutManager(new LinearLayoutManager(context));
        holder.commentsRecycler.setAdapter(new CommentAdapter(post.getCommentsList()));

        // Check if there's a base64-encoded image string, and decode it if it exists
        String base64Image = post.getImage();
        if (base64Image != null && !base64Image.isEmpty()) {
            holder.postImage.setVisibility(View.VISIBLE); // Show the ImageView if there's an image
            Bitmap decodedImage = decodeBase64ToBitmap(base64Image);
            if (decodedImage != null) {
                holder.postImage.setImageBitmap(decodedImage);
            } else {
                // Handle invalid or empty image data
                holder.postImage.setVisibility(View.GONE);
            }
        } else {
            // If no base64 string is present, hide the ImageView
            holder.postImage.setVisibility(View.GONE);
        }

        if (post.isliked) {
            if (holder.likeButton != null) {
                holder.likeButton.setColorFilter(ContextCompat.getColor(context, R.color.red));
            }
        } else {
            if (holder.likeButton != null) {
                holder.likeButton.setColorFilter(ContextCompat.getColor(context, R.color.gray));
            }
        }

        if (post.isdisliked) {
            if (holder.dislikeButton != null) {
                holder.dislikeButton.setColorFilter(ContextCompat.getColor(context, R.color.angry_red));
            }
        } else {
            if (holder.dislikeButton != null) {
                holder.dislikeButton.setColorFilter(ContextCompat.getColor(context, R.color.gray));
            }
        }

        // Set click listener for the edit button
        holder.editButton.setOnClickListener(v -> {
            showEditPostPopupMenu(v, post);
        });

        // Set click listeners for like, dislike, and comment buttons
        holder.likeButton.setOnClickListener(v -> {
            String likeURL = "http://coms-3090-034.class.las.iastate.edu:8080/posts/" + post.getPostID() + "/like/" + HomeActivity.userID;
            JsonRequester.postReq(null, likeURL, context);

            if (!post.isliked) {
                post.isliked = true;
                post.isdisliked = false;
                post.setLikes(post.getLikes() + 1);
                post.setDislikes(post.getDislikes() - 1);

                if (post.getDislikes() < 0){
                    post.setDislikes(0);
                }

                notifyDataSetChanged();
            }
        });

        holder.dislikeButton.setOnClickListener(v -> {
            String dislikeURL = "http://coms-3090-034.class.las.iastate.edu:8080/posts/" + post.getPostID() + "/dislike/" + HomeActivity.userID;
            JsonRequester.postReq(null, dislikeURL, context);

            if (!post.isdisliked) {
                post.isdisliked = true;
                post.isliked = false;
                post.setLikes(post.getLikes() - 1);
                post.setDislikes(post.getDislikes() + 1);

                if (post.getLikes() < 0){
                    post.setLikes(0);
                }

                notifyDataSetChanged();
            }
        });

        holder.commentButton.setOnClickListener(v -> {
            // Handle comment button click
            post.setCommentVisibility(!post.getCommentVisibility());
            notifyDataSetChanged();
            holder.commentSection.setVisibility(
                    post.getCommentVisibility() ? View.VISIBLE : View.GONE
            );

            holder.sendCommentButton.setOnClickListener(v1 -> {
                String comment = holder.commentInput.getText().toString();
                String timestamp = "";

                if(!comment.isEmpty()){
                    String commentURL = "http://coms-3090-034.class.las.iastate.edu:8080/posts/" + post.getPostID() + "/comment/" + HomeActivity.userID;

                    JSONObject newComment = new JSONObject();
                    try {
                        newComment.put("timestamp", timestamp);
                        newComment.put("message", comment);
                        JsonRequester.postReq(newComment, commentURL, context);
                    } catch (JSONException e) {
                        Log.e("error making post", e.toString());
                    }

                    Comment newComment1 = new Comment(comment, timestamp, HomeActivity.userInfo.optString("username", ""));
                    post.getCommentsList().add(newComment1);
                    holder.commentInput.setText("");
                    notifyItemChanged(position);
                }

            });
        });
    }

    /**
     * Returns the number of items in the post list.
     *
     * @return The number of posts in the list
     */
    @Override
    public int getItemCount() {

        return postList.size(); // Return size of post list
    }

    /**
     * ViewHolder class to hold the views for each post item in the RecyclerView.
     * This class is responsible for binding the data to the views inside each post item.
     */
    public static class PostViewHolder extends RecyclerView.ViewHolder {

        // Declare views for username, timestamp, and content
        TextView username, timestamp, content, likes, dislikes;
        ImageButton editButton,likeButton, dislikeButton, commentButton, sendCommentButton;
        RecyclerView commentsRecycler;
        LinearLayout commentSection;
        EditText commentInput;
        ImageView postImage;


        /**
         * Constructor for the PostViewHolder.
         * Initializes the views inside the post item layout.
         *
         * @param itemView The root view of the post item layout
         */
        public PostViewHolder(View itemView, PostAdapter.OnItemClickListener clickListener) {
            super(itemView);
            // Initialize views
            username = itemView.findViewById(R.id.post_username);
            timestamp = itemView.findViewById(R.id.post_timestamp);
            content = itemView.findViewById(R.id.post_content);
            editButton = itemView.findViewById(R.id.post_edit_button);
            likes = itemView.findViewById(R.id.post_like_count);
            dislikes = itemView.findViewById(R.id.post_dislike_count);
            likeButton = itemView.findViewById(R.id.post_like_button);
            dislikeButton = itemView.findViewById(R.id.post_dislike_button);
            postImage = itemView.findViewById(R.id.post_image);

            commentButton = itemView.findViewById(R.id.post_comment_button);
            commentsRecycler = itemView.findViewById(R.id.comments_recycler_view);
            commentSection = itemView.findViewById(R.id.comment_section);
            sendCommentButton = itemView.findViewById(R.id.comment_send_button);
            commentInput = itemView.findViewById(R.id.comment_input);

            itemView.setOnClickListener(v -> {
                clickListener.onItemClick(getBindingAdapterPosition());
            });
        }
    }

    /**
     * Displays a PopupMenu with options to edit or delete a post.
     *
     * @param view The view that was clicked to show the PopupMenu
     * @param post The post that the user wants to edit or delete
     */
    private void showEditPostPopupMenu(View view, Post post) {
        Context context = view.getContext();

        PopupMenu popupMenu = new PopupMenu(context, view);
        popupMenu.getMenuInflater().inflate(R.menu.post_edit_menu, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.edit_post) {
                editPost(post, context);  // Call method to edit the post
                return true;
            } else if (item.getItemId() == R.id.delete_post) {
                deletePost(post, context);  // Call method to delete the post
                return true;
            } else {
                return false;
            }
        });

        popupMenu.show();
    }

    /**
     * Deletes the specified post from the list and sends a DELETE request to the server.
     *
     * @param post    The post to be deleted
     * @param context The context in which the request is being made
     */
    private void deletePost(Post post, Context context) {
        String DELETEPOSTURL = "http://coms-3090-034.class.las.iastate.edu:8080/posts/" + post.getPostID();
        Log.i("PostAdapter", "Deleting post with ID: " + post.getPostID());

        JsonRequester.deleteReq(new JSONObject(), DELETEPOSTURL, context);
        postList.remove(post);
        notifyDataSetChanged();
    }

    /**
     * Displays a dialog to edit the content of the specified post.
     * If the content is updated, a PUT request is sent to the server to update the post.
     *
     * @param post    The post to be edited
     * @param context The context in which the dialog is displayed
     */
    private void editPost(Post post, Context context) {
        String EDITPOSTURL = "http://coms-3090-034.class.las.iastate.edu:8080/posts/" + post.getPostID();
        Log.i("PostAdapter", "Editing post with ID: " + post.getPostID());

        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        // Set the title of the dialog
        builder.setTitle("Edit Post");

        // Create an EditText to allow the user to edit the content
        final EditText editText = new EditText(context);
        editText.setText(post.getContent()); // Set the current post content as default text
        builder.setView(editText);

        // Set the positive button to save changes
        builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Get the new content from the EditText
                String updatedContent = editText.getText().toString().trim();

                if (!updatedContent.isEmpty()) {
                    JSONObject updatedPost = new JSONObject();
                    try{
                        updatedPost.put("message", updatedContent);

                        JsonObjectRequest putReq = new JsonObjectRequest(
                                Request.Method.PUT,
                                EDITPOSTURL,updatedPost,
                                new Response.Listener<JSONObject>() {
                                    @Override
                                    public void onResponse(JSONObject response) {
                                        Log.i("editUser", "User updated successfully: " + response.toString());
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
                            public Map<String, String> getHeaders() throws AuthFailureError {
                                Map<String, String> headers = new HashMap<>();
                                headers.put("Content-Type", "application/json");
                                return headers;
                            }
                        };

                        // Add the request to the queue
                        VolleySingleton.getInstance(context).addToRequestQueue(putReq);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(context, "Post content cannot be empty!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Set the negative button to cancel the edit
        builder.setNegativeButton("Cancel", null);

        //Show the dialog
        builder.show();

    }

    public static Bitmap decodeBase64ToBitmap(String base64String) {
        try {
            byte[] decodedBytes = Base64.decode(base64String, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}

