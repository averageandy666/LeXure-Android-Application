package com.example.lexurefrontend;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.widget.AppCompatImageButton;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import androidx.appcompat.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * HomeFragment.java
 *
 * displays the home page of the application, which includes a feed of posts from all users.
 * Users can refresh the feed, create a new post, and search for specific posts.
 * This fragment handles the fetching, displaying, and creating of posts.
 *
 * @author John Brittain
 * @author Cade Collison
 * @date February 12, 2025
 */
public class HomeFragment extends Fragment {

    private SwipeRefreshLayout swipeRefreshLayout;  // Layout to enable pull-to-refresh functionality
    private PostAdapter postAdapter;  // Adapter to bind posts to the RecyclerView
    private List<Post> postList;  // List holding the posts to display
    private RequestQueue requestQueue;  // Volley RequestQueue for making network requests

    private SearchView searchBar;  // Search bar for searching posts

    /**
     * Default constructor for HomeFragment.
     */
    public HomeFragment() {
        // Required empty public constructor
    }

    /**
     * Called when the fragment's view is being created.
     * This method initializes the view components, sets up the RecyclerView and its adapter,
     * and starts the process of fetching posts from the server.
     *
     * @param inflater           The LayoutInflater object to inflate the view.
     * @param container          The container that the fragment's UI will be attached to.
     * @param savedInstanceState The saved state of the fragment.
     * @return The root view for the fragment.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the fragment layout
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Initialize the SwipeRefreshLayout
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);

        // Initialize RecyclerView
        // RecyclerView to display the post feed
        RecyclerView postFeedRecyclerView = view.findViewById(R.id.home_post_feed_recyclerview);
        postFeedRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize the list of posts (this could be dynamic data)
        postList = new ArrayList<>();
        postAdapter = new PostAdapter(postList, getContext(), position -> {
            Post post = postList.get(position);
            Log.i("EMAIL", post.getEmail());
            UserHelper.visitOtherUser(post.getEmail(), getContext(), (HomeActivity) getActivity());
        });
        postFeedRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        postFeedRecyclerView.setAdapter(postAdapter);

        // Initialize the "Create Post" button
        // Button to trigger post creation
        AppCompatImageButton createPostButton = view.findViewById(R.id.home_create_post_button);

        // Set an onClickListener to handle post creation
        createPostButton.setOnClickListener(v -> showCreatePostDialog());

        //Initialize the search bar
        searchBar = view.findViewById(R.id.home_search_bar);
        searchBar.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (!query.isEmpty()) {
                    searchUsers(query);
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });



        // Initialize Volley RequestQueue
        requestQueue = Volley.newRequestQueue(getContext());

        // Fetch posts from the server
        fetchPosts();

        swipeRefreshLayout.setOnRefreshListener(() -> {
            // When user swipes to refresh, fetch the posts again
            fetchPosts();
        });

        return view;
    }

    /**
     * Displays a dialog to create a new post.
     * The dialog contains an EditText for entering the post content.
     * If the user clicks "Post", the content is sent to the server to create a new post.
     */
    private void showCreatePostDialog() {
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View dialogView = inflater.inflate(R.layout.dialog_create_post, null);

        EditText editTextPostContent = dialogView.findViewById(R.id.editTextPostContent);
        ImageView imagePreview = dialogView.findViewById(R.id.imagePreview);
        ImageButton buttonUploadImage = dialogView.findViewById(R.id.dialog_add_file);

        final Bitmap[] selectedImageBitmap = {null};

        // Create custom title TextView
        TextView title = new TextView(getContext());
        title.setText("Create a Post");
        title.setPadding(32, 32, 32, 32);
        title.setTextSize(20);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(ContextCompat.getColor(getContext(), R.color.light));
        title.setGravity(Gravity.CENTER);

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setCustomTitle(title)
                .setView(dialogView)
                .setPositiveButton("Post", (d, which) -> {
                    String postContent = editTextPostContent.getText().toString().trim();

                    if (postContent.isEmpty()) {
                        Toast.makeText(getContext(), "Post content cannot be empty!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String base64Image = "";
                    if (selectedImageBitmap[0] != null) {
                        base64Image = ImageHelper.encodeImageToBase64(selectedImageBitmap[0]);
                    }

                    addNewPost(postContent, base64Image);

                })
                .setNegativeButton("Cancel", null)
                .create(); // Don't show yet

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.color.dark2);
        }

        dialog.show();

        int lightBlue = ContextCompat.getColor(getContext(), R.color.light_blue);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(lightBlue);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(lightBlue);

        dialog.show();

        buttonUploadImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, REQUEST_IMAGE_PICK);
        });

        this.imagePreview = imagePreview;
        this.selectedImageBitmap = selectedImageBitmap;
    }

    /**
     * Creates a new post and sends it to the server.
     * The post is created with the current user's information, timestamp, and message content.
     *
     * @param content The content of the post to be added.
     * @param base64Image The base64-encoded image data of the post, if any.
     */
    private void addNewPost(String content, String base64Image) {

        // Get the first name from the user JSON object
        String firstname = "";
        try {
            firstname = HomeActivity.userInfo.get("firstName").toString();
        } catch (JSONException e) {
            Log.e("error getting firstname", e.toString());
        }

        String lastname = "";
        try {
            lastname = HomeActivity.userInfo.get("lastName").toString();
        } catch (JSONException e) {
            Log.e("error getting lastname", e.toString());
        }

        String userID = "";
        try {
            userID = HomeActivity.userInfo.get("id").toString();
        } catch (JSONException e) {
            Log.e("error getting id", e.toString());
        }

        String email = "";
        try {
            email = HomeActivity.userInfo.getString("email");
        } catch (JSONException e) {
            Log.e("ERROR GETTING EMAIL", e.toString());
        }

        String username = firstname + " " + lastname;
        String POSTADD_URL = HomeActivity.URL + "/posts/add/" + userID;
        String timestamp = getCurrentTimestamp();

        Log.i("Message", content);

        // Create new post as a JSON object and send it via a POST request
        JSONObject newPost = new JSONObject();
        try {
            newPost.put("timestamp", timestamp);
            newPost.put("message", content);
            if (!base64Image.isEmpty()) {
                newPost.put("image", base64Image);
            }
            JsonRequester.postReq(newPost, POSTADD_URL, getContext());
        } catch (JSONException e) {
            Log.e("error making post", e.toString());
        }
    }

    /**
     * Fetches posts from the server and updates the post feed.
     * The posts are fetched via a GET request and added to the list.
     */
    private void fetchPosts() {
        String GET_POSTS_URL = "http://coms-3090-034.class.las.iastate.edu:8080/posts";

        // Create a JsonArrayRequest to fetch the posts
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, GET_POSTS_URL, null,
                response -> {
                    Log.i("POSTS", response.toString());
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
                                        String commentAuthor = commentObj.optString("author","");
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


                    // Notify the adapter to update the RecyclerView
                    postAdapter.notifyDataSetChanged();
                    swipeRefreshLayout.setRefreshing(false);
                },
                error -> {
                    Toast.makeText(getContext(), "Failed to fetch posts", Toast.LENGTH_SHORT).show();
                }
        );

        // Add the request to the request queue
        requestQueue.add(jsonArrayRequest);
    }

    /**
     * Gets the current timestamp in the format "yyyy-MM-dd hh:mm:ssa".
     * This timestamp is used when creating a new post.
     *
     * @return The current timestamp.
     */
    private String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ssa");
        return sdf.format(new Date());
    }

    private static final int REQUEST_IMAGE_PICK = 1;
    private ImageView imagePreview;
    private Bitmap[] selectedImageBitmap;

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_PICK && resultCode == Activity.RESULT_OK && data != null) {
            try {
                Uri selectedImageUri = data.getData();
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), selectedImageUri);
                ImageHelper.resizeBitmapToFitImageView(bitmap, imagePreview);

                selectedImageBitmap[0] = bitmap;

                imagePreview.setVisibility(View.VISIBLE);
                imagePreview.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(getContext(), "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }


    /**
     * Searches for users based on the given query.
     * @param query
     */
    private void searchUsers(String query) {
        String SEARCH_USERS_URL = HomeActivity.URL + "/user/search/" + query;

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, SEARCH_USERS_URL, null,
                response -> {
                    Log.i("USER_SEARCH", response.toString());
                    List<User> searchResults = new ArrayList<>();

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject userObject = response.getJSONObject(i);
                            String username = userObject.optString("username", "");
                            String email = userObject.optString("email", "");
                            int id = userObject.optInt("id", -1);

                            User user = User.builder()
                                    .id(id)
                                    .username(username)
                                    .email(email)
                                    .build();


                            searchResults.add(user);

                        } catch (JSONException e) {
                            Log.e("USER_SEARCH_ERROR", e.toString());
                        }
                    }

                    showSearchResults(searchResults, searchBar);
                },
                error -> {
                    Log.e("USER_SEARCH_FAIL", error.toString());
                    Toast.makeText(getContext(), "Failed to search users", Toast.LENGTH_SHORT).show();
                }
        );

        requestQueue.add(jsonArrayRequest);
    }

    /**
     * Shows a dialog with the user search results, showing user items
     * @param users
     * @param anchorView search results are anchored to the search bar
     */
    private void showSearchResults(List<User> users, View anchorView) {
        if (users.isEmpty()) {
            Toast.makeText(getContext(), "No users found.", Toast.LENGTH_SHORT).show();
            return;
        }
        PopupMenu popupMenu = new PopupMenu(getContext(), anchorView);  // anchorView to the searchbar

        // Add the user items to the popup menu
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            popupMenu.getMenu().add(0, i, i, user.getUsername() + " (" + user.getEmail() + ")");
        }

        // When user is clicked on, visit the user's profile
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int index = item.getItemId();
                User selectedUser = users.get(index);
                // Visit the selected user's profile
                UserHelper.visitOtherUser(selectedUser.getEmail(), getContext(), (HomeActivity) getActivity());
                return true;
            }
        });

        popupMenu.show();
    }



}