package data_access;

import entity.QuizResult;
import entity.Word;
import use_case.learning_analytics.AnalyticsDataAccessInterface;
import use_case.vocab_quiz.QuizDataAccessInterface;

import java.util.ArrayList;
import java.util.List;

public class LearningDataAccessObject
        implements AnalyticsDataAccessInterface, QuizDataAccessInterface {

    private final UserDataAccessObject userDataAccess;
    private final List<QuizResult> quizResults = new ArrayList<>();

    public LearningDataAccessObject(UserDataAccessObject userDataAccess) {
        this.userDataAccess = userDataAccess;
    }

    @Override
    public List<Word> getSavedWords() {
        return List.copyOf(
                userDataAccess.retrieveSavedWords().getCards()
        );
    }

    @Override
    public int getSavedWordCount() {
        return getSavedWords().size();
    }

    @Override
    public void saveQuizResult(QuizResult result) {
        quizResults.add(result);
    }

    @Override
    public List<QuizResult> getQuizResults() {
        return List.copyOf(quizResults);
    }
}
