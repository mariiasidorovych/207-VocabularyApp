package interface_adaptor.save_vocab;

import entity.Word;
import use_case.save_vocab.VocabInputBoundary;

import java.util.Optional;

public class VocabController {

    private final VocabInputBoundary interactor;

    public VocabController(VocabInputBoundary interactor) {
        this.interactor = interactor;
    }

    public Optional<Word> searchWord(String word) {
        return interactor.searchWord(word);
    }

    public boolean saveWord(Word word) {
        return interactor.saveWord(word);
    }
}
