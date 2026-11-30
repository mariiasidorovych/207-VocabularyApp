package use_case.flashcard;

import data_access.UserDataAccessObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FlashcardInteractorTest {

    private FlashcardUserDataAccessInterface dataAccessInterface;

    @BeforeEach
    public void init(){
        this.dataAccessInterface = new UserDataAccessObject("");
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
