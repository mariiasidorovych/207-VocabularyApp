package use_case.flashcard;

import entity.Deck;
import entity.DefinitionGroup;
import entity.Word;
import java.util.Collections;

import java.util.ArrayList;
import java.util.List;

public class FlashcardInteractor implements FlashcardInputBoundary {

    private final FlashcardUserDataAccessInterface userDataAccessObject;
    private final FlashcardOutputBoundary flashcardPresenter;

    private Deck deck;
    private int currCardIndex;
    private boolean showingDefinitions;

    public FlashcardInteractor(
        FlashcardUserDataAccessInterface userDataAccessObject,
        FlashcardOutputBoundary flashcardPresenter) {

        this.userDataAccessObject = userDataAccessObject;
        this.flashcardPresenter = flashcardPresenter;
        this.deck = userDataAccessObject.retrieveSavedWords();
        this.currCardIndex = 0;
        this.showingDefinitions = false;
    }

    @Override
    public void execute(FlashcardInputData inputData) {
        String action = inputData.getAction();

        if ("refresh".equals(action)) {
            executeRefresh();
        } else if (deck.size() == 0) {
            showEmptyMessage();
        } else if ("flip".equals(action)) {
            executeFlip();
        } else if ("next".equals(action)) {
            executeNext();
        }
    }

    private void executeRefresh() {
        // Load saved vocabulary and shuffle a copy
        List<Word> shuffledWords = new ArrayList<>(
            userDataAccessObject.retrieveSavedWords().getCards()
        );

        Collections.shuffle(shuffledWords);

        deck = new Deck(shuffledWords);

        currCardIndex = 0;
        showingDefinitions = false;

        if (deck.size() == 0) {
            showEmptyMessage();
        } else {
            showCurrentWord();
        }
    }


    private void executeNext() {
        if (currCardIndex < deck.size() - 1) {
            currCardIndex++;
        } else {
            currCardIndex = 0;
        }

        showingDefinitions = false;
        showCurrentWord();
    }

    private void executeFlip() {
        showingDefinitions = !showingDefinitions;

        if (showingDefinitions) {
            showCurrentDefinitions();
        } else {
            showCurrentWord();
        }
    }

    private void showCurrentWord() {
        Word word = deck.get(currCardIndex);

        flashcardPresenter.changeCard(
            new FlashcardOutputData(word.getWord())
        );
    }

    private void showCurrentDefinitions() {
        Word word = deck.get(currCardIndex);

        List<FlashcardDefinitionData> groups = new ArrayList<>();

        for (DefinitionGroup group : word.getDefinitionGroups()) {
            groups.add(
                new FlashcardDefinitionData(
                    group.getPartOfSpeech(),
                    group.getDefinitions()
                )
            );
        }

        flashcardPresenter.changeCard(
            new FlashcardOutputData(
                word.getMeaning(),
                true,
                groups
            )
        );
    }

    private void showEmptyMessage() {
        flashcardPresenter.changeCard(
            new FlashcardOutputData(
                "Save words in Discover to start practicing."
            )
        );
    }
}
