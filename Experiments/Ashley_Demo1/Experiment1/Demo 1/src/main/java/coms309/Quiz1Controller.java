package coms309;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

@RestController
public class QuizController {

    HashMap<String[], Quiz> quizQuestions = new HashMap<>();

    @PostMapping("/quiz/question")
    public  String createQuestion(@RequestBody Quiz question) {
        System.out.println(question);
        quizQuestions.put(question.getAnswerOptions(), question);
        return "New task created: "+ question.getAnswerOptions() + " answer: " + question.getCorrectIndex() + ".";
    }

    
}
