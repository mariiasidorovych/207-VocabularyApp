package use_case.save_vocab;

import entity.Word;

import java.util.Optional;

public class VocabInteractor {

    private final DictionaryLookupDataAccessInterface dictionary;

    public VocabInteractor(
            DictionaryLookupDataAccessInterface dictionary) {
        this.dictionary = dictionary;
    }

    public Optional<Word> searchWord(String word) {
        return dictionary.lookupWord(word);
    }
}
