package com.example.lexurefrontend;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FriendAdapter extends RecyclerView.Adapter<FriendAdapter.FriendViewHolder> {

    private List<Friend> friendList;
    private OnItemClickListener clickListener;

    public FriendAdapter(List<Friend> friendList, OnItemClickListener clickListener) {
        this.friendList = friendList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int ViewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.friend_item, parent, false);
        return new FriendViewHolder(view, clickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        Friend friend = friendList.get(position);
        holder.username.setText(friend.getFullname());
        switch (friend.getRole()) {
            case ("s"):
                holder.role.setText("Student");
                break;
            case ("i"):
                holder.role.setText("Instructor");
                break;
            case ("t"):
                holder.role.setText("TA");
                break;
        }
    }

    @Override
    public int getItemCount() { return friendList.size(); }

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public static class FriendViewHolder extends RecyclerView.ViewHolder {
        TextView username;
        TextView role;

        public FriendViewHolder(View itemView, OnItemClickListener clickListener) {
            super(itemView);
            username = itemView.findViewById(R.id.friend_username);
            role = itemView.findViewById(R.id.role_status);

            itemView.setOnClickListener(v -> {
                clickListener.onItemClick(getAdapterPosition());
            });
        }
    }
}
