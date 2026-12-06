package use_case.save_vocab;

import entity.Word;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VocabInteractorTest {

  @Test
  void searchSuccessReturnsResultThroughOutputBoundary() {
    DictionaryLookupDataAccessInterface dictionary =
        word -> Optional.of(new Word("hello", "A greeting"));

    FakeSavedVocabulary storage = new FakeSavedVocabulary();
    RecordingOutputBoundary output = new RecordingOutputBoundary();

    VocabInteractor interactor =
        new VocabInteractor(dictionary, storage, output);

    interactor.searchWord("hello");

    assertEquals("hello", output.foundWord);
  }

  @Test
  void searchFailureReportsWordNotFound() {
    DictionaryLookupDataAccessInterface dictionary =
        word -> Optional.empty();

    RecordingOutputBoundary output = new RecordingOutputBoundary();

    VocabInteractor interactor = new VocabInteractor(
        dictionary,
        new FakeSavedVocabulary(),
        output
    );

    interactor.searchWord("unknownword");

    assertEquals("Word not found.", output.searchError);
  }

  @Test
  void apiExceptionIsHandledByInteractor() {
    DictionaryLookupDataAccessInterface dictionary = word -> {
      throw new IllegalStateException("API unavailable");
    };

    RecordingOutputBoundary output = new RecordingOutputBoundary();

    VocabInteractor interactor = new VocabInteractor(
        dictionary,
        new FakeSavedVocabulary(),
        output
    );

    interactor.searchWord("hello");

    assertTrue(output.searchError.contains("API unavailable"));
  }

  @Test
  void duplicateSaveReportsFailure() {
    DictionaryLookupDataAccessInterface dictionary =
        word -> Optional.of(new Word("hello", "A greeting"));

    FakeSavedVocabulary storage = new FakeSavedVocabulary();
    RecordingOutputBoundary output = new RecordingOutputBoundary();

    VocabInteractor interactor =
        new VocabInteractor(dictionary, storage, output);

    interactor.searchWord("hello");
    interactor.saveSelectedWord();
    interactor.saveSelectedWord();

    assertEquals("This word is already saved.", output.saveError);
    assertEquals(1, storage.getSavedWords().size());
  }

  private static class FakeSavedVocabulary
      implements SavedVocabularyDataAccessInterface {

    private final List<Word> words = new ArrayList<>();

    @Override
    public boolean saveWord(Word word) {
      for (Word saved : words) {
        if (saved.getWord().equalsIgnoreCase(word.getWord())) {
          return false;
        }
      }

      words.add(word);
      return true;
    }

    @Override
    public List<Word> getSavedWords() {
      return List.copyOf(words);
    }
  }

  private static class RecordingOutputBoundary
      implements VocabOutputBoundary {

    private String foundWord;
    private String searchError;
    private String saveError;

    @Override
    public void prepareSearchSuccessView(VocabOutputData data) {
      foundWord = data.getWord();
    }

    @Override
    public void prepareSearchFailView(String message) {
      searchError = message;
    }

    @Override
    public void prepareSaveSuccessView(String message) {
      // No assertion needed for this test.
    }

    @Override
    public void prepareSaveFailView(String message) {
      saveError = message;
    }
  }
}
