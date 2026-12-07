package use_case.flashcard;

import data_access.InMemorySavedVocabularyDataAccessObject;
import data_access.SavedVocabularyFlashcardAdapter;
import data_access.UserDataAccessObject;
import entity.Word;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.save_vocab.SavedVocabularyDataAccessInterface;

public class FlashcardInteractorTest {

    private FlashcardUserDataAccessInterface dataAccessInterface;

    @BeforeEach
    public void init() {
        SavedVocabularyDataAccessInterface vocabulary =
                new InMemorySavedVocabularyDataAccessObject();
        vocabulary.saveWord(new Word("architecture",
                "the art and science of designing and making buildings"));
        vocabulary.saveWord(new Word("design",
                "to make or draw plans for something"));
        vocabulary.saveWord(new Word("egg",
                "the oval object with a hard shell produced by female birds"));

        this.dataAccessInterface = new SavedVocabularyFlashcardAdapter(vocabulary);
    }

    @Test
    void flipTest(){
        FlashcardInputData data = new FlashcardInputData("flip", "architecture");
        FlashcardOutputBoundary flashcardOutputBoundary = new FlashcardOutputBoundary() {
            @Override
            public void changeCard(FlashcardOutputData outputData) {

            }
        };
        FlashcardInputBoundary flashcardInteractor = new FlashcardInteractor(dataAccessInterface, flashcardOutputBoundary);
        flashcardInteractor.execute(data);
    }

    @Test
    void nextText(){
        FlashcardInputData data = new FlashcardInputData("next", "architecture");
        FlashcardOutputBoundary flashcardOutputBoundary = new FlashcardOutputBoundary() {
            @Override
            public void changeCard(FlashcardOutputData outputData) {

            }
        };
        FlashcardInputBoundary flashcardInteractor = new FlashcardInteractor(dataAccessInterface, flashcardOutputBoundary);
        flashcardInteractor.execute(data);
    }
}
