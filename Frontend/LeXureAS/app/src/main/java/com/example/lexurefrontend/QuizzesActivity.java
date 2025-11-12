package com.example.lexurefrontend;

import android.content.Context;
import android.content.Intent;
import android.nfc.Tag;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @ author Cade N. Collison
 *
 * Class for the logic for the quizzes feature. This class changes the display based on quizzes
 * received from the database associated with the current user and course. Some features are only
 * visible to instructors and are different from when student can see and vice versa.
 */
public class QuizzesActivity extends AppCompatActivity {

    /**
     * The name of the current course.
     */
    String courseName;

    /**
     * The list of quizzes received from the database associated with a specific course.
     */
    private List<Quiz> quizList;

    /**
     * The button to click to go back to previous page.
     */
    private TextView backButton;

    /**
     * The area to click to add a quiz which is only visible to instructors.
     */
    private TextView addQuizButton;

    /**
     * The adapter matching Quiz objects to quiz display items.
     */
    private QuizAdapter quizAdapter;

    /**
     * The area showing the current user's quizzes for a specific course.
     */
    private RecyclerView quizzesRecyclerView;

    /**
     * The role of the current users.
     */
    private String role;

    /**
     * This method is invoked when the activity starts and handles the logic for populating the
     * display with quizzes that a specific course has as well as creating the display based on
     * the user's role.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quizzes);

        try {
            courseName = SingleCourseActivity.courseInfo.getString("courseName");
        } catch (JSONException e) { Log.e("ERROR GETTING COURSENAME", e.toString()); }

        try {
            role = HomeActivity.userInfo.getString("role");
        } catch (JSONException e) { Log.e("ERROR GETTING USER ROLE", e.toString()); }

        backButton = findViewById(R.id.quizzes_back_btn);
        addQuizButton = findViewById(R.id.add_quiz_button);
        quizzesRecyclerView = findViewById(R.id.quizzes_recycler_view);

        if (role.equals("s")) {
            addQuizButton.setText("");
        }

        backButton.setOnClickListener(v -> {
            startActivity(new Intent(QuizzesActivity.this, HomeActivity.class)); });
        addQuizButton.setOnClickListener(v -> {
            Intent intent = new Intent(new Intent(QuizzesActivity.this, QuizWorkshopActivity.class));
            intent.putExtra("isNewQuiz", true);
            intent.putExtra("courseName", courseName);
            startActivity(intent);
        });

        quizList = new ArrayList<>();
        /* the edit button shows up for quizzes when the second argument is true */
        /* therefore it is only set to true when the user is not a student */
        quizAdapter = new QuizAdapter(quizList, !role.equals("s"), position -> {
            Quiz quiz = quizList.get(position); });
        quizzesRecyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        quizzesRecyclerView.setAdapter(quizAdapter);

