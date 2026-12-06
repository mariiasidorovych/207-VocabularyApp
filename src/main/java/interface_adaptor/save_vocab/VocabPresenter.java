package interface_adaptor.save_vocab;

import use_case.save_vocab.VocabOutputBoundary;
import use_case.save_vocab.VocabOutputData;

public class VocabPresenter implements VocabOutputBoundary {

  private final VocabViewModel viewModel;

  public VocabPresenter(VocabViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSearchSuccessView(VocabOutputData outputData) {
    viewModel.setSearchResult(
        outputData.getWord(),
        outputData.getMeaning()
    );
  }

  @Override
  public void prepareSearchFailView(String errorMessage) {
    viewModel.setSearchFailure(errorMessage);
  }

  @Override
  public void prepareSaveSuccessView(String message) {
    viewModel.setMessage(message, false);
  }

  @Override
  public void prepareSaveFailView(String errorMessage) {
    viewModel.setMessage(errorMessage, true);
  }
}
