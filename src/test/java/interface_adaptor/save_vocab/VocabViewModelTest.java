package interface_adaptor.save_vocab;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VocabViewModelTest {

  @Test
  void searchSuccessNotifiesObserver() {
    VocabViewModel viewModel = new VocabViewModel();
    AtomicInteger notifications = new AtomicInteger();

    viewModel.addPropertyChangeListener(event -> {
      if ("state".equals(event.getPropertyName())) {
        notifications.incrementAndGet();
      }
    });

    viewModel.setSearchResult(
        "hello",
        "Noun\n• A greeting."
    );

    assertEquals(1, notifications.get());
    assertEquals("hello", viewModel.getWord());
    assertEquals(
        "Noun\n• A greeting.",
        viewModel.getMeaning()
    );
    assertFalse(viewModel.isError());
  }

  @Test
  void searchFailureClearsPreviousResult() {
    VocabViewModel viewModel = new VocabViewModel();

    viewModel.setSearchResult("hello", "A greeting.");
    viewModel.setSearchFailure("Word not found.");

    assertEquals("", viewModel.getWord());
    assertEquals("", viewModel.getMeaning());
    assertEquals(
        "Word not found.",
        viewModel.getMessage()
    );
    assertTrue(viewModel.isError());
  }

  @Test
  void saveFailureNotifiesObserver() {
    VocabViewModel viewModel = new VocabViewModel();
    AtomicInteger notifications = new AtomicInteger();

    viewModel.addPropertyChangeListener(event -> {
      if ("state".equals(event.getPropertyName())) {
        notifications.incrementAndGet();
      }
    });

    viewModel.setMessage(
        "This word is already saved.",
        true
    );

    assertEquals(1, notifications.get());
    assertTrue(viewModel.isError());
    assertEquals(
        "This word is already saved.",
        viewModel.getMessage()
    );
  }
}
