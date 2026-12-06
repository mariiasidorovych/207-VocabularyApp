package data_access;

import entity.Deck;
import entity.DeckFactory;
import entity.QuizResult;
import entity.Word;
import use_case.flashcard.FlashcardUserDataAccessInterface;
import use_case.vocab_quiz.QuizDataAccessInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserDataAccessObject {
    private final List<QuizResult> quizResults = new ArrayList<>();

    public UserDataAccessObject() {
    }

    @Override
    public void saveQuizResult(QuizResult result) {
        quizResults.add(result);
    }

    public List<QuizResult> getQuizResults() {
        return List.copyOf(quizResults);
    }

}
