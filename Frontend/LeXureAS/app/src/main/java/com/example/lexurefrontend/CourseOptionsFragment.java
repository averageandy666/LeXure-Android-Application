package com.example.lexurefrontend;

import static android.content.Intent.getIntent;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;

import java.util.concurrent.atomic.AtomicBoolean;

public class CourseOptionsFragment extends Fragment {
    private TextView startCollabRoomOpt;
    private TextView quizzesOpt;
    private ConstraintLayout liveChatOpt;
    private TextView liveChatOptText;
    private TextView gradesOpt;

    public CourseOptionsFragment() { /* Required constructor */ }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_course_options, container, false);
        String courseName = "";
        String courseNameURI = "";

        try {
            String temp = SingleCourseActivity.courseInfo.getString("courseName");
            courseName = temp;
            courseNameURI = temp.substring(0, temp.indexOf(' '));
            courseNameURI += "%20";
            courseNameURI += temp.substring(temp.indexOf(' ') + 1, temp.length());
        } catch (JSONException ignored) {}

        startCollabRoomOpt = view.findViewById(R.id.course_start_collab_room_opt);
        quizzesOpt = view.findViewById(R.id.course_quizzes_opt);
        liveChatOpt = view.findViewById(R.id.course_discussion_opt);
        liveChatOptText = view.findViewById(R.id.course_discussion_opt_text);
        gradesOpt = view.findViewById(R.id.course_grades_opt);

        startCollabRoomOpt.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), ProblemSolvingActivity.class).putExtra("isJoining", false)); });

        quizzesOpt.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), QuizzesActivity.class)); });

        String finalCourseName = courseName;
        gradesOpt.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), GradesActivity.class).putExtra("course_name", finalCourseName)); });

        updateLiveChatStatus(courseNameURI, courseName, liveChatOpt, liveChatOptText);

        String finalCourseNameURI = courseNameURI;
        liveChatOpt.setOnClickListener(v -> {
            startCourseLiveChat(finalCourseNameURI, finalCourseName);
        });

        return view;
    }

    private void updateLiveChatStatus(String courseNameURI, String courseName, ConstraintLayout liveChatOpt, TextView liveChatOptText) {
        if (isInstructor()) {
            liveChatOptText.setText("Start Live Chat");
            liveChatOpt.setOnClickListener(v -> {
                startCourseLiveChat(courseNameURI, courseName);
            });
        } else {
            AtomicBoolean isLive = new AtomicBoolean();
            String courseChatURL = "http://coms-3090-034.class.las.iastate.edu:8080/chat/course/" + courseNameURI;
            JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                    courseChatURL,
                    response -> {
                        isLive.set(false);
                        try {
                            String status = response.getString("status");
                            if (status.equals("Occupied")) {
                                liveChatOptText.setText("Join " + courseName + " Chat");
                            } else {
                                liveChatOpt.setVisibility(View.GONE);
                            }
                        } catch (JSONException ignored) {}
                    },
                    error -> { Log.e("ERR: ", error.toString()); }
            );
            VolleySingleton.getInstance(getContext()).addToRequestQueue(jsonObjReq);
        }
    }

    private boolean isInstructor() {
        try {
            String role = HomeActivity.userInfo.getString("role");
            if (role.equals("i")) { return true; }
        } catch (JSONException ignored) {}
        return false;
    }

    private void startCourseLiveChat(String courseNameURI, String courseName) {
        String uri = "ws://coms-3090-034.class.las.iastate.edu:8080/chat/course/" +
                courseNameURI + "/" + HomeActivity.userID;
        HomeActivity.webSocketURL = uri;

        CLC_WebSocketManager.getInstance().connectWebSocket(uri);
        CLC_WebSocketManager.getInstance().setWebSocketListener(HomeActivity.getMainWebSocketListener());

        startActivity(new Intent(getActivity(), CourseLiveChatActivity.class).putExtra("courseName", courseName));
    }
}