        try {
            getCourseQuizzes(SingleCourseActivity.courseInfo.getString("courseName"));
        } catch (JSONException e) { Log.e("ERROR GETTING COURSE NAME", e.toString()); }
    }

    /**
     * This method gets the quizzes for a specific course from the database by the course name.
     *
     * @param courseName The name of a specific course.
     */
    private void getCourseQuizzes(String courseName) {
        String URL = "http://coms-3090-034.class.las.iastate.edu:8080/quiz/course/" + courseName;
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, URL, null,
                response -> {
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject currQuiz = response.getJSONObject(i);
                            int currQuizID = currQuiz.getInt("id");
                            String currQuizName = currQuiz.getString("quizName");
                            addQuizToList(i, currQuizID, currQuizName);
                        } catch (JSONException e) { throw new RuntimeException(e); }
                    }
                },
                error -> { Log.e("ERROR GETTING COURSE QUIZZES", error.toString()); }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrayRequest);
    }

    private void addQuizToList(int quizListIndex, int quizID, String quizName) {
        String URL = "http://coms-3090-034.class.las.iastate.edu:8080/quizzes/" + quizID + "/grade/" + HomeActivity.userID;
        JsonObjectRequest jsonObjRequest = new JsonObjectRequest(
                URL,
                response -> {
                    try {
                        response.getString("message");
                        quizList.add(new Quiz(quizName, quizID));
                        quizAdapter.notifyItemInserted(quizListIndex);
                    } catch (JSONException e1) {
                        try { Log.i("GRADE", response.getString("grade"));
                        } catch (JSONException e2) { Log.e("ERROR GETTING QUIZ", e2.toString()); }
                    }
                },
                error -> { Log.e("ERROR GETTING QUIZ INFORMATION", error.toString()); }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjRequest);
    }

    /**
     * @author Cade N. Collison
     *
     * Class that is responsible for matching stsep objects to the display of quizzes for a course.
     */
    public class QuizAdapter extends RecyclerView.Adapter<QuizViewHolder> {

        /**
         * The list of quizzes for a specific course.
         */
        private List<Quiz> quizList;

        /**
         * The boolean value for whether a course can be edited based on the user's role. It can only
         * be edited if the user is an instructor or TA.
         */
        private boolean canEdit;

        /**
         * The click listener that handles click logic on the quizzes.
         */
        private OnItemClickListener clickListener;

        /**
         * Constructor for Quiz adapter which is dependent on a list of quizzes, edit boolean, and
         * click listener.
         *
         * @param quizList The list of quizzes for a specific course.
         * @param canEdit The boolean value for whether a quiz can be edited.
         * @param clickListener The click listener that handles click logic on a quiz.
         */
        public QuizAdapter(List<Quiz> quizList, boolean canEdit, OnItemClickListener clickListener) {
            this.quizList = quizList;
            this.canEdit = canEdit;
            this.clickListener = clickListener;
        }

        /**
         * This method returns a view holder for a quiz inside of the quiz display.
         *
         * @param parent The ViewGroup into which the new View will be added after it is bound to
         *               an adapter position.
         * @param ViewType The view type of the new View.
         *
         * @return QuizViewHolder The view holder for a specific quiz.
         */
        @NonNull
        @Override
        public QuizViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int ViewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.quiz_item, parent, false);
            return new QuizViewHolder(view, clickListener);
        }

        /**
         * This method binds a specific quiz to a Quiz object in the quiz list.
         *
         * @param holder The ViewHolder which should be updated to represent the contents of the
         *        item at the given position in the data set.
         * @param position The position of the item within the adapter's data set.
         */
        @Override
        public void onBindViewHolder(@NonNull QuizViewHolder holder, int position) {
            Quiz quiz = quizList.get(position);
            holder.quizName.setText(quiz.getQuizName());
            holder.editQuiz.setTag(quiz.getQuizId());
            holder.removeButton.setTag(quiz.getQuizId());
            if (canEdit) { holder.removeButton.setVisibility(View.VISIBLE); }
            else { holder.takeQuizButton.setVisibility(View.VISIBLE); }
        }

        /**
         * This method returns the size of the quiz list.
         *
         * @return int The number of quizzes in the quiz list.
         */
        @Override
        public int getItemCount() { return quizList.size(); }
    }

    /**
     * @author Cade N. Collison
     *
     * Class that handels the logic for displaying individual quizzes.
     */
    public static class QuizViewHolder extends RecyclerView.ViewHolder {
        TextView quizName;
        ImageButton editQuiz;
        Button takeQuizButton;
        Button removeButton;

        /**
         * The method makes the view holder for a quiz.
         *
         * @param itemView The view that a quiz will hold.
         * @param clickListener The click listener that handles the logic for clicks on a quiz.
         */
        public QuizViewHolder(@NonNull View itemView, OnItemClickListener clickListener) {
            super(itemView);

            itemView.setOnClickListener(v -> { clickListener.onItemClick(getAdapterPosition()); });

            quizName = itemView.findViewById(R.id.quiz_name);
            editQuiz = itemView.findViewById(R.id.edit_quiz);
            takeQuizButton = itemView.findViewById(R.id.take_quiz_button);
            removeButton = itemView.findViewById(R.id.remove_quiz_button);

            editQuiz.setOnClickListener(v -> {
                Context ctx = itemView.getContext();
                Intent intent = new Intent(ctx, QuizWorkshopActivity.class);
                intent.putExtra("isNewQuiz", false);
                intent.putExtra("name", quizName.getText().toString());
                intent.putExtra("quizID", (Integer) editQuiz.getTag());
                ctx.startActivity(intent);
            });

            removeButton.setOnClickListener(v -> {
                Context ctx = itemView.getContext();
                Intent intent = new Intent(ctx, QuizzesActivity.class);
                String URL = "http://coms-3090-034.class.las.iastate.edu:8080/quiz/"+
                        removeButton.getTag() + "/" + HomeActivity.userID;
                JsonRequester.deleteReq(null, URL, itemView.getContext());
                ctx.startActivity(intent);
            });

            takeQuizButton.setOnClickListener(v -> {
                Context ctx = itemView.getContext();
                Intent intent = new Intent(ctx, TakingQuizActivity.class);
                intent.putExtra("name", quizName.getText().toString());
                intent.putExtra("quizID", (Integer) editQuiz.getTag());
                ctx.startActivity(intent);
            });
        }
    }

    /**
     * Interface the handles click logic on a quiz.
     */
    public interface OnItemClickListener {

        /**
         * This method is a base method to be implemented for when a quiz is clicked.
         *
         * @param position The index of the quiz in the larger quiz list structure.
         */
        void onItemClick(int position);
    }

    /**
     * Class that holds the information about a specific quiz that can be used by the QuizViewHolder
     * display information.
     */
    private class Quiz {

        /**
         * The name of this quiz.
         */
        private String quizName;

        /**
         * The unique database id of this quiz.
         */
        private int id;

        /**
         * Constructor for this quiz.
         *
         * @param quizName The name of the quiz.
         * @param id The database id of this quiz.
         */
        public Quiz(String quizName, int id) {
            this.quizName = quizName;
            this.id = id;
        }

        /**
         * This method returns the name of this quiz.
         *
         * @return String The name of this quiz.
         */
        public String getQuizName() { return quizName; }

        /**
         * This method returns the database id of this quiz.
         *
         * @return int The database id of this quiz.
         */
        public int getQuizId() { return id; }
    }
}
