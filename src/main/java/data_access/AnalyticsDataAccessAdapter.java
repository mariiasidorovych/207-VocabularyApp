package data_access;

import entity.QuizResult;
import use_case.learning_analytics.AnalyticsDataAccessInterface;
import use_case.save_vocab.SavedVocabularyDataAccessInterface;

import java.util.List;

public class AnalyticsDataAccessAdapter implements AnalyticsDataAccessInterface {

    private final JsonQuizResultDataAccessObject jsonQuizResultDataAccessObject;
    private final SavedVocabularyDataAccessInterface savedVocabulary;

    public AnalyticsDataAccessAdapter(JsonQuizResultDataAccessObject jsonQuizResultDataAccessObject,
                                      SavedVocabularyDataAccessInterface savedVocabulary) {
        this.jsonQuizResultDataAccessObject = jsonQuizResultDataAccessObject;
        this.savedVocabulary = savedVocabulary;
    }

    @Override
    public List<QuizResult> getQuizResults() {
        return jsonQuizResultDataAccessObject.getQuizResults();
    }

    @Override
    public int getSavedWordCount() {
        return savedVocabulary.getSavedWords().size();
    }
}
