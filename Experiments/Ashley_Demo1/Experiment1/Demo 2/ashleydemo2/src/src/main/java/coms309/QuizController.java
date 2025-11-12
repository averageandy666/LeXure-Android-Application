package coms309;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Random;

@RestController
public class QuizController {

    ArrayList<Question> quizQuestions = new ArrayList<>();
    Random rand = new Random();

    @PostMapping("/quiz/question")
    public  String createQuestion(@RequestBody Question question) {
        quizQuestions.add(question);
        return "New question created: " + question.getQuestion() + ", options: " + question.getAnswerOptions() + ", answer: " + question.getCorrect() + ".";
    }

    @GetMapping("/quiz/get")
    public Question getQuestion() {
        return quizQuestions.get(rand.nextInt(quizQuestions.size()));
    }

    @GetMapping("/quiz/check/{id}/{answer}")
    public Boolean checkAnswer(@PathVariable int id, @PathVariable int answer) {
        Question thisQuestion = quizQuestions.get(id-1);
        return (thisQuestion.getCorrect() == answer);
    }
}
