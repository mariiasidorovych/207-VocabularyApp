package use_case.save_vocab;

import entity.Word;
import java.util.List;
import java.util.Optional;

public class VocabInteractor {

    private final DictionaryLookupDataAccessInterface dictionary;
    private final SavedVocabularyDataAccessInterface savedVocabulary;

    public VocabInteractor(
            DictionaryLookupDataAccessInterface dictionary,
            SavedVocabularyDataAccessInterface savedVocabulary) {

        this.dictionary = dictionary;
        this.savedVocabulary = savedVocabulary;
    }

    public Optional<Word> searchWord(String word) {
        return dictionary.lookupWord(word);
    }

    public boolean saveWord(Word word) {
        return savedVocabulary.saveWord(word);
    }

    public List<Word> getSavedWords() {
        return savedVocabulary.getSavedWords();
    }
}
