package app;

import data_access.AnalyticsDataAccessAdapter;
import data_access.DictionaryApiDataAccessObject;
import data_access.JsonSavedVocabularyDataAccessObject;
import data_access.SavedVocabularyFlashcardAdapter;
import data_access.UserDataAccessObject;
import interface_adaptor.flashcard.FlashcardController;
import interface_adaptor.flashcard.FlashcardPresenter;
import interface_adaptor.flashcard.FlashcardViewModel;
import interface_adaptor.learning_analytics.AnalyticsController;
import interface_adaptor.learning_analytics.AnalyticsPresenter;
import interface_adaptor.learning_analytics.AnalyticsViewModel;
import interface_adaptor.save_vocab.VocabController;
import interface_adaptor.save_vocab.VocabPresenter;
import interface_adaptor.save_vocab.VocabViewModel;
import interface_adaptor.vocab_quiz.QuizController;
import interface_adaptor.vocab_quiz.QuizPresenter;
import interface_adaptor.vocab_quiz.QuizViewModel;
import use_case.flashcard.FlashcardInputBoundary;
import use_case.flashcard.FlashcardInteractor;
import use_case.learning_analytics.AnalyticsDataAccessInterface;
import use_case.learning_analytics.AnalyticsInteractor;
import use_case.save_vocab.SavedVocabularyDataAccessInterface;
import use_case.save_vocab.VocabInteractor;
import use_case.vocab_quiz.QuizInputBoundary;
import use_case.vocab_quiz.QuizInteractor;
import view.AnalyticsView;
import view.DiscoverView;
import view.FlashcardView;
import view.LandingView;
import view.QuizView;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;

public class Main {

  public static void main(String[] args) {
    applyGeorgiaFont();
    SwingUtilities.invokeLater(Main::createWindow);
  }

  private static void applyGeorgiaFont() {
    for (Object key : UIManager.getDefaults().keySet()) {
      Object value = UIManager.getDefaults().get(key);

      if (value instanceof Font font) {
        UIManager.put(
            key,
            new FontUIResource(
                "Georgia",
                font.getStyle(),
                font.getSize()
            )
        );
      }
    }
  }

  private static void createWindow() {
    JFrame frame = new JFrame("VocabularyApp");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setSize(1250, 790);
    frame.setMinimumSize(new Dimension(980, 650));
    frame.setLocationRelativeTo(null);

    // UC1: Discover and Save Vocabulary
    DictionaryApiDataAccessObject dictionary =
        new DictionaryApiDataAccessObject();

    SavedVocabularyDataAccessInterface savedVocabulary =
        new JsonSavedVocabularyDataAccessObject();

    VocabViewModel vocabViewModel = new VocabViewModel();

    VocabPresenter vocabPresenter =
        new VocabPresenter(vocabViewModel);

    VocabInteractor vocabInteractor =
        new VocabInteractor(
            dictionary,
            savedVocabulary,
            vocabPresenter
        );

    VocabController vocabController =
        new VocabController(vocabInteractor);

    JTabbedPane tabs = new JTabbedPane();

    tabs.addTab(
        "Discover",
        new DiscoverView(vocabController, vocabViewModel)
    );

    // UC2: Flashcard Study
    FlashcardViewModel flashcardViewModel =
        new FlashcardViewModel();

    FlashcardView flashcardView =
        new FlashcardView(flashcardViewModel);

        // UC3: Vocabulary Quiz
        QuizViewModel quizViewModel = new QuizViewModel();
        QuizPresenter quizPresenter = new QuizPresenter(quizViewModel);
        QuizInputBoundary quizInteractor = new QuizInteractor(new UserDataAccessObject(""), // change to shared after its implemented
                quizPresenter);
        QuizController quizController = new QuizController(quizInteractor);
        QuizView quizView = new QuizView(quizController, quizViewModel);

        tabs.addTab("Quiz", quizView);
    FlashcardPresenter flashcardPresenter =
        new FlashcardPresenter(flashcardViewModel);

    FlashcardInputBoundary flashcardInteractor =
        new FlashcardInteractor(
            new SavedVocabularyFlashcardAdapter(savedVocabulary),
            flashcardPresenter
        );

    FlashcardController flashcardController =
        new FlashcardController(flashcardInteractor);

    flashcardView.setFlashcardController(
        flashcardController
    );

    tabs.addTab("Flashcards", flashcardView);

    // UC3: Quiz placeholder until connected
    tabs.addTab(
        "Quiz",
        createPanel("Vocabulary Quiz")
    );

    // UC4: Learning Analytics
      UserDataAccessObject userDataAccessObject = new UserDataAccessObject(""); // placeholder
    AnalyticsDataAccessInterface analyticsDataAccess =
        new AnalyticsDataAccessAdapter(userDataAccessObject, savedVocabulary);

    AnalyticsViewModel analyticsViewModel =
        new AnalyticsViewModel();

    AnalyticsPresenter analyticsPresenter =
        new AnalyticsPresenter(analyticsViewModel);

    AnalyticsInteractor analyticsInteractor =
        new AnalyticsInteractor(
            analyticsDataAccess,
            analyticsPresenter
        );

    AnalyticsController analyticsController =
        new AnalyticsController(analyticsInteractor);

    AnalyticsView analyticsView =
        new AnalyticsView(
            analyticsController,
            analyticsViewModel
        );


    tabs.addTab("Analytics", analyticsView);

    // Refresh Analytics when selected
    tabs.addChangeListener(event -> {
      if (tabs.getSelectedComponent() == analyticsView) {
        analyticsController.execute();
      } else if (tabs.getSelectedComponent() == flashcardView) {
        flashcardController.executeRefresh();
      }
    });

    tabs.insertTab(
        "Home",
        null,
        new LandingView(
            () -> tabs.setSelectedIndex(tabs.indexOfTab("Discover")),
            () -> tabs.setSelectedIndex(tabs.indexOfTab("Flashcards")),
            () -> tabs.setSelectedIndex(tabs.indexOfTab("Quiz")),
            () -> tabs.setSelectedIndex(tabs.indexOfTab("Analytics"))
        ),
        null,
        0
    );

    // Shared purple sidebar
    frame.setContentPane(new SidebarShell(tabs));

    // Start on Discover
    tabs.setSelectedIndex(0);

    frame.setVisible(true);
  }

  private static JPanel createPanel(String heading) {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBackground(new Color(250, 247, 251));

    JLabel label = new JLabel(heading);
    label.setFont(new Font("Georgia", Font.BOLD, 28));
    label.setForeground(new Color(35, 27, 46));

    panel.add(label);
    return panel;
  }
}
