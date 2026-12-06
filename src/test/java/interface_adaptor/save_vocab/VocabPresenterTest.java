package interface_adaptor.save_vocab;

import use_case.save_vocab.DefinitionOutputData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.save_vocab.VocabOutputData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VocabPresenterTest {

  private VocabViewModel viewModel;
  private VocabPresenter presenter;

  @BeforeEach
  void setUp() {
    viewModel = new VocabViewModel();
    presenter = new VocabPresenter(viewModel);
  }


  @Test
  void searchSuccessFormatsDefinitionGroups() {
    DefinitionOutputData group = new DefinitionOutputData(
        "noun",
        List.of("A young cat.", "A small feline.")
    );

    VocabOutputData outputData = new VocabOutputData(
        "kitten",
        "A young cat",
        List.of(group)
    );

    presenter.prepareSearchSuccessView(outputData);

    assertEquals("kitten", viewModel.getWord());
    assertEquals(
        "Noun\n• A young cat.\n• A small feline.",
        viewModel.getMeaning()
    );
    assertFalse(viewModel.isError());
  }


  @Test
  void searchFailureUpdatesViewModel() {
    presenter.prepareSearchFailView("Word not found.");

    assertTrue(viewModel.isError());
    assertEquals("Word not found.", viewModel.getMessage());
    assertEquals("", viewModel.getWord());
  }

  @Test
  void saveSuccessUpdatesViewModel() {
    presenter.prepareSaveSuccessView(
        "Word saved successfully!"
    );

    assertEquals(
        "Word saved successfully!",
        viewModel.getMessage()
    );
    assertFalse(viewModel.isError());
  }

  @Test
  void duplicateSaveReportsFailure() {
    presenter.prepareSaveFailView(
        "This word is already saved."
    );

    assertTrue(viewModel.isError());
    assertEquals(
        "This word is already saved.",
        viewModel.getMessage()
    );
  }
}
