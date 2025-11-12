package com.example.lexurefrontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class FriendsFragment extends Fragment {
    private RecyclerView friendsRecyclerView;
    private RecyclerView requestsRecyclerView;
    private List<Friend> friendsList;
    private List<FriendRequest> requestsList;
    private FriendAdapter friendAdapter;
    private View friendsBar;
    private View requestsBar;
    private FriendRequestAdapter requestAdapter;
    private SwipeRefreshLayout requestsSwipeRefresh;

    public FriendsFragment() { /* Required empty public constructor */ }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (HomeActivity.userInfo == null) { startActivity(new Intent(getContext(), LoginActivity.class)); }

        View view = inflater.inflate(R.layout.fragment_friends, container, false);

        SwipeRefreshLayout friendsSwipeRefresh = view.findViewById(R.id.friends_swipe_refresh);
        requestsSwipeRefresh = view.findViewById(R.id.requests_swipe_refresh);

        TextView friendsClickable = view.findViewById(R.id.friends_header_friends);
        TextView requestsClickable = view.findViewById(R.id.friends_header_requests);
        friendsBar = view.findViewById(R.id.friends_selected);
        requestsBar = view.findViewById(R.id.requests_selected);

        friendsClickable.setOnClickListener(v -> {
            friendsRecyclerView.setVisibility(View.VISIBLE);
            friendsBar.setVisibility(View.VISIBLE);
            requestsRecyclerView.setVisibility(View.INVISIBLE);
            requestsBar.setVisibility(View.INVISIBLE);
            getFriends(friendsList, friendAdapter);
        });

        requestsClickable.setOnClickListener(v -> {
            requestsRecyclerView.setVisibility(View.VISIBLE);
            requestsBar.setVisibility(View.VISIBLE);
            friendsRecyclerView.setVisibility(View.INVISIBLE);
            friendsBar.setVisibility(View.INVISIBLE);
            getFriendRequests();
        });

        friendsRecyclerView = view.findViewById(R.id.friend_recycler_view);
        friendsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        requestsRecyclerView = view.findViewById(R.id.requests_recycler_view);
        requestsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        friendsList = new ArrayList<>();
        friendAdapter = new FriendAdapter(friendsList, position -> {
            Friend friend = friendsList.get(position);
            Log.i("click", String.valueOf(friend.getID()));
            UserHelper.visitOtherUser(friend.getID(), getContext(), getActivity());
        });

        requestsList = new ArrayList<>();
        requestAdapter = new FriendRequestAdapter(requestsList, position -> {
            FriendRequest friendRequest = requestsList.get(position);
        });

        friendsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        friendsRecyclerView.setAdapter(friendAdapter);

        requestsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        requestsRecyclerView.setAdapter(requestAdapter);

        getFriends(friendsList, friendAdapter);
        getFriendRequests();

        return view;
    }

    private void getFriends(List<Friend> list, FriendAdapter friendAdapter) {
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                "http://coms-3090-034.class.las.iastate.edu:8080/friends/" + HomeActivity.userID,
                null,
                response -> {
                    list.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject friendJSON = (JSONObject) response.get(i);
                            String firstName = friendJSON.getString("firstName");
                            int friendID = (int) friendJSON.get("id");
                            String role = friendJSON.getString("role");
                            Friend friend = new Friend(friendID, firstName, role);
                            list.add(friend);
                        } catch (JSONException e) {
                            Log.e("ERROR WHILE GETTING FRIENDS", e.toString());
                        }
                    }
                    friendAdapter.notifyDataSetChanged();
                    requestsSwipeRefresh.setRefreshing(false);
                },
                error -> {
                    Log.e("ERROR GETTING FREINDS", error.toString());
                }
        );
        Volley.newRequestQueue(requireContext()).add(jsonArrReq);
    }

    private void getFriendRequests() {
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                "http://coms-3090-034.class.las.iastate.edu:8080/friends/pending/" + HomeActivity.userID,
                null,
                response -> {
                    requestsList.clear();

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject friendRequestJSON = (JSONObject) response.get(i);
                            JSONObject sender = friendRequestJSON.getJSONObject("sender");

                            int requestID = friendRequestJSON.getInt("id");
                            int otherUserId = sender.getInt("id");
                            String firstName = sender.getString("firstName");
                            String role = sender.getString("role");
                            String otherUserEmail = sender.getString("email");

                            FriendRequest friendRequest = new FriendRequest(
                                    requestID, otherUserId, firstName, role, otherUserEmail
                            );
                            requestsList.add(friendRequest);
                        } catch (JSONException e) {
                            Log.e("ERROR WHILE GETTING FRIENDS", e.toString());
                        }
                    }
                    requestAdapter.notifyDataSetChanged();
                    requestsSwipeRefresh.setRefreshing(false);
                },
                error -> {
                    Log.e("ERROR GETTING FREINDS", error.toString());
                }
        );
        VolleySingleton.getInstance(getContext()).addToRequestQueue(jsonArrReq);
    }
}
