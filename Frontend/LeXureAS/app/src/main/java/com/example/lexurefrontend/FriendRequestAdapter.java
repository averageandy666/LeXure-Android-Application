package com.example.lexurefrontend;

import android.content.Context;
import android.nfc.Tag;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FriendRequestAdapter extends RecyclerView.Adapter<FriendRequestAdapter.FriendRequestViewHolder> {

    private List<FriendRequest> requestsList;
    private OnItemClickListener clickListener;

    public FriendRequestAdapter(List<FriendRequest> requestsList, OnItemClickListener clickListener) {
        this.requestsList = requestsList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public FriendRequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.friend_request_item, parent, false);
        return new FriendRequestViewHolder(view, clickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendRequestViewHolder holder, int position) {
        FriendRequest friendRequest = requestsList.get(position);
        holder.name.setText(friendRequest.getFirstName());
        holder.role.setText(friendRequest.getRole());
        holder.acceptButton.setId(friendRequest.getRequestID());
        holder.denyButton.setId(friendRequest.getRequestID());
    }

    @Override
    public int getItemCount() { return requestsList.size(); }

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public static class FriendRequestViewHolder extends RecyclerView.ViewHolder {
        ConstraintLayout userInfoDisplay;
        TextView name;
        TextView role;
        Button acceptButton;
        Button denyButton;

        public FriendRequestViewHolder(View itemView, OnItemClickListener clickListener) {
            super(itemView);

            userInfoDisplay = itemView.findViewById(R.id.user_info_display);
            name = itemView.findViewById(R.id.friend_username);
            role = itemView.findViewById(R.id.role_status);
            acceptButton = itemView.findViewById(R.id.accept_button);
            denyButton = itemView.findViewById(R.id.deny_button);

            userInfoDisplay.setOnClickListener(v -> {
//                JsonRequester.visitOtherUser();
            });

            acceptButton.setOnClickListener(v -> {
                requestAction("accept", acceptButton.getId(), acceptButton.getContext());
                itemView.setVisibility(View.GONE);
            });

            denyButton.setOnClickListener(v -> {
                requestAction("reject", denyButton.getId(), denyButton.getContext());
                itemView.setVisibility(View.GONE);
            });
        }

        private void requestAction(String action, int requestID, Context ctx) {
            String action_URL = "http://coms-3090-034.class.las.iastate.edu:8080/friends/" +
                    action + "/" + requestID;
            JsonRequester.postReq(null, action_URL, ctx);
        }
    }
}
