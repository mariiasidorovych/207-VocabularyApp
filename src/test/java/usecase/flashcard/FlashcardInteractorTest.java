package usecase.flashcard;

import data_access.UserDataAccessObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.flashcard.FlashcardInputBoundary;
import use_case.flashcard.FlashcardInputData;
import use_case.flashcard.FlashcardInteractor;
import use_case.flashcard.FlashcardOutputBoundary;
import use_case.flashcard.FlashcardOutputData;
import use_case.flashcard.FlashcardUserDataAccessInterface;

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
