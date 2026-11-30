package app;

import entity.QuizResult;
import interface_adaptor.learning_analytics.AnalyticsController;
import interface_adaptor.learning_analytics.AnalyticsPresenter;
import interface_adaptor.learning_analytics.AnalyticsViewModel;
import use_case.learning_analytics.AnalyticsDataAccessInterface;
import use_case.learning_analytics.AnalyticsInteractor;
import view.AnalyticsView;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.Collections;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createWindow);
    }

    private static void createWindow() {
        JFrame frame = new JFrame("VocabApp");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Discover",
                createPanel("Discover and Save Vocabulary"));

        tabs.addTab("Flashcards",
                createPanel("Flashcard Study"));

        tabs.addTab("Quiz",
                createPanel("Vocabulary Quiz"));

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

        tabs.addChangeListener(event -> {
            if (tabs.getSelectedComponent() == analyticsView) {
                analyticsController.execute();
            }
        });

        frame.add(tabs);
        frame.setVisible(true);
    }



    private static JPanel createPanel(String heading) {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel label = new JLabel(
                heading, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 24));

        panel.add(label, BorderLayout.CENTER);
        return panel;
    }
}

