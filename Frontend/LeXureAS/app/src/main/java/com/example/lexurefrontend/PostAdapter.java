package com.example.lexurefrontend;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.graphics.Bitmap;

import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

/**
 * PostAdapter.java
 *
 * Binds post data to the post_item view in a RecyclerView.
 * @author John Brittain
 * @date March 3, 2025
 */
public class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {

    private List<Post> postList; // List to hold data for posts
    private OnItemClickListener clickListener;
    private Context context;

    public PostAdapter(List<Post> postList) {
        this.postList = postList;
    }

    /**
     * Constructor to initialize the PostAdapter with the list of posts.
     *
     * @param postList List of posts to be displayed in the RecyclerView
     */
    public PostAdapter(List<Post> postList, Context context, OnItemClickListener clickListener) {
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
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.post_item, parent, false);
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
            Bitmap decodedImage = ImageHelper.decodeBase64ToBitmap(base64Image);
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

        // Update button color based on like/dislike status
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

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    /**
     * ViewHolder class to hold the views for each post item in the RecyclerView.
     * This class is responsible for binding the data to the views inside each post item.
     */
    public static class PostViewHolder extends RecyclerView.ViewHolder {

        // Declare views for username, timestamp, and content
        TextView username, timestamp, content, likes, dislikes;
        ImageButton likeButton, dislikeButton, commentButton, sendCommentButton;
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
        public PostViewHolder(View itemView, OnItemClickListener clickListener) {
            super(itemView);
            // Initialize views
            username = itemView.findViewById(R.id.post_username);
            timestamp = itemView.findViewById(R.id.post_timestamp);
            content = itemView.findViewById(R.id.post_content);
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

    public void showComments(int position) {
        // Get the post at the given position
        Post post = postList.get(position);
    }

}
