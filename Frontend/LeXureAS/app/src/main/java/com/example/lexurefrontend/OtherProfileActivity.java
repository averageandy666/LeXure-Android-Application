package com.example.lexurefrontend;

//import static com.example.lexurefrontend.R.drawable.is_live_light;
//import static com.example.lexurefrontend.R.drawable.not_live_light;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okio.ByteString;

/**
 * File: OtherProfileActivity.java
 *
 * Activity that displays the profile of another user
 * @author John Brittain
 * @author Cade Collison
 * @date March 17, 2025
 */
public class OtherProfileActivity extends AppCompatActivity implements WebSocketListener {
    public static ArrayList<JSONObject> otherUserReqsSent;
    private TextView nameDisplay;
    private TextView aboutSection;
    private TextView addFriendButton;
    private TextView removeFriendButton;
    private TextView requestedFriendButton;
    private TextView acceptButton;
    private TextView denyButton;
    private List<TextView> statusButtonsList;
    private View isLiveStatus;
    private View isNotLiveStatus;
    private Button backButton;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;

    private String currentEmail;
    private int userID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_other_profile);

        ImageView profileImageView = findViewById(R.id.profile_picture);
        ImageView bannerImageView = findViewById(R.id.profile_banner);

        String bannerUrl = "http://coms-3090-034.class.las.iastate.edu:8080/user/banner/" + userID;
        String profilePicUrl = "http://coms-3090-034.class.las.iastate.edu:8080/user/pic/" + userID;
        ImageHelper.loadImageFromUrl(this, bannerUrl, bannerImageView);
        ImageHelper.loadImageFromUrl(this, profilePicUrl, profileImageView);

        nameDisplay = findViewById(R.id.name_display_text);
        tabLayout = findViewById(R.id.profile_tab_layout);
        viewPager = findViewById(R.id.profile_view_pager);
        backButton = findViewById(R.id.other_profile_backbtn);

        statusButtonsList = new ArrayList<TextView>();
        statusButtonsList.add(addFriendButton = findViewById(R.id.add_friend));
        statusButtonsList.add(removeFriendButton = findViewById(R.id.remove_friend));
        statusButtonsList.add(requestedFriendButton = findViewById(R.id.requested_friend));
        statusButtonsList.add(acceptButton = findViewById(R.id.other_profile_accept_button));
        statusButtonsList.add(denyButton = findViewById(R.id.other_profile_deny_button));

        isLiveStatus = findViewById(R.id.is_live);
        isNotLiveStatus = findViewById(R.id.is_not_live);

        addFriendButton.setOnClickListener(v -> {
            sendFriendRequest();
            statusButtonsList.forEach(button -> {
                button.setVisibility(View.GONE); });
            requestedFriendButton.setVisibility(View.VISIBLE);
        });

        removeFriendButton.setOnClickListener(v -> {
            removeFriend();
            statusButtonsList.forEach(button -> {
                button.setVisibility(View.GONE); });
            addFriendButton.setVisibility(View.VISIBLE);
        });

        requestedFriendButton.setOnClickListener(v -> {
            denyFromOtherUser((int) requestedFriendButton.getTag());
            statusButtonsList.forEach(button -> {
                button.setVisibility(View.GONE); });
            addFriendButton.setVisibility(View.VISIBLE);
        });

        acceptButton.setOnClickListener(v -> {
            int requestID = (int) acceptButton.getTag();
            String action_URL = "http://coms-3090-034.class.las.iastate.edu:8080/friends/accept/" + requestID;
            JsonRequester.postReq(null, action_URL, getApplicationContext());
            statusButtonsList.forEach(button -> {
                button.setVisibility(View.GONE); });
            removeFriendButton.setVisibility(View.VISIBLE);
        });

        denyButton.setOnClickListener(v -> {
            int requestID = (int) denyButton.getTag();
            String action_URL = "http://coms-3090-034.class.las.iastate.edu:8080/friends/reject/" + requestID;
            JsonRequester.postReq(null, action_URL, getApplicationContext());
            statusButtonsList.forEach(button -> {
                button.setVisibility(View.GONE); });
            addFriendButton.setVisibility(View.VISIBLE);
        });

        isLiveStatus.setOnClickListener(v -> {
            String serverUrl = "ws://coms-3090-034.class.las.iastate.edu:8080/chat/" +
                    HomeActivity.otherUserID + "/" + HomeActivity.userID;
            Log.i("SERVER URI",serverUrl);
            HomeActivity.webSocketURL = serverUrl;

            PSR_WebSocketManager.getInstance().connectWebSocket(serverUrl);
            PSR_WebSocketManager.getInstance().setWebSocketListener(HomeActivity.getMainWebSocketListener());

            startActivity(new Intent(OtherProfileActivity.this, ProblemSolvingActivity.class).putExtra("isJoining", true));
        });

        Log.i("USER ID", String.valueOf(HomeActivity.otherUserID));
        ProfilePagerAdapter adapter = new ProfilePagerAdapter(this, HomeActivity.otherUserID);
        viewPager.setAdapter(adapter);

        //Connect TabLayout and ViewPager2
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) ->{
            switch (position) {
                case 0:
                    tab.setText("Posts");
                    break;
                case 1:
                    tab.setText("Peers");
                    break;
                case 2:
                    tab.setText("Courses");
                    break;
                //case 3:
               //     tab.setText("About");
                //    break;
            }

        }).attach();

        loadUserInfo();

        backButton.setOnClickListener(view -> {
            //go back to home activity
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Loads user information and displays it in the profile.
     */
    private void loadUserInfo() {
        String firstName = "Unknown";
        String lastName = "User";

        try {
            if (HomeActivity.otherUserInfo != null) {
                currentEmail = HomeActivity.otherUserInfo.getString("email");
                userID = HomeActivity.otherUserID;
                firstName = HomeActivity.otherUserInfo.optString("firstName", "Unknown");
                lastName = HomeActivity.otherUserInfo.optString("lastName", "User");
            }
        } catch (Exception e) {
            Log.e("Other Profile Activity", "Error retrieving user info", e);
        }

        nameDisplay.setText(firstName + " " + lastName);
        updateProfileInfo();
    }

    private void updateProfileInfo() {
        if (isFriend()) {
            statusButtonsList.forEach(button -> { button.setVisibility(View.GONE); });
            removeFriendButton.setVisibility(View.VISIBLE);
        } else {
            statusButtonsList.forEach(button -> { button.setVisibility(View.GONE); });
            addFriendButton.setVisibility(View.VISIBLE);
        }
        checkSentRequests();
        checkPendingRequests();
        updateLiveStatus();
    }

    private boolean isFriend() {
        for (Friend friend : HomeActivity.friendsList) {
            if (friend.getID() == HomeActivity.otherUserID) {
                return true;
            }
        }
        return false;
    }

    private void sendFriendRequest() {
        String requestURL = "http://coms-3090-034.class.las.iastate.edu:8080/friends/"+
                HomeActivity.userID + "/" + HomeActivity.otherUserID;
        JsonRequester.postReq(null, requestURL, getApplicationContext());
    }

    private void removeFriend() {
        String removeFriendURL = "http://coms-3090-034.class.las.iastate.edu:8080/friends/remove/" +
                HomeActivity.userID + "/" + HomeActivity.otherUserID;
        JsonRequester.deleteReq(null, removeFriendURL, getApplicationContext());
    }

    private void checkSentRequests() {
        HomeActivity.requestsSent.forEach(req -> {
            try {
                int reqID = req.getInt("id");
                int recipientID = req.getJSONObject("recipient").getInt("id");
                if (recipientID == HomeActivity.otherUserID) {
                    requestedFriendButton.setTag(reqID);
                    statusButtonsList.forEach(button -> {
                        button.setVisibility(View.GONE);
                    });
                    requestedFriendButton.setVisibility(View.VISIBLE);
                }
            } catch (JSONException e) { Log.e("ERROR LOOPING SENT REQUESTS" ,""); }
        });
        Log.i("sent Reqs", HomeActivity.requestsSent.toString());
    }

    private void checkPendingRequests() {
        HomeActivity.requestsPending.forEach(req -> {
            try {
                int reqID = req.getInt("id");
                int senderID = req.getJSONObject("sender").getInt("id");
                if (senderID == HomeActivity.otherUserID) {
                    statusButtonsList.forEach(button -> {
                        button.setVisibility(View.GONE);
                    });
                    acceptButton.setTag(reqID);
                    acceptButton.setVisibility(View.VISIBLE);
                    denyButton.setTag(reqID);
                    denyButton.setVisibility(View.VISIBLE);
                }
            } catch (JSONException e) { Log.e("ERROR LOOPING", e.toString()); }
            Log.i("PENDING_REQ_ID", String.valueOf(req));
        });
        Log.i("pending Reqs", HomeActivity.requestsPending.toString());
    }

    private void denyFromOtherUser(int requestID) {
        String removeFriendURL = "http://coms-3090-034.class.las.iastate.edu:8080/friends/reject/" + requestID;
        JsonRequester.postReq(null, removeFriendURL, getApplicationContext());
    }

    private void updateLiveStatus() {
        JsonObjectRequest jsonArrReq = new JsonObjectRequest(
                Request.Method.GET,
                "http://coms-3090-034.class.las.iastate.edu:8080/chat/" + HomeActivity.otherUserID,
                null,
                response -> {
                    try {
                        String status = response.getString("status");
                        if (status.equals("Vacant")) {
                            isNotLiveStatus.setVisibility(View.VISIBLE);
                            isLiveStatus.setVisibility(View.GONE);
                        } else {
                            isLiveStatus.setVisibility(View.VISIBLE);
                            isNotLiveStatus.setVisibility(View.GONE);
                        }
                    } catch (JSONException e) { Log.e("ERROR", ""); }
                },
                error -> { Log.e("ERROR UPDATING OTHER USER", error.toString()); }
        );
        VolleySingleton.getInstance(this).addToRequestQueue(jsonArrReq);
    }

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
}
