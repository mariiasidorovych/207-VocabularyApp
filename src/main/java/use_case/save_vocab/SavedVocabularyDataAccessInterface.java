package use_case.save_vocab;

import entity.Word;
import java.util.List;

public interface SavedVocabularyDataAccessInterface {

    boolean saveWord(Word word);

    List<Word> getSavedWords();
}
