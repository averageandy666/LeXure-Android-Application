package src.main.java.coms309;

import java.util.ArrayList;

public class Question {

    private final String question;
    private final ArrayList<String> options;
    private final int correct;

    public Question(String question, ArrayList<String> options, int correct){
        this.question = question;
        this.options = options;
        this.correct = correct;
    }

    public String getQuestion(){
        return question;
    }

    public ArrayList<String> getAnswerOptions(){
        return options;
    }

    public int getCorrect(){
        return correct;
    }

}
