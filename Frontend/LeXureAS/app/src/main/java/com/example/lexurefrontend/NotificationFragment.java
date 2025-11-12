package com.example.lexurefrontend;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;


/**
 * File: NotificationFragment.java
 *
 * Fragment view for notifications
 * @author John Brittain
 * @date March 24, 2025
 */
public class NotificationFragment extends Fragment {

    private NotificationAdapter notificationAdapter;
    private List<AppNotification> notificationList;

    private static NotificationFragment instance;

    public NotificationFragment() {
        // Required empty public constructor
    }

    public static NotificationFragment getInstance() {
        if (instance == null) {
            instance = new NotificationFragment();
        }
        return instance;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_notifications, container, false);

        // Initialize RecyclerView and the list of notifications
        RecyclerView notificationRecyclerView = view.findViewById(R.id.notifications_recycler_view);
        notificationRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        Button clearButton = view.findViewById(R.id.notifications_clear_button);
        clearButton.setOnClickListener(v -> {
            notificationAdapter.clearAll(getContext());
        });

        notificationList = new ArrayList<>();
        notificationAdapter = new NotificationAdapter(notificationList);
        notificationRecyclerView.setAdapter(notificationAdapter);

        // Fetch notifications from the server
        fetchNotifications();

        return view;
    }

    // Method to add a new notification and update the RecyclerView
    public void addNotification(AppNotification notification) {
        notificationList.add(notification);
        notificationAdapter.notifyItemInserted(notificationList.size() - 1);
    }

    public void fetchNotifications() {
        int userID = -1;
        userID = HomeActivity.userID;

        String url = "http://coms-3090-034.class.las.iastate.edu:8080/users/notifs/" + userID;

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            notificationList.clear(); // Clear the existing notifications
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject notificationJson = response.getJSONObject(i);
                                //String reciever = notificationJson.getString("username");
                                int notificationId = notificationJson.getInt("id");
                                String message = notificationJson.getString("message");
                                String timestamp = notificationJson.getString("timestamp");
                                notificationList.add(new AppNotification(message, timestamp, notificationId));
                            }
                            notificationAdapter.notifyDataSetChanged(); // Notify the adapter about data change
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error
                        error.printStackTrace();
                    }
                });

        // Add the request to the RequestQueue
        VolleySingleton.getInstance(getContext()).getRequestQueue().add(request);
    }

}


