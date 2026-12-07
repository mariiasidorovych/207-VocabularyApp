package data_access;

import entity.QuizResult;
import entity.Word;
import use_case.save_vocab.SavedVocabularyDataAccessInterface;
import use_case.vocab_quiz.QuizDataAccessInterface;

import java.util.ArrayList;
import java.util.List;

public class InMemoryQuizDataAccessObject {

    private final List<QuizResult> quizResults = new ArrayList<>();

    public void saveQuizResult(QuizResult result) {
        quizResults.add(result);
    }

    public List<QuizResult> getQuizResults() {
        return List.copyOf(quizResults);
    }
}