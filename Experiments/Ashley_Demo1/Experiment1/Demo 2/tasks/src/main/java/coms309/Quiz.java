package coms309;

public class Quiz {

    private String question;
    private String[] answerOptions;
    private int correctIndex;
    private boolean isCorrectAnswer;

    public Quiz(String question, String[] answerOptions, int correctIndex){
        this.question = question;
        this.answerOptions = answerOptions;
        this.correctIndex = correctIndex;
        isCorrectAnswer = false;
    }

    public String getQuestion(){
        return question;
    }

    public String[] getAnswerOptions(){
        return answerOptions;
    }

    public int getCorrectIndex(){
        return correctIndex;
    }

    public boolean isCorrectAnswer(int answerIndex){
        return correctIndex == answerIndex;
    }
}
