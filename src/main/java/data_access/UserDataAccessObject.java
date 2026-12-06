package data_access;

import entity.Deck;
import entity.DeckFactory;
import entity.QuizResult;
import entity.Word;
import use_case.flashcard.FlashcardUserDataAccessInterface;
import use_case.learning_analytics.AnalyticsDataAccessInterface;
import use_case.vocab_quiz.QuizDataAccessInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserDataAccessObject implements AnalyticsDataAccessInterface,
        FlashcardUserDataAccessInterface,
        QuizDataAccessInterface {
    private String databaseName;
    private final List<QuizResult> quizResults = new ArrayList<>();

    public UserDataAccessObject(String databaseName){
        this.databaseName = databaseName;
    }

    @Override
    public Deck retrieveSavedWords() {
        Map<String,String> testWords = databaseSim();
        DeckFactory deckFactory = new DeckFactory();
        Deck deck = deckFactory.create(testWords);
        return deck;
        //TODO: implement this method
    }

    @Override
    public List<Word> getSavedWords() {
        List<Word> words = new ArrayList<>();
        for (Map.Entry<String, String> entry : databaseSim().entrySet()) {
            words.add(new Word(entry.getKey(), entry.getValue()));
        }
        return words;
    }

    @Override
    public void saveQuizResult(QuizResult result) {
        quizResults.add(result);
    }

    @Override
    public List<QuizResult> getQuizResults() {
        return List.copyOf(quizResults);
    }

    @Override
    public int getSavedWordCount() {
        return databaseSim().size();
    }

    public Map<String,String> databaseSim(){
        Map<String, String> testWords = new HashMap<>();
        testWords.put("architecture", "the art and science of designing and making buildings, or the style of a building");
        testWords.put("design", "to make or draw plans for something, for example clothes or buildings");
        testWords.put("implement", "to start using a plan or system");
        testWords.put("egg", "the oval object with a hard shell that is produced by female birds, especially chickens, sometimes eaten as food");
        return testWords;
    }
}