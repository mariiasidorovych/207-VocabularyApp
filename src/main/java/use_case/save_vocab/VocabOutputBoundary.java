package use_case.save_vocab;

public interface VocabOutputBoundary {

  void prepareSearchSuccessView(VocabOutputData outputData);

  void prepareSearchFailView(String errorMessage);

  void prepareSaveSuccessView(String message);

  void prepareSaveFailView(String errorMessage);
}
