package com.example.lexurefrontend;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager2.widget.ViewPager2;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * File: ProfileFragment.java
 *
 * Profile Fragment contains all views and functionality for the user's profile.
 * @author John Brittain
 * @author Cade Collison
 * @date February 12, 2025
 */
public class ProfileFragment extends Fragment {

    private TextView nameDisplay;
    private SwipeRefreshLayout swipeRefreshLayout;

    private int userID;

    /**
     * Default constructor for ProfileFragment.
     * Required for fragment instantiation.
     */
    public ProfileFragment() {
        // Required empty public constructor
    }

    /**
     * Called to create the view for the ProfileFragment. Initializes all views and sets up
     * necessary listeners.
     *
     * @param inflater           The LayoutInflater to inflate the fragment's view
     * @param container          The parent view that the fragment's UI should be attached to
     * @param savedInstanceState A bundle containing the previous saved instance state, if any
     * @return The View for the ProfileFragment
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        ImageView profileImageView = view.findViewById(R.id.profile_picture);
        ImageView bannerImageView = view.findViewById(R.id.profile_banner);

        //Loads profile banner and picture
        String bannerUrl = "http://coms-3090-034.class.las.iastate.edu:8080/user/banner/" + userID;
        String profilePicUrl = "http://coms-3090-034.class.las.iastate.edu:8080/user/pic/" + userID;
        ImageHelper.loadImageFromUrl(getContext(), bannerUrl, bannerImageView);
        ImageHelper.loadImageFromUrl(getContext(), profilePicUrl, profileImageView);


        // Initialize the views
        nameDisplay = view.findViewById(R.id.name_display_text);
        Button editUserInfoBtn = view.findViewById(R.id.edit_user_info_btn);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout);
        Button collaborativeRoomStartButton = view.findViewById(R.id.profile_collaborative_room_button);
        TabLayout tabLayout = view.findViewById(R.id.profile_tab_layout);
        ViewPager2 viewPager = view.findViewById(R.id.profile_view_pager);

        // Set up swipe to refresh functionality
        swipeRefreshLayout.setOnRefreshListener(this::loadUserInfo);

        // Set up ViewPager2 with adapter
        ProfilePagerAdapter adapter = new ProfilePagerAdapter(this, HomeActivity.userID);
        viewPager.setAdapter(adapter);

        // Connect TabLayout and ViewPager2
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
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
             //   case 3:
             //       tab.setText("About");
             //       break;
            }
        }).attach();

        collaborativeRoomStartButton.setOnClickListener(v -> {
            startCollaborativeRoom();
        });

        // Set up click listener for the edit button
        editUserInfoBtn.setOnClickListener(this::showPopupMenu);

        // Load user information
        loadUserInfo();

        return view;
    }

    /**
     * Loads the user information and displays it in the profile.
     */
    private void loadUserInfo() {
        String firstName = "Unknown";
        String lastName = "User";

        try {
            if (HomeActivity.userInfo != null) {
                String currentEmail = HomeActivity.userInfo.getString("email");
                userID = HomeActivity.userID;
                firstName = HomeActivity.userInfo.optString("firstName", "Unknown");
                lastName = HomeActivity.userInfo.optString("lastName", "User");
            }
        } catch (Exception e) {
            Log.e("ProfileFragment", "Error retrieving user info", e);
        }

        nameDisplay.setText(firstName + " " + lastName);

        // Stop the refresh animation
        swipeRefreshLayout.setRefreshing(false);
    }

    /**
     * Displays a PopupMenu that allows the user to choose between editing their profile,
     * deleting their account, or logging out.
     *
     * @param view The view that was clicked to show the PopupMenu
     */
    private void showPopupMenu(View view) {
        PopupMenu popupMenu = new PopupMenu(getContext(), view);
        popupMenu.getMenuInflater().inflate(R.menu.profile_menu, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.edit_info) {
                editUserInfo();
                return true;
            } else if (item.getItemId() == R.id.delete_account) {
                // Show confirmation dialog before deleting account

                new AlertDialog.Builder(getContext())
                        .setTitle("Delete Account")
                        .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
                        .setPositiveButton("Delete", (dialog, which) -> deleteUserAccount())
                        .setNegativeButton("Cancel", null)
                        .show();
                return true;
            } else if (item.getItemId() == R.id.logout) {
                logoutUser();
                return true;
            } else if(item.getItemId() == R.id.change_profile_picture){
                //uploadProfilePicture();
                return true;
            } else if(item.getItemId() == R.id.change_profile_banner){
               // uploadProfileBanner();
                return true;
            } else {
                return false;
            }
        });

        popupMenu.show();
    }

    /**
     * Redirects the user to the EditActivity to modify their profile information.
     */
    private void editUserInfo() {
        Intent intent = new Intent(getContext(), EditActivity.class);
        startActivity(intent);
    }

    /**
     * Deletes the user account from the server and logs the user out.
     * Sends a delete request and handles the response.
     */
    private void deleteUserAccount() {
        try {
            String userId = HomeActivity.userInfo.getString("id");
            String userToDeleteURL = HomeActivity.URL + "/users/" + userId;
            JsonRequester.deleteReq(new JSONObject(), userToDeleteURL, requireContext());
            logoutUser();
        } catch (JSONException e) {
            Log.e("ProfileFragment", "Error deleting user account", e);
        }
    }

    /**
     * Logs the user out and clears their session data.
     * Redirects the user to the MainActivity after logging out.
     */
    private void logoutUser() {
        // Clear session data
        HomeActivity.userID = -1;
        HomeActivity.userInfo = null;  // Clear user info object

        Intent intent = new Intent(getContext(), MainActivity.class);
        startActivity(intent);
        requireActivity().finish();
    }

    private void startCollaborativeRoom() {
        String serverUrl = "ws://coms-3090-034.class.las.iastate.edu:8080/chat/" +
                userID + "/" + userID;
        Log.i("WEBSOCKET URL", serverUrl);
        HomeActivity.webSocketURL = serverUrl;

        PSR_WebSocketManager.getInstance().connectWebSocket(serverUrl);
        PSR_WebSocketManager.getInstance().setWebSocketListener(HomeActivity.getMainWebSocketListener());

        startActivity(new Intent(getActivity(), ProblemSolvingActivity.class).putExtra("isJoining", false));
    }

    private final ActivityResultLauncher<Intent> profilePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                    Uri selectedProfilePicUri = result.getData().getData();
                    Bitmap profileBitmap = ImageHelper.getBitmapFromUri(getContext(), selectedProfilePicUri);
                    String profilePicBase64 = ImageHelper.encodeImageToBase64(profileBitmap);

                    String profilePicUrl = "http://coms-3090-034.class.las.iastate.edu:8080/user/pic/" + userID;
                    ImageHelper.uploadImage(getContext(), profilePicBase64, profilePicUrl);
                }
            });

    private final ActivityResultLauncher<Intent> bannerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                    Uri selectedBannerUri = result.getData().getData();
                    Bitmap bannerBitmap =  ImageHelper.getBitmapFromUri(getContext(), selectedBannerUri);
                    String bannerBase64 = ImageHelper.encodeImageToBase64(bannerBitmap);

                    String bannerUrl = "http://coms-3090-034.class.las.iastate.edu:8080/user/banner/" + userID;
                    ImageHelper.uploadImage(getContext(), bannerBase64, bannerUrl);
                }
            });


}
