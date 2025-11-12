package com.example.lexurefrontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;

import okio.ByteString;


/**
 * HomeActivity.java
 *
 * serves as the main landing page after a successful login or signup.
 * It allows users to navigate through various sections of the app via a bottom navigation bar.
 * The activity also handles fetching friends, friend requests, and manages WebSocket notifications.
 *
 * @author John Brittain
 * @author Cade Collison
 * @date February 12, 2025
 */
public class HomeActivity extends AppCompatActivity {
    public static JSONObject userInfo;
    public static int userID;
    public static JSONObject otherUserInfo;
    public static int otherUserID;
    public static Fragment selectedFragment;

    public static int lastSelectedTab = R.id.nav_home;

    public static String URL = "http://coms-3090-034.class.las.iastate.edu:8080";
    public static ArrayList<Friend> friendsList;
    public static ArrayList<JSONObject> requestsSent;
    public static ArrayList<JSONObject> requestsPending;
    public static String webSocketURL = "";


    /**
     * Called when the activity is first created.
     * Initializes the UI components, starts the WebSocket service, and fetches user data (friends, friend requests).
     *
     * @param savedInstanceState The previously saved state, if any.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Log.d("HomeActivity", "Userinfo: " + userInfo.toString());

        // Start websocket service for notifications
        Log.d("HomeActivity", "Noticication starting WebSocket service...");
        Intent serviceIntent = new Intent(this, NotificationsWebSocketService.class);
        serviceIntent.putExtra("Firstname", HomeActivity.userInfo.optString("firstName"));
        serviceIntent.putExtra("Lastname", HomeActivity.userInfo.optString("lastName"));
        startService(serviceIntent);

        // Fetch friends, friend requests, and pending requests
        getFriends();
        getFriendRequestsSent();
        getFriendRequestsPending();

        BottomNavigationView bottomNav = findViewById(R.id.home_bottom_nav);

        // Set listenner for bottom navigation bar
        bottomNav.setOnItemSelectedListener(item -> {
            lastSelectedTab = item.getItemId();
            //if else to select fragment views depending on bottom_nav button click
            if (item.getItemId() == R.id.nav_home) {
                selectedFragment = new HomeFragment(); //Set selectedFragment to HomeFragment
            } else if (item.getItemId() == R.id.nav_courses) {
                selectedFragment = new CourseFragment(); //Set selectedFragment to CourseFragment
            } else if (item.getItemId() == R.id.nav_friends) {
                selectedFragment = new FriendsFragment(); //Set selectedFragment to FriendFragment
            } else if (item.getItemId() == R.id.nav_notifications) {
                selectedFragment = new NotificationFragment(); //Set selectedFragment to NotificationFragment
            } else if (item.getItemId() == R.id.nav_profile) {
                selectedFragment = new ProfileFragment(); //Set selectedFragment to ProfileFragment
            }

            //Replace the fragment container with the selected fragment
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });

        bottomNav.setSelectedItemId(lastSelectedTab); //Set bottom_nav to last selected tab


    }

    /**
     * Fetches the list of friends for the currently logged-in user from the server.
     */
    private void getFriends() {
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                "http://coms-3090-034.class.las.iastate.edu:8080/friends/" + HomeActivity.userID,
                null,
                response -> {
                    friendsList = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject friendJSON = (JSONObject) response.get(i);
                            String firstName = friendJSON.getString("firstName");
                            int friendID = (int) friendJSON.get("id");
                            String role = friendJSON.getString("role");
                            Friend friend = new Friend(friendID, firstName, role);
                            friendsList.add(friend);
                        } catch (JSONException e) {
                            Log.e("ERROR WHILE GETTING FRIENDS", e.toString());
                        }
                    }
                    Log.i("friendsList", friendsList.toString());
                },
                error -> {
                    Log.e("ERROR GETTING FREINDS", error.toString());
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrReq);
    }

    /**
     * Fetches the list of friend requests sent by the current user from the server.
     */
    private void getFriendRequestsSent() {
        String url = "http://coms-3090-034.class.las.iastate.edu:8080/friends/pending/userSent/" + userID;
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET, url,
                null,
                response -> {
                    requestsSent = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            requestsSent.add((JSONObject) response.get(i));
                        } catch (JSONException e) { Log.e("ERROR WHILE GETTING FRIENDS", e.toString()); }
                    }
                },
                error -> { Log.e("ERROR GETTING SENT REQS", error.toString()); }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrReq);
    }

    /**
     * Fetches the list of pending friend requests for the current user from the server.
     */
    private void getFriendRequestsPending() {
        String url = "http://coms-3090-034.class.las.iastate.edu:8080/friends/pending/" + userID;
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET, url,
                null,
                response -> {
                    requestsPending = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            requestsPending.add((JSONObject) response.get(i));
                        } catch (JSONException e) { Log.e("ERROR WHILE GETTING FRIENDS", e.toString()); }
                    }
                },
                error -> { Log.e("ERROR GETTING PENDING REQS", error.toString()); }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrReq);
    }

    /**
     * Returns the main websocoket listener for the app.
     *
     * @return WebSocketListener for the app.
     */
    public static WebSocketListener getMainWebSocketListener() {
        return new WebSocketListener() {
            @Override
            public void onWebSocketOpen(ServerHandshake handshakedata) {}
            @Override
            public void onWebSocketMessage(String message) {}

            @Override
            public void onWebSocketMessage(byte[] byteArray) {

            }

            @Override
            public void onWebSocketMessage(ByteString byteString) {

            }

            @Override
            public void onWebSocketClose(int code, String reason, boolean remote) {}
            @Override
            public void onWebSocketError(Exception ex) {}
        };
    }
}
