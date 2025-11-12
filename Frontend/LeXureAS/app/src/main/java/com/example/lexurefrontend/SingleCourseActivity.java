package com.example.lexurefrontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Cade N. Colliison
 *
 * This activity is the activity for a specific course that a user is enrolled in.
 */
public class SingleCourseActivity extends AppCompatActivity {
    private TextView courseName;
    private CourseInfoComponentAdapter infoAdapter;
    private RecyclerView infoRecyclerView;
    private List<CourseInfoComponent> infoList;
    public static JSONObject courseInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_course);

        TextView backBtn = findViewById(R.id.back_button);
        courseName = findViewById(R.id.course_name);
        infoRecyclerView = findViewById(R.id.course_information_recycler_view);

        Bundle extras = getIntent().getExtras();
        courseInfo = new JSONObject();
        try {
            courseInfo.put("courseName", extras.getString("courseName"));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.single_course_fragment_container, new CourseOptionsFragment())
                    .commit();
        }

        backBtn.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), HomeActivity.class));
        });

        infoList = new ArrayList<>();
        infoAdapter = new CourseInfoComponentAdapter(infoList);
        infoRecyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        infoRecyclerView.setAdapter(infoAdapter);

        getCourse();
    }

    private void getCourse() {
        String course = "";
        try {
            course = courseInfo.getString("courseName");
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                "http://coms-3090-034.class.las.iastate.edu:8080/courses/" + course,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.i("course info", response.toString());
                        try {
                            courseName.setText(response.getString("name"));

                            String jsonDays = response.getString("days");
                            String days = "";
                            for (int i = 0; i < jsonDays.length(); i++) {
                                char curChar = jsonDays.charAt(i);
                                if (curChar == '-') { days += " "; }
                                else { days += curChar; }
                            }
                            if (!days.isEmpty()) {
                                infoList.add(
                                        new CourseInfoComponent("Lecture Days:", days)
                                );
                                infoAdapter.notifyItemInserted(infoList.size() - 1);
                            }

                            JSONArray jsonInstructors = response.getJSONArray("instructors");
                            String instructorsText = "";
                            for (int i = 0; i < jsonInstructors.length(); i++) {
                                JSONObject currInstructor = (JSONObject) jsonInstructors.get(i);
                                String currName = currInstructor.getString("username");
                                String currEmail = currInstructor.getString("email");
                                instructorsText += currName + "\t\t|\t\t" + currEmail;
                                if (i != 0) {
                                    instructorsText += "\n";
                                }
                            }
                            if (!instructorsText.isEmpty()) {
                                infoList.add(
                                        new CourseInfoComponent("Instructors: ", instructorsText)
                                );
                                infoAdapter.notifyItemInserted(infoList.size() - 1);
                            }

                            JSONArray jsonTAs = response.getJSONArray("tas");
                            String tasText = "";
                            for (int i = 0; i < jsonTAs.length(); i++) {
                                JSONObject currTA = (JSONObject) jsonTAs.get(i);
                                String currName = currTA.getString("username");
                                String currEmail = currTA.getString("email");
                                tasText += currName + "\t\t|\t\t" + currEmail;
                                if (i != 0) {
                                    tasText += "\n";
                                }
                            }
                            if (!tasText.isEmpty()) {
                                infoList.add(
                                        new CourseInfoComponent("TA's: ", tasText)
                                );
                                infoAdapter.notifyItemInserted(infoList.size() - 1);
                            }

                            String creditHoursText = response.getString("creditHours");
                            if (!creditHoursText.isEmpty()) {
                                infoList.add(
                                        new CourseInfoComponent("Credit Hours: ", creditHoursText)
                                );
                            }
                            infoAdapter.notifyItemInserted(infoList.size() - 1);

                            courseInfo.put("courseName",response.getString("name"));
                        } catch (JSONException e) { Log.e("error setting course texts", e.toString()); }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("ERROR RETRIEVING COURSES", error.toString());
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }
}

class CourseInfoComponentAdapter extends RecyclerView.Adapter<CourseInfoComponentViewHolder> {
    private List<CourseInfoComponent> infoList;

    public CourseInfoComponentAdapter(List<CourseInfoComponent> infoList) {
        this.infoList = infoList;
    }

    @NonNull
    @Override
    public CourseInfoComponentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.course_information_item, parent, false);
        return new CourseInfoComponentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseInfoComponentViewHolder holder, int position) {
        CourseInfoComponent infoComponent = infoList.get(position);
        holder.informationTitle.setText(infoComponent.getInformationTitle());
        holder.information.setText(infoComponent.getInformation());
    }

    @Override
    public int getItemCount() { return infoList.size(); }
}

class CourseInfoComponentViewHolder extends RecyclerView.ViewHolder {
    TextView informationTitle;
    TextView information;
    public CourseInfoComponentViewHolder(@NonNull View itemView) {
        super(itemView);

        informationTitle = itemView.findViewById(R.id.information_title);
        information = itemView.findViewById(R.id.information);
    }
}

class CourseInfoComponent {
    private String informationTitle;
    private String information;
    public CourseInfoComponent(String informationTitle, String information) {
        this.informationTitle = informationTitle;
        this.information = information;
    }
    public String getInformationTitle() { return this.informationTitle; }
    public String getInformation() { return this.information; }
}
