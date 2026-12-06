package data_access;

import entity.Deck;
import entity.DeckFactory;
import use_case.flashcard.FlashcardUserDataAccessInterface;
import use_case.save_vocab.SavedVocabularyDataAccessInterface;

public class SavedVocabularyFlashcardAdapter
    implements FlashcardUserDataAccessInterface {

  private final SavedVocabularyDataAccessInterface savedVocabulary;

  public SavedVocabularyFlashcardAdapter(
      SavedVocabularyDataAccessInterface savedVocabulary) {
    this.savedVocabulary = savedVocabulary;
  }

  @Override
  public Deck retrieveSavedWords() {
    DeckFactory deckFactory = new DeckFactory();

    return deckFactory.create(
        savedVocabulary.getSavedWords()
    );
  }
}
