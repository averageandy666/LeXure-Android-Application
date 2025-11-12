package com.example.lexurefrontend;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import org.json.JSONException;
import java.util.ArrayList;
import java.util.List;

/**
 * PostFragment.java
 *
 * Displays the user's posts in a RecyclerView
 * @author John Brittain
 * @date 4/24/2025
 */
public class PostsFragment extends Fragment {
    private static final String ARG_USER_ID = "user_id";
    private PostAdapter postAdapter;


    public PostsFragment() {
        // Required empty public constructor
    }

    /**
     * Creates a new instance of the fragment with the specified user ID.
     * @param userId
     * @return
     */
    public static PostsFragment newInstance(int userId) {
        PostsFragment fragment = new PostsFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_USER_ID, userId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_posts, container, false);

        int userId;
        if (getArguments() != null) {
            userId = getArguments().getInt(ARG_USER_ID, HomeActivity.userID);
        } else {
            userId = HomeActivity.userID;
        }

        // Initialize RecyclerView
        RecyclerView postFeedRecyclerView = view.findViewById(R.id.posts_recyclerview);
        postFeedRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize post list
        List<Post> postList = new ArrayList<>();

        // Set adapter and fetch posts depending on user
        try {
            if (userId == HomeActivity.userID) {
                PostEditAdapter postAdapter = new PostEditAdapter(postList, getContext(), position -> {}); // Use PostEditAdapter for the current user
                postFeedRecyclerView.setAdapter(postAdapter);
                UserHelper.fetchUserPosts(userId, getContext(), postList, postAdapter, getUserInfo(userId));
            } else {
                postAdapter = new PostAdapter(postList, getContext(), position -> {});
                postFeedRecyclerView.setAdapter(postAdapter);
                UserHelper.fetchUserPosts(userId, getContext(), postList, postAdapter, getUserInfo(userId));
            }
        } catch (JSONException e) {
            Log.e("ERROR GETTING POSTS", e.toString());
        }

        return view;  // Return the inflated view
    }

    /**
     * Gets the user's email based on their ID.
     * @param id
     * @return
     * @throws JSONException
     */
    private String getUserInfo(int id) throws JSONException {
        if (id == HomeActivity.userID) {
            return HomeActivity.userInfo.getString("email");
        } else if (id == HomeActivity.otherUserID && HomeActivity.otherUserInfo != null) {
            return HomeActivity.otherUserInfo.getString("email");
        } else {
            return "";
        }
    }
}

