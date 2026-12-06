package interface_adaptor.save_vocab;

import use_case.save_vocab.DefinitionOutputData;
import use_case.save_vocab.VocabOutputBoundary;
import use_case.save_vocab.VocabOutputData;

import java.util.List;

public class VocabPresenter implements VocabOutputBoundary {

  private final VocabViewModel viewModel;

  public VocabPresenter(VocabViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSearchSuccessView(VocabOutputData outputData) {
    String formattedMeaning = formatDefinitions(
        outputData.getDefinitionGroups(),
        outputData.getMeaning()
    );

    viewModel.setSearchResult(
        outputData.getWord(),
        formattedMeaning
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

  private String formatDefinitions(
      List<DefinitionOutputData> groups,
      String fallbackMeaning) {

    if (groups.isEmpty()) {
      return fallbackMeaning;
    }

    StringBuilder formatted = new StringBuilder();

    for (DefinitionOutputData group : groups) {
      if (group.getDefinitions().isEmpty()) {
        continue;
      }

      String part = group.getPartOfSpeech();

      String heading =
          Character.toUpperCase(part.charAt(0))
              + part.substring(1);

      formatted.append(heading).append("\n");

      for (String definition : group.getDefinitions()) {
        formatted.append("• ")
            .append(definition)
            .append("\n");
      }

      formatted.append("\n");
    }

    if (formatted.isEmpty()) {
      return fallbackMeaning;
    }

    return formatted.toString().trim();
  }
}
