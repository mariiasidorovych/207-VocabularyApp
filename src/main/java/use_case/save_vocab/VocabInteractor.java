package use_case.save_vocab;

import entity.Word;
import entity.DefinitionGroup;
import java.util.ArrayList;

import java.util.List;
import java.util.Optional;

public class VocabInteractor implements VocabInputBoundary {

    private final DictionaryLookupDataAccessInterface dictionary;
    private final SavedVocabularyDataAccessInterface savedVocabulary;
    private final VocabOutputBoundary outputBoundary;

    private Word selectedWord;

    public VocabInteractor(
        DictionaryLookupDataAccessInterface dictionary,
        SavedVocabularyDataAccessInterface savedVocabulary,
        VocabOutputBoundary outputBoundary) {

        this.dictionary = dictionary;
        this.savedVocabulary = savedVocabulary;
        this.outputBoundary = outputBoundary;
    }


    @Override
    public void searchWord(String word) {
        selectedWord = null;

        try {
            Optional<Word> result = dictionary.lookupWord(word);

            if (result.isPresent()) {
                selectedWord = result.get();

                List<DefinitionOutputData> groups = new ArrayList<>();

                for (DefinitionGroup group
                    : selectedWord.getDefinitionGroups()) {

                    groups.add(
                        new DefinitionOutputData(
                            group.getPartOfSpeech(),
                            group.getDefinitions()
                        )
                    );
                }

                VocabOutputData outputData =
                    new VocabOutputData(
                        selectedWord.getWord(),
                        selectedWord.getMeaning(),
                        groups
                    );

                outputBoundary.prepareSearchSuccessView(outputData);

            } else {
                outputBoundary.prepareSearchFailView(
                    "Word not found."
                );
            }

        } catch (IllegalStateException exception) {
            outputBoundary.prepareSearchFailView(
                "Unable to search for the word: "
                    + exception.getMessage()
            );
        }
    }


    @Override
    public void saveSelectedWord() {
        if (selectedWord == null) {
            outputBoundary.prepareSaveFailView(
                "Search for a word before saving."
            );
            return;
        }

        try {
            boolean saved = savedVocabulary.saveWord(selectedWord);

            if (saved) {
                outputBoundary.prepareSaveSuccessView(
                    "Word saved successfully!"
                );
            } else {
                outputBoundary.prepareSaveFailView(
                    "This word is already saved."
                );
            }
        } catch (IllegalStateException exception) {
            outputBoundary.prepareSaveFailView(
                "Unable to save the word: "
                    + exception.getMessage()
            );
        }
    }

    public List<Word> getSavedWords() {
        return savedVocabulary.getSavedWords();
    }
}
