package com.example.lexurefrontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.PixelCopy;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Class that handles the logic for creating a quiz and the displays of this activity.
 */
public class QuizWorkshopActivity extends AppCompatActivity {

    /**
     * The database id of a specific quiz.
     */
    int quizID;

    /**
     * The name of the course that a quiz of being added to.
     */
    String courseName;

    /**
     * The button to click to to go back to the previous page.
     */
    private TextView backButton;

    /**
     * The text display for the course name.
     */
    private TextView headerText;

    /**
     * The edit input text area for the quiz name.
     */
    private EditText quizNameInput;

    /**
     * The edit input text for the question of the quiz.
     */
    private EditText questionInput;

    /**
     * The list of options for the correct pick.
     */
    private List<EditText> optionInputs;

    /**
     * The first input edit text area for the first multiple choice option.
     */
    private EditText optionInput1;

    /**
     * The second input edit text area for the second multiple choice option.
     */
    private EditText optionInput2;

    /**
     * The third input edit text area for the third multiple choice option.
     */
    private EditText optionInput3;

    /**
     * The fourth input edit text area for the fourth multiple choice option.
     */
    private EditText optionInput4;

    /**
     * The list of buttons for multiple choice option.
     */
    private List<RadioButton> radios;

    /**
     * The first multiple checkbox to choose as the correct answer.
     */
    private RadioButton radioA;

    /**
     * The second multiple checkbox to choose as the correct answer.
     */
    private RadioButton radioB;

    /**
     * The third multiple checkbox to choose as the correct answer.
     */
    private RadioButton radioC;

    /**
     * The fourth multiple checkbox to choose as the correct answer.
     */
    private RadioButton radioD;

    /**
     * The abstract button for whether the quiz is being created or confirming the edit of the quiz.
     */
    private Button workshopActionButton;

    /**
     * The loaded existing quiz to be edited.
     */
    private JSONObject loadQuiz;

    /**
     * This method is invoked when the activity starts populates the display for each option to edit
     * on the quiz. Visibilities of the display is based on whether the quiz is being edited or if
     * a quiz is being created.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_workshop);

        backButton = findViewById(R.id.workshop_back_btn);
        headerText = findViewById(R.id.workshop_header_text);
        quizNameInput = findViewById(R.id.quiz_name_input);
        questionInput = findViewById(R.id.question_input);
        optionInputs = new ArrayList<>();
        optionInputs.add(optionInput1 = findViewById(R.id.option_1));
        optionInputs.add(optionInput2 = findViewById(R.id.option_2));
        optionInputs.add(optionInput3 = findViewById(R.id.option_3));
        optionInputs.add(optionInput4 = findViewById(R.id.option_4));
        radios = new ArrayList<>();
        radios.add(radioA = findViewById(R.id.answer_0));
        radios.add(radioB = findViewById(R.id.answer_1));
        radios.add(radioC = findViewById(R.id.answer_2));
        radios.add(radioD = findViewById(R.id.answer_3));
        workshopActionButton = findViewById(R.id.workshop_action_btn);

        Bundle extras = getIntent().getExtras();
        try {
            courseName = SingleCourseActivity.courseInfo.getString("courseName");
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        backButton.setOnClickListener(v -> {
            startActivity(new Intent(QuizWorkshopActivity.this, QuizzesActivity.class).putExtra("courseName", courseName));
        });

        if (extras.getBoolean("isNewQuiz")) {
            headerText.setText("New Quiz");
            workshopActionButton.setText("Add Quiz");
        } else {
            quizID = extras.getInt("quizID");
            headerText.setText("Edit Quiz");
            workshopActionButton.setText("Update Quiz");
            getQuizByID(quizID);
        }

        workshopActionButton.setOnClickListener(v -> {
            JSONObject quiz = new JSONObject();
            try {
                if (extras.getBoolean("isNewQuiz")) {
                    quiz.put("quizName", quizNameInput.getText().toString());
                    quiz.put("question", questionInput.getText().toString());
                    JSONArray optionsJSONArr = new JSONArray();
                    optionInputs.forEach(option -> {
                        if (!option.getText().toString().isEmpty()) {
                            optionsJSONArr.put(option.getText().toString()); }});
                    quiz.put("answerOptions", optionsJSONArr);
                    radios.forEach(radio -> {
                        if (radio.isChecked()) {
                            int index = Integer.parseInt(radio.getTag().toString());
                            try {
                                quiz.put("correctIndex", index);
                            } catch (JSONException e) { Log.e("ERROR GETTING CORRECT INDEX", e.toString()); }
                        }
                    });
                    addNewQuiz(quiz, courseName);
                    startActivity(new Intent(QuizWorkshopActivity.this, QuizzesActivity.class));
                } else {
                    getQuizByID(quizID);
                    startActivity(new Intent(QuizWorkshopActivity.this, QuizzesActivity.class));
                }
            } catch (JSONException e) {
                Log.e("ERROR ADDING ELEMENTS TO QUIZ JSON", e.toString());
            }
        });
    }

    /**
     * This method is called when the instructor confirms the creation of a quiz and send a request
     * to the database to create it.
     *
     * @param quizContents The fields for the new quiz.
     * @param courseName The name of the course that the quiz is being added to.
     */
    private void addNewQuiz(JSONObject quizContents, String courseName) {
        String URL = "http://coms-3090-034.class.las.iastate.edu:8080/quiz/add/" + courseName + "/" + HomeActivity.userID;
        JsonRequester.postReq(quizContents, URL, getApplicationContext());
    }

