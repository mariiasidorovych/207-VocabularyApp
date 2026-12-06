package interface_adaptor.save_vocab;

import use_case.save_vocab.VocabInputBoundary;

public class VocabController {

    private final VocabInputBoundary interactor;

    public VocabController(VocabInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void searchWord(String word) {
        interactor.searchWord(word);
    }

    public void saveSelectedWord() {
        interactor.saveSelectedWord();
    }
}
