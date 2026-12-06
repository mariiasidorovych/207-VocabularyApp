package app;

import data_access.UserDataAccessObject;
import entity.QuizResult;
import interface_adaptor.flashcard.FlashcardController;
import interface_adaptor.flashcard.FlashcardPresenter;
import interface_adaptor.flashcard.FlashcardViewModel;
import interface_adaptor.learning_analytics.AnalyticsController;
import interface_adaptor.learning_analytics.AnalyticsPresenter;
import interface_adaptor.learning_analytics.AnalyticsViewModel;
import interface_adaptor.vocab_quiz.QuizController;
import interface_adaptor.vocab_quiz.QuizPresenter;
import interface_adaptor.vocab_quiz.QuizViewModel;
import use_case.flashcard.FlashcardInputBoundary;
import use_case.flashcard.FlashcardInteractor;
import use_case.learning_analytics.AnalyticsDataAccessInterface;
import use_case.learning_analytics.AnalyticsInteractor;
import use_case.vocab_quiz.QuizInputBoundary;
import use_case.vocab_quiz.QuizInteractor;
import view.AnalyticsView;
import view.FlashcardView;
import view.QuizView;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createWindow);
    }

    private static void createWindow() {

        JFrame frame = new JFrame("VocabularyApp");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Match the UC1 window dimensions
        frame.setSize(1250, 790);
        frame.setMinimumSize(new Dimension(980, 650));
        frame.setLocationRelativeTo(null);

        // Keep the existing UC4 pages
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab(
                "Discover",
                createPanel("Discover and Save Vocabulary")
        );

        FlashcardViewModel flashcardViewModel = new FlashcardViewModel();
        FlashcardView flashcardView = new FlashcardView(flashcardViewModel);

        FlashcardPresenter flashcardPresenter = new FlashcardPresenter(flashcardViewModel);
        FlashcardInputBoundary flashcardInteractor = new FlashcardInteractor(new UserDataAccessObject(""), flashcardPresenter);
        FlashcardController flashcardController = new FlashcardController(flashcardInteractor);

        flashcardView.setFlashcardController(flashcardController);

        tabs.addTab(
                "Flashcards",
                flashcardView
        );

        // UC3: Vocabulary Quiz
        QuizViewModel quizViewModel = new QuizViewModel();
        QuizPresenter quizPresenter = new QuizPresenter(quizViewModel);
        QuizInputBoundary quizInteractor = new QuizInteractor(
                new UserDataAccessObject(""),   // ADJUST: your quiz data access object
                quizPresenter
        );
        QuizController quizController = new QuizController(quizInteractor);
        QuizView quizView = new QuizView(quizController, quizViewModel);   // ADJUST: your view's constructor

        tabs.addTab("Quiz", quizView);

        // Temporary data source until shared storage is connected
        AnalyticsDataAccessInterface analyticsDataAccess =
                new AnalyticsDataAccessInterface() {

                    @Override
                    public List<QuizResult> getQuizResults() {
                        return Collections.emptyList();
                    }

                    @Override
                    public int getSavedWordCount() {
                        return 0;
                    }
                };

        // Existing Analytics Clean Architecture connections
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

        // Refresh Analytics when the user opens that page
        tabs.addChangeListener(event -> {
            if (tabs.getSelectedComponent() == analyticsView) {
                analyticsController.execute();
            }
        });

        // Replace horizontal tabs with UC1-style left sidebar
        frame.setContentPane(new SidebarShell(tabs));

        // Show Analytics first while developing UC4
        tabs.setSelectedComponent(analyticsView);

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