    /**
     * This method gets a specific quiz from the database based on the quiz's id.
     *
     * @param quizID The id of the quiz to be retrieved.
     */
    private void getQuizByID(int quizID) {
        String URL = "http://coms-3090-034.class.las.iastate.edu:8080/quiz/" + quizID;
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET, URL, null,
                response -> {
                    JSONObject loadedQuiz = response;
                    updateQuiz(loadedQuiz, quizID, HomeActivity.userID);
                },
                error -> { Log.e("ERROR GETTING QUIZ", error.toString()); }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjectRequest);
    }

    /**
     * This method edits a quiz based on a quiz id.
     *
     * @param loadedQuiz The loaded existing quiz to be edited.
     * @param quizID The database id of the quiz to be edited.
     * @param userID The database id of the current instructor.
     */
    private void updateQuiz(JSONObject loadedQuiz, int quizID, int userID) {
        if (!quizNameInput.getText().toString().isEmpty()) {
            try {
                loadedQuiz.put("quizName", quizNameInput.getText().toString());
                Log.i("UPDATED QUIZNAME", "yes");
            } catch (JSONException e) { Log.e("ERROR UPDATING NEW QUIZ NAME", e.toString()); }
        }

        if (!questionInput.getText().toString().isEmpty()) {
            try {
                loadedQuiz.put("question", questionInput.getText().toString());
                Log.i("UPDATED QUESTION", "yes");
            } catch (JSONException e) { Log.e("ERROR UPDATING QUIZ QUESTION", e.toString()); }
        }

        JSONArray loadQuizOptions = null;
        try {
            loadQuizOptions = loadedQuiz.getJSONArray("answerOptions");
        } catch (JSONException e) { Log.e("ERROR GETTING LOADQUIZ ANSWER OPTIONS", e.toString()); }

        boolean updatedAnswerOptions = false;
        for (int i = 0; i < loadQuizOptions.length(); i++) {
            String currOptionText = optionInputs.get(i).getText().toString();
            if (!currOptionText.isEmpty()) {
                try {
                    loadQuizOptions.put(i, currOptionText);
                    updatedAnswerOptions = true;
                } catch (JSONException e) { Log.e("ERROR UPDATING OPTION TEXT", e.toString()); }
            }
        }
        if (updatedAnswerOptions) {
            try {
                loadedQuiz.put("answerOptions", loadQuizOptions);
                Log.i("UPDATED ANSWERS", "yes");
            } catch (JSONException e) { Log.e("ERROR UPDATING ANSWER OPTIONS", e.toString()); }
        }

        int loadQuizAnswerIndex = -1;
        try {
            loadQuizAnswerIndex = loadedQuiz.getInt("correctIndex");
        } catch (JSONException e) { Log.e("ERROR UPDATING CORRECT ANSWER INDEX", e.toString()); }

        for (int i = 0; i < radios.size(); i++) {
            if (radios.get(i).isActivated() && i != loadQuizAnswerIndex) {
                try {
                    loadedQuiz.put("correctIndex", i);
                    Log.i("UPDATED CORRECT INDEX", "yes");
                } catch (JSONException e) { Log.e("ERROR UPDATING CORRECT INDEX", e.toString()); }
            }
        }

        Log.i("UPDATED QUIZ", loadedQuiz.toString());

        String URL = "http://coms-3090-034.class.las.iastate.edu:8080/quiz/" + quizID + "/" + userID;

        JsonObjectRequest putReq = new JsonObjectRequest(
                Request.Method.PUT, URL, loadedQuiz,
                response -> { Log.i("SUCCESSFULLY UPDATED QUIZ", response.toString()); },
                error -> { Log.e("ERROR UPDATING QUIZ", error.toString()); }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(putReq);
    }
}
