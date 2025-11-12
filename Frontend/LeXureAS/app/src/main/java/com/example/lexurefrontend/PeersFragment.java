package com.example.lexurefrontend;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * File: PeersFragment.java
 *
 * Fragment which displays a list of friends
 * @author John Brittain
 * @date March 17, 2025
 */
public class PeersFragment extends Fragment {
    private static final String ARG_USER_ID = "user_id";
    private FriendAdapter.OnItemClickListener clickListener;

    public PeersFragment() {
        // Required empty public constructor
    }

    public static PeersFragment newInstance(int userId) {
        PeersFragment fragment = new PeersFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_USER_ID, userId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Inflate the layout first
        View view = inflater.inflate(R.layout.fragment_peers, container, false);

        int userId;
        if (getArguments() != null) {
            userId = getArguments().getInt(ARG_USER_ID, HomeActivity.userID);
        } else {
            userId = HomeActivity.userID;
        }

        // Initialize RecyclerView for displaying friends
        RecyclerView friendListRecyclerView = view.findViewById(R.id.peers_recyclerview);
        friendListRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize the list of friends and set up the adapter
        List<Friend> friendList = new ArrayList<>();

        FriendAdapter.OnItemClickListener clickListener = position -> {
            Friend clickedFriend = friendList.get(position);
            onFriendClick(clickedFriend);
        };

        FriendAdapter friendAdapter = new FriendAdapter(friendList, clickListener);
        friendListRecyclerView.setAdapter(friendAdapter);

        // Fetch friend data
        getFriends(friendList, friendAdapter, userId);

        return view;
    }

    /**
     * Method to retrieve the list of friends from the server
     */
    private void getFriends(List<Friend> friendList, FriendAdapter friendAdapter, int userId) {
        String url = "http://coms-3090-034.class.las.iastate.edu:8080/friends/" + userId;

        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    friendList.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject friendJSON = response.getJSONObject(i);
                            String firstName = friendJSON.getString("firstName");
                            int friendID = friendJSON.getInt("id");
                            String role = friendJSON.getString("role");

                            Friend friend = new Friend(friendID, firstName, role);
                            friendList.add(friend);

                        } catch (JSONException e) {
                            Log.e("ERROR WHILE GETTING FRIENDS", e.toString());
                        }
                    }
                    // Notify adapter of changes
                    friendAdapter.notifyDataSetChanged();
                },
                error -> {
                    Log.e("ERROR GETTING FRIENDS", error.toString());
                }
        );

        // Use getContext() instead of getApplicationContext() in Fragment
        Volley.newRequestQueue(requireContext()).add(jsonArrReq);
    }

    /**
     * Handles friend item clicks
     */
    private void onFriendClick(Friend friend) {
       Log.d("Friend Clicked", "Friend ID: " + friend.getID());
       UserHelper.visitOtherUser(friend.getID(), getContext(), getActivity());
    }
}
