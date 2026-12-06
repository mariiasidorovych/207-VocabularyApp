package data_access;

import entity.QuizResult;
import use_case.learning_analytics.AnalyticsDataAccessInterface;

import java.util.List;

public class AnalyticsDataAccessAdapter implements AnalyticsDataAccessInterface {

    private final UserDataAccessObject userDataAccessObject;

    public AnalyticsDataAccessAdapter(UserDataAccessObject userDataAccessObject) {
        this.userDataAccessObject = userDataAccessObject;
    }

    @Override
    public List<QuizResult> getQuizResults() {
        return userDataAccessObject.getQuizResults();
    }

    @Override
    public int getSavedWordCount() {
        return userDataAccessObject.getSavedWords().size();
    }
}