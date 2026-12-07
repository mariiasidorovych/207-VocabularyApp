package data_access;

import entity.QuizResult;

import java.util.ArrayList;
import java.util.List;

public class JsonQuizDataAccessObject {
    private final List<QuizResult> quizResults = new ArrayList<>();

    public JsonQuizDataAccessObject() {
    }

    public void saveQuizResult(QuizResult result) {
        quizResults.add(result);
    }

    public List<QuizResult> getQuizResults() {
        return List.copyOf(quizResults);
    }

}
