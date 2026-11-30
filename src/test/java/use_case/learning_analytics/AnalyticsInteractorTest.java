package use_case.learning_analytics;
import use_case.learning_analytics.AnalyticsDataAccessInterface;
import use_case.learning_analytics.AnalyticsInteractor;

import entity.QuizResult;
import interface_adaptor.learning_analytics.AnalyticsController;
import interface_adaptor.learning_analytics.AnalyticsPresenter;
import interface_adaptor.learning_analytics.AnalyticsViewModel;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsInteractorTest {

    private AnalyticsViewModel runAnalytics(
            int savedWords,
            List<QuizResult> results) {

        // Fake data access: no API or database needed
        AnalyticsDataAccessInterface fakeDataAccess =
                new AnalyticsDataAccessInterface() {

                    @Override
                    public List<QuizResult> getQuizResults() {
                        return results;
                    }

                    @Override
                    public int getSavedWordCount() {
                        return savedWords;
                    }
                };

        AnalyticsViewModel viewModel = new AnalyticsViewModel();
        AnalyticsPresenter presenter = new AnalyticsPresenter(viewModel);

        AnalyticsInteractor interactor =
                new AnalyticsInteractor(fakeDataAccess, presenter);

        AnalyticsController controller =
                new AnalyticsController(interactor);

        controller.execute();

        return viewModel;
    }

    @Test
    void emptyQuizHistoryShowsHelpfulInsight() {
        AnalyticsViewModel viewModel =
                runAnalytics(0, List.of());

        assertEquals("0", viewModel.getSavedWords());
        assertEquals("0", viewModel.getQuizzesTaken());
        assertTrue(viewModel.getProgressPoints().isEmpty());

        assertEquals(
                "Complete a quiz to see your progress!",
                viewModel.getInsight()
        );
    }

    @Test
    void savedWordCountIsDisplayed() {
        AnalyticsViewModel viewModel =
                runAnalytics(7, List.of());

        assertEquals("7", viewModel.getSavedWords());
    }

    @Test
    void singleQuizCalculatesAccuracy() {
        QuizResult quiz = new QuizResult(
                8, 10, LocalDateTime.of(2026, 11, 20, 12, 0)
        );

        AnalyticsViewModel viewModel =
                runAnalytics(3, List.of(quiz));

        assertEquals("1", viewModel.getQuizzesTaken());

        assertEquals(
                80.0,
                viewModel.getProgressPoints().get(0).getAccuracy(),
                0.001
        );

        assertEquals(
                "Great job! You are doing very well!",
                viewModel.getInsight()
        );
    }

    @Test
    void multipleQuizzesUseWeightedAccuracy() {
        QuizResult first = new QuizResult(
                4, 5, LocalDateTime.of(2026, 11, 20, 12, 0)
        );

        QuizResult second = new QuizResult(
                5, 10, LocalDateTime.of(2026, 11, 21, 12, 0)
        );

        AnalyticsViewModel viewModel =
                runAnalytics(4, List.of(first, second));

        assertEquals("2", viewModel.getQuizzesTaken());

        // Total accuracy = 9 correct / 15 questions = 60%
        assertEquals(
                "Good progress! Keep practicing!",
                viewModel.getInsight()
        );
    }

    @Test
    void quizResultsAreSortedChronologically() {
        LocalDateTime earlier =
                LocalDateTime.of(2026, 11, 20, 12, 0);

        LocalDateTime later =
                LocalDateTime.of(2026, 11, 25, 12, 0);

        QuizResult newerQuiz = new QuizResult(9, 10, later);
        QuizResult olderQuiz = new QuizResult(5, 10, earlier);

        AnalyticsViewModel viewModel =
                runAnalytics(2, List.of(newerQuiz, olderQuiz));

        assertEquals(
                earlier,
                viewModel.getProgressPoints().get(0).getTakenAt()
        );

        assertEquals(
                later,
                viewModel.getProgressPoints().get(1).getTakenAt()
        );
    }

    @Test
    void lowAccuracyGeneratesImprovementInsight() {
        QuizResult quiz = new QuizResult(
                2, 10, LocalDateTime.of(2026, 11, 20, 12, 0)
        );

        AnalyticsViewModel viewModel =
                runAnalytics(5, List.of(quiz));

        assertEquals(
                "Keep studying your vocabulary to improve!",
                viewModel.getInsight()
        );
    }

    @Test
    void zeroQuestionQuizDoesNotDivideByZero() {
        QuizResult quiz = new QuizResult(
                0, 0, LocalDateTime.of(2026, 11, 20, 12, 0)
        );

        AnalyticsViewModel viewModel =
                runAnalytics(1, List.of(quiz));

        assertEquals(
                0.0,
                viewModel.getProgressPoints().get(0).getAccuracy(),
                0.001
        );
    }
}
