package data_access;

import entity.QuizResult;

import java.util.ArrayList;
import java.util.List;

public class UserDataAccessObject {
    private final List<QuizResult> quizResults = new ArrayList<>();

    public UserDataAccessObject() {
    }

    public void saveQuizResult(QuizResult result) {
        quizResults.add(result);
    }

    public List<QuizResult> getQuizResults() {
        return List.copyOf(quizResults);
    }

}
