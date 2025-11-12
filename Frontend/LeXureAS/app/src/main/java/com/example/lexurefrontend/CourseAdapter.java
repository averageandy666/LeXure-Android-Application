package com.example.lexurefrontend;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * CourseAdapter.java
 *
 * Binds course data to the course_item view in a RecyclerView.
 * @author Cade Collison
 * @author John Brittain
 * @date February 12, 2025
 */
public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    private List<Course> courseList;
    private OnItemClickListener clickListener;


    /**
     * Constructor for CourseAdapter`
     * @param courseList
     * @param clickListener
     */
    public CourseAdapter(List<Course> courseList, OnItemClickListener clickListener) {
        this.courseList = courseList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int ViewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.course_item, parent, false);
        return new CourseViewHolder(view, clickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        Course course = courseList.get(position);
        holder.courseName.setText(course.getName());
        holder.courseHours.setText(course.getCreditHours());
        holder.courseDays.setText(course.getDays());
    }

    @Override
    public int getItemCount() { return courseList.size(); }

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public static class CourseViewHolder extends RecyclerView.ViewHolder {
        TextView courseName;
        TextView courseHours;
        TextView courseDays;

        public CourseViewHolder(View itemView, OnItemClickListener clickListener) {
            super(itemView);
            courseName = itemView.findViewById(R.id.course_card_name);
            courseHours = itemView.findViewById(R.id.course_card_hours);
            courseDays = itemView.findViewById(R.id.course_card_days);

            itemView.setOnClickListener(v -> {
                clickListener.onItemClick(getAdapterPosition());
            });
        }
    }
}
