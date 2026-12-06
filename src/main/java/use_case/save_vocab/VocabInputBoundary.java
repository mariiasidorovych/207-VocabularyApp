package use_case.save_vocab;

import entity.Word;
import java.util.List;
import java.util.Optional;

public interface VocabInputBoundary {

  Optional<Word> searchWord(String word);

  boolean saveWord(Word word);

  List<Word> getSavedWords();
}
