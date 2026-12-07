package data_access;

import entity.QuizResult;
import entity.Word;
import use_case.save_vocab.SavedVocabularyDataAccessInterface;
import use_case.vocab_quiz.QuizDataAccessInterface;

import java.util.List;

public class SavedVocabularyQuizAdapter implements QuizDataAccessInterface {

    private final SavedVocabularyDataAccessInterface savedVocabulary;
    private final JsonQuizResultDataAccessObject resultStore;

    public SavedVocabularyQuizAdapter(
            SavedVocabularyDataAccessInterface savedVocabulary,
            JsonQuizResultDataAccessObject resultStore) {
        this.savedVocabulary = savedVocabulary;
        this.resultStore = resultStore;
    }

    @Override
    public List<Word> getSavedWords() {
        return savedVocabulary.getSavedWords();
    }

    @Override
    public void saveQuizResult(QuizResult result) {
        resultStore.saveQuizResult(result);
    }
}