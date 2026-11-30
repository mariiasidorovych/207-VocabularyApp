package use_case.save_vocab;

import entity.Word;
import java.util.Optional;

public interface DictionaryLookupDataAccessInterface {

    Optional<Word> lookupWord(String word);

}
