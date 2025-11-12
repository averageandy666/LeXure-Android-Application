package com.example.lexurefrontend;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * File: ProfilePagerAdapter.java
 *
 * Adapter to display multiple fragments in a ViewPager2.
 * @author John Brittain
 * @date March 23, 2025
 */
public class ProfilePagerAdapter extends FragmentStateAdapter {

    private int userID;

    public ProfilePagerAdapter(@NonNull ProfileFragment fragmentActivity, int userID) {
        super(fragmentActivity);
        this.userID = userID;
    }

    public ProfilePagerAdapter(OtherProfileActivity otherProfileActivity , int userID) {
        super(otherProfileActivity);
        this.userID = userID;
    }


    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return PostsFragment.newInstance(userID);
            case 1:
                return PeersFragment.newInstance(userID);
            case 2:
                return CourselistFragment.newInstance(userID);
            //case 3:
            //  return new AboutFragment.newInstance(userID);
            default:
                return PostsFragment.newInstance(userID);
        }
    }

    @Override
    public int getItemCount() {
        return 3;  // Number of tabs
    }
}
