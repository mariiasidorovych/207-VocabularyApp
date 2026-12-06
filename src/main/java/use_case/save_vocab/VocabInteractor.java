package use_case.save_vocab;

import entity.Word;
import java.util.List;
import java.util.Optional;

public class VocabInteractor implements VocabInputBoundary {

    private final DictionaryLookupDataAccessInterface dictionary;
    private final SavedVocabularyDataAccessInterface savedVocabulary;
    private final VocabOutputBoundary outputBoundary;

    public VocabInteractor(
        DictionaryLookupDataAccessInterface dictionary,
        SavedVocabularyDataAccessInterface savedVocabulary,
        VocabOutputBoundary outputBoundary) {

        this.dictionary = dictionary;
        this.savedVocabulary = savedVocabulary;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public Optional<Word> searchWord(String word) {
        try {
            Optional<Word> result = dictionary.lookupWord(word);

            if (result.isPresent()) {
                Word foundWord = result.get();

                VocabOutputData outputData = new VocabOutputData(
                    foundWord.getWord(),
                    foundWord.getMeaning()
                );

                outputBoundary.prepareSearchSuccessView(outputData);
            }
            else {
                outputBoundary.prepareSearchFailView(
                    "Word not found."
                );
            }

            return result;
        }
        catch (IllegalStateException exception) {
            outputBoundary.prepareSearchFailView(
                "Unable to search for the word: "
                    + exception.getMessage()
            );
            return Optional.empty();
        }
    }

    @Override
    public boolean saveWord(Word word) {
        try {
            boolean saved = savedVocabulary.saveWord(word);

            if (saved) {
                outputBoundary.prepareSaveSuccessView(
                    "Word saved successfully!"
                );
            }
            else {
                outputBoundary.prepareSaveFailView(
                    "This word is already saved."
                );
            }

            return saved;
        }
        catch (IllegalStateException exception) {
            outputBoundary.prepareSaveFailView(
                "Unable to save the word: "
                    + exception.getMessage()
            );
            return false;
        }
    }

    @Override
    public List<Word> getSavedWords() {
        return savedVocabulary.getSavedWords();
    }
}
