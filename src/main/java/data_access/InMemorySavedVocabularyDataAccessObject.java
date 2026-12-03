package data_access;

import entity.Word;
import use_case.save_vocab.SavedVocabularyDataAccessInterface;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class InMemorySavedVocabularyDataAccessObject
        implements SavedVocabularyDataAccessInterface {

    private final Map<String, Word> savedWords = new LinkedHashMap<>();

    @Override
    public boolean saveWord(Word word) {
        if (word == null || word.getWord().isBlank()) {
            throw new IllegalArgumentException("Word cannot be empty");
        }

        String key = word.getWord().trim().toLowerCase(Locale.ROOT);

        if (savedWords.containsKey(key)) {
            return false;
        }

        savedWords.put(key, word);
        return true;
    }

    @Override
    public List<Word> getSavedWords() {
        return List.copyOf(savedWords.values());
    }
}
