package com.example.lexurefrontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TakingQuizActivity extends AppCompatActivity {
    private int quizID;
    private JSONObject quizJSON;
    private int correctIndex;
    private int answerPickedIndex;
    private TextView backButton;
    private TextView headerText;
    private TextView questionText;
    private TextView correctResultDisplay;
    private TextView incorrectResultDisplay;
    private List<RadioButton> radioButtons;
    private RadioButton radio1;
    private RadioButton radio2;
    private RadioButton radio3;
    private RadioButton radio4;
    private List<TextView> answerTexts;
    private TextView answerText1;
    private TextView answerText2;
    private TextView answerText3;
    private TextView answerText4;
    private Button submitButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_taking_quiz);

        quizJSON = new JSONObject();

        backButton = findViewById(R.id.taking_quiz_back_btn);
        headerText = findViewById(R.id.taking_quiz_header_text);
        questionText = findViewById(R.id.question_text);
        correctResultDisplay = findViewById(R.id.correct);
        incorrectResultDisplay = findViewById(R.id.incorrect);
        radioButtons = new ArrayList<>();
        radioButtons.add(radio1 = findViewById(R.id.radio_1));
        radioButtons.add(radio2 = findViewById(R.id.radio_2));
        radioButtons.add(radio3 = findViewById(R.id.radio_3));
        radioButtons.add(radio4 = findViewById(R.id.radio_4));
        answerTexts = new ArrayList<>();
        answerTexts.add(answerText1 = findViewById(R.id.a_text));
        answerTexts.add(answerText2 = findViewById(R.id.b_text));
        answerTexts.add(answerText3 = findViewById(R.id.c_text));
        answerTexts.add(answerText4 = findViewById(R.id.d_text));
        submitButton = findViewById(R.id.submit_btn);

        Bundle extras = getIntent().getExtras();
        quizID = extras.getInt("quizID");

        backButton.setOnClickListener(v -> {
            startActivity(new Intent(TakingQuizActivity.this, QuizzesActivity.class));
        });

        radioButtons.forEach(radioButton -> {
            radioButton.setOnClickListener(v -> {
                answerPickedIndex = Integer.parseInt(radioButton.getTag().toString());
            });
        });

        submitButton.setOnClickListener(v -> {
            String URL = "http://coms-3090-034.class.las.iastate.edu:8080/quizzes/" +
                    quizID + "/submit/" + HomeActivity.userID + "/" + answerPickedIndex;
            Log.i("Quiz submitted: ", URL);
            JsonRequester.postReq(null, URL, getApplicationContext());
            if (answerPickedIndex == correctIndex) {
                correctResultDisplay.setVisibility(View.VISIBLE);
            } else {
                incorrectResultDisplay.setVisibility(View.VISIBLE);
            }
            radioButtons.forEach(radioButton -> {
                radioButton.setVisibility(TextView.INVISIBLE);
            });
        });

        getQuizByID(extras.getInt("quizID"));
    }

    private void getQuizByID(int quizID) {
        String URL = "http://coms-3090-034.class.las.iastate.edu:8080/quiz/" + quizID;
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET, URL, null,
                response -> {
                    try {
                        quizJSON.put("quizName", response.getString("quizName"));
                        quizJSON.put("question", response.getString("question"));
                        quizJSON.put("answerOptions", response.getJSONArray("answerOptions"));
                        quizJSON.put("correctIndex", response.getInt("correctIndex"));
                        headerText.setText(quizJSON.getString("quizName"));
                        questionText.setText(quizJSON.getString("question"));
                        JSONArray quizAnswerTexts = quizJSON.getJSONArray("answerOptions");
                        for (int i = 0; i < quizAnswerTexts.length(); i++) {
                            answerTexts.get(i).setText(quizAnswerTexts.get(i).toString());
                        }
                        correctIndex = quizJSON.getInt("correctIndex");
                    } catch (JSONException e) { Log.e("ERROR GETTING QUIZ INFO", e.toString()); }
                },
                error -> { Log.i("ERROR GETTING QUIZ", error.toString()); }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjectRequest);
    }
}
