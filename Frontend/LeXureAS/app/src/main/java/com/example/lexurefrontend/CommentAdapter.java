package com.example.lexurefrontend;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * CommentAdapter.java
 *
 * Binds comment data to the comment_item view in a RecyclerView.
 * @author John Brittain
 * @Date April 25, 2025
 */
public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {
    private List<Comment> commentList; // List to hold data for comments
    private PostAdapter.OnItemClickListener clickListener;

    public CommentAdapter(List<Comment> commentList) {
        this.commentList = commentList;
    }

    public static class CommentViewHolder extends RecyclerView.ViewHolder {
        TextView comment;
        TextView author;

        public CommentViewHolder(View itemView) {
            super(itemView);
            comment = itemView.findViewById(R.id.comment_text);
            author = itemView.findViewById(R.id.comment_author);}
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.comment_item, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position){
        Comment comment = commentList.get(position);
        holder.comment.setText(comment.getMessage());
        holder.author.setText(comment.getAuthor());
    }

    @Override
    public int getItemCount(){
        return commentList.size();
    }
}
