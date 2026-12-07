package data_access;

import entity.QuizResult;
import use_case.learning_analytics.AnalyticsDataAccessInterface;
import use_case.save_vocab.SavedVocabularyDataAccessInterface;

import java.util.List;

public class AnalyticsDataAccessAdapter implements AnalyticsDataAccessInterface {

    private final JsonQuizDataAccessObject jsonQuizDataAccessObject;
    private final SavedVocabularyDataAccessInterface savedVocabulary;

    public AnalyticsDataAccessAdapter(JsonQuizDataAccessObject jsonQuizDataAccessObject,
                                      SavedVocabularyDataAccessInterface savedVocabulary) {
        this.jsonQuizDataAccessObject = jsonQuizDataAccessObject;
        this.savedVocabulary = savedVocabulary;
    }

    @Override
    public List<QuizResult> getQuizResults() {
        return jsonQuizDataAccessObject.getQuizResults();
    }

    @Override
    public int getSavedWordCount() {
        return savedVocabulary.getSavedWords().size();
    }
}
