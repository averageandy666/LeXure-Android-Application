package com.example.lexurefrontend;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GradesActivity extends AppCompatActivity {
    private TextView backBtn;
    private TextView courseDisplay;
    private TextView gradeDisplay;
    private GradedQuizAdapter quizAdapter;
    private RecyclerView gradedQuizRecyclerView;
    private String courseName;
    private ArrayList<GradedQuiz> quizList;
    private List<JSONObject> tempQuizList;
    private int gradedQuizzesCollected = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grades);

        try {
            courseName = SingleCourseActivity.courseInfo.getString("courseName");
        } catch (JSONException ignored) {}

        backBtn = findViewById(R.id.grades_back_btn);
        courseDisplay = findViewById(R.id.grades_course_name_text_display);
        gradeDisplay = findViewById(R.id.grade_display);
        gradedQuizRecyclerView = findViewById(R.id.quiz_grades_recyclerview);

        backBtn.setOnClickListener(v -> {
            startActivity(new Intent(GradesActivity.this, SingleCourseActivity.class)
                    .putExtra("course_name", courseName));
        });

        courseDisplay.setText(courseName);

        getCourseGrade();

        quizList = new ArrayList<>();
        quizAdapter = new GradedQuizAdapter(quizList, position -> {
            GradedQuiz gradedQuiz = quizList.get(position);
            View gradedQuizView = gradedQuizRecyclerView.getChildAt(position).findViewById(R.id.graded_quiz_results);
            if (gradedQuizView.getVisibility() == View.GONE || gradedQuizView.getVisibility() == View.INVISIBLE) {
                gradedQuizView.setVisibility(View.VISIBLE);
            } else if (gradedQuizView.getVisibility() == View.VISIBLE) {
                gradedQuizView.setVisibility(View.GONE);
            }
        });
        gradedQuizRecyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        gradedQuizRecyclerView.setAdapter(quizAdapter);

        tempQuizList = new ArrayList<>();
        getCourseQuizzes();
    }

    private void getCourseGrade() {
        String URL = "http://coms-3090-034.class.las.iastate.edu:8080/quizzes/" + courseName + "/" + HomeActivity.userID + "/grade";
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                URL,
                response -> {
                    try {
                        String grade = response.getString("grade");
                        if (grade.equals("null")) {
                            gradeDisplay.setText("N/A");
                        } else {
                            gradeDisplay.setText(grade + "%");
                        }
                    } catch (JSONException ignored) {}
                },
                error -> { Log.e("ERROR GETTING COURSE GRADE", error.toString()); }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }

    private void getCourseQuizzes() {
        String URL = "http://coms-3090-034.class.las.iastate.edu:8080/quiz/course/" + courseName;
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                URL,
                response -> {
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            tempQuizList.add((JSONObject) response.get(i));
                        } catch (JSONException e) { throw new RuntimeException(e); }
                    }
                    populateQuizzes();
                },
                error -> { Log.e("ERROR GETTING QUIZZES", error.toString()); }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrayRequest);
    }

    private void populateQuizzes() {
        for (int i = 0; i < tempQuizList.size(); i++) {
            JSONObject quiz = tempQuizList.get(i);
            try {
                int id = quiz.getInt("id");
                getGradeForQuiz(i, id);
            } catch (JSONException e) { Log.e("ERROR POPULATING QUIZZES", e.toString()); }
        }
    }

    private void getGradeForQuiz(int index, int quizID) {
        String URL = "http://coms-3090-034.class.las.iastate.edu:8080/quizzes/" +
                quizID + "/grade/" + HomeActivity.userID;
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                URL,
                response -> {
                    try {
                        int grade = response.getInt("grade");
                        int selectedIndex = response.getInt("selectedIndex");
                        tempQuizList.get(index).put("grade", grade);
                        tempQuizList.get(index).put("selectedIndex", selectedIndex);
                        gradedQuizzesCollected++;
                    } catch (JSONException e) { Log.e("ERROR GETTING QUIZ GRADE", e.toString()); }

                    if (gradedQuizzesCollected == tempQuizList.size()) {
                        displayGradedQuizzes();
                    }
                },
                error -> { Log.e("ERROR GETTING QUIZ GRADE", error.toString()); }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }

    private void displayGradedQuizzes() {
        tempQuizList.forEach(quiz -> {
            try {
                int id = quiz.getInt("id");
                String quizName = quiz.getString("quizName");
                int grade = quiz.getInt("grade");
                int selectedIndex = quiz.getInt("selectedIndex");
                int correctIndex = quiz.getInt("correctIndex");
                JSONArray answerOptions = quiz.getJSONArray("answerOptions");
                String chosenAnswer = (String) answerOptions.get(selectedIndex);
                String correctAnswer = (String) answerOptions.get(correctIndex);
                quizList.add(
                        new GradedQuiz(quizName, id, grade, selectedIndex, correctIndex, chosenAnswer, correctAnswer)
                );
                quizAdapter.notifyItemInserted(quizList.size());
            } catch (JSONException e) { Log.e("ERROR DISPLAYING QUIZZES", e.toString()); }
        });
    }
}

class GradedQuizAdapter extends RecyclerView.Adapter<GradedQuizViewHolder> {
    private List<GradedQuiz> quizList;
    private OnItemClickListener clickListener;

    public GradedQuizAdapter(List<GradedQuiz> quizList, OnItemClickListener clickListener) {
        this.quizList = quizList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public GradedQuizViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.graded_quiz_item, parent, false);
        return new GradedQuizViewHolder(view, clickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull GradedQuizViewHolder holder, int position) {
        Map<Integer, String> intToCharMap = new HashMap<>();
        intToCharMap.put(0, "A");
        intToCharMap.put(1, "B");
        intToCharMap.put(2, "C");
        intToCharMap.put(3, "D");
        GradedQuiz gradedQuiz = quizList.get(position);
        holder.gradedQuizContainer.setTag(gradedQuiz.getGradedQuizID());
        holder.gradedQuizNameDisplay.setText(gradedQuiz.getGradedQuizName());
        holder.gradedQuizGradeDisplay.setText(gradedQuiz.getQuizGrade() + "%");
        holder.gradedQuizSelectedIndex.setText(intToCharMap.get(gradedQuiz.getChosenIndex()));
        holder.gradedQuizCorrectIndex.setText(intToCharMap.get(gradedQuiz.getCorrectIndex()));
        holder.gradedQuizResultSelectedDisplay.setText(gradedQuiz.getChosenAnswer());
        holder.gradedQuizResultCorrectDisplay.setText(gradedQuiz.getCorrectAnswer());
    }

    @Override
    public int getItemCount() { return quizList.size(); }
}

class GradedQuizViewHolder extends RecyclerView.ViewHolder {
    ConstraintLayout gradedQuizContainer;
    TextView gradedQuizNameDisplay;
    TextView gradedQuizGradeDisplay;
    TextView gradedQuizSelectedIndex;
    TextView gradedQuizCorrectIndex;
    TextView gradedQuizResultSelectedDisplay;
    TextView gradedQuizResultCorrectDisplay;

    public GradedQuizViewHolder(@NonNull View itemView, OnItemClickListener clickListener) {
        super(itemView);

        gradedQuizContainer = itemView.findViewById(R.id.graded_quiz_container);
        gradedQuizNameDisplay = itemView.findViewById(R.id.graded_quiz_name);
        gradedQuizGradeDisplay = itemView.findViewById(R.id.graded_quiz_grade_display);
        gradedQuizSelectedIndex = itemView.findViewById(R.id.selected_index_char);
        gradedQuizCorrectIndex = itemView.findViewById(R.id.correct_index_char);
        gradedQuizResultSelectedDisplay = itemView.findViewById(R.id.selected_answer_display);
        gradedQuizResultCorrectDisplay = itemView.findViewById(R.id.correct_answer_display);

        itemView.setOnClickListener(v -> {
            clickListener.onItemClick(getBindingAdapterPosition());
        });
    }
}

class GradedQuiz {
    private String quizName;
    private int id;
    private int grade;
    private int chosenIndex;
    private int correctIndex;
    private String chosenAnswer;
    private String correctAnswer;
    public GradedQuiz(String quizName, int id, int grade, int chosenIndex, int correctIndex, String chosenAnswer, String correctAnswer) {
        this.quizName = quizName;
        this.id = id;
        this.grade = grade;
        this.chosenIndex = chosenIndex;
        this.correctIndex = correctIndex;
        this.chosenAnswer = chosenAnswer;
        this.correctAnswer = correctAnswer;
    }
    public String getGradedQuizName() { return quizName; }
    public int getGradedQuizID() { return this.id; }
    public int getQuizGrade() { return this.grade; }
    public int getChosenIndex() { return this.chosenIndex; }
    public int getCorrectIndex() { return this.correctIndex; }
    public String getChosenAnswer() { return this.chosenAnswer; }
    public String getCorrectAnswer() { return this.correctAnswer; }
}