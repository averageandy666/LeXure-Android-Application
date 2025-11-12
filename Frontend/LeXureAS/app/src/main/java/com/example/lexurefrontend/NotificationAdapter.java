package com.example.lexurefrontend;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONObject;

import java.util.List;

/**
 * NotificationAdapter.java
 *
 * Adapter class which binds notifications to the recycler view.
 * @author John Brittain
 * @date March 24, 2025
 */
public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    public List<AppNotification> notifications;
    private static NotificationAdapter instance;

    public NotificationAdapter(List<AppNotification> notifications) {
        this.notifications = notifications;
    }

    public static NotificationAdapter getInstance(List<AppNotification> notifications) {
        if (instance == null) {
            instance = new NotificationAdapter(notifications);
        }
        return instance;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.notification_item, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        AppNotification notification = notifications.get(position);
        holder.messageTextView.setText(notification.getMessage());
        holder.timestampTextView.setText(notification.getTimestamp());

        holder.checkButton.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();

            if (currentPosition != RecyclerView.NO_POSITION) {
                deleteNotification(v.getContext(), notifications.get(currentPosition));
                notifications.remove(currentPosition);
                notifyItemRemoved(currentPosition);
            }
        });
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    public void clearAll(Context context) {
        int userID = HomeActivity.userID;
        for (AppNotification notification : notifications) {
            int notificationId = notification.getId();
            String DELETE_URL = "http://coms-3090-034.class.las.iastate.edu:8080/user/" + userID + "/notifs/delete/" + notificationId;
            Log.i("NotificationAdapter", "Deleting notification at" + DELETE_URL);
            Log.i("NotificationAdapter", "Deleting notification with ID: " + notificationId);
            JsonRequester.deleteReq(new JSONObject(), DELETE_URL, context);
        }
        notifications.clear();
        notifyDataSetChanged();
    }

    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView messageTextView;
        TextView timestampTextView;
        ImageButton checkButton;

        public NotificationViewHolder(View itemView) {
            super(itemView);
            messageTextView = itemView.findViewById(R.id.notification_message);
            timestampTextView = itemView.findViewById(R.id.notification_timestamp);
            checkButton = itemView.findViewById(R.id.notification_clear_button);
        }
    }

    private void deleteNotification(Context context, AppNotification notification) {
        int notificationId = notification.getId();
       int userID = HomeActivity.userID;
        String DELETE_URL = "http://coms-3090-034.class.las.iastate.edu:8080/user/" + userID + "/notifs/delete/" + notificationId;
        Log.i("NotificationAdapter", "Deleting notification at" + DELETE_URL);
        Log.i("NotificationAdapter", "Deleting notification with ID: " + notificationId);

        JsonRequester.deleteReq(new JSONObject(), DELETE_URL, context);
        notifications.remove(notification);
        notifyDataSetChanged();


    }


}
