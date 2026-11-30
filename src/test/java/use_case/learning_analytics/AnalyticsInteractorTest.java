package use_case.learning_analytics;

import entity.QuizResult;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnalyticsInteractorTest {

    @Test
    void calculatesOverallAccuracyAcrossQuizzes() {
        List<QuizResult> results = List.of(
                new QuizResult(8, 10, LocalDateTime.of(2026, 11, 20, 12, 0)),
                new QuizResult(3, 5, LocalDateTime.of(2026, 11, 21, 12, 0))
        );

        FakeDataAccess dataAccess = new FakeDataAccess(results, 12);
        FakePresenter presenter = new FakePresenter();
        AnalyticsInteractor interactor = new AnalyticsInteractor(dataAccess, presenter);

        interactor.execute(new AnalyticsInputData());

        assertEquals(12, presenter.output.getSavedWordCount());
        assertEquals(2, presenter.output.getQuizzesTaken());
        assertEquals(73.33333333333333, presenter.output.getOverallAccuracy(), 0.001);
        assertEquals("Good progress! Keep practicing!", presenter.output.getInsight());
    }

    @Test
    void handlesNoQuizResults() {
        FakeDataAccess dataAccess = new FakeDataAccess(List.of(), 5);
        FakePresenter presenter = new FakePresenter();
        AnalyticsInteractor interactor = new AnalyticsInteractor(dataAccess, presenter);

        interactor.execute(new AnalyticsInputData());

        assertEquals(5, presenter.output.getSavedWordCount());
        assertEquals(0, presenter.output.getQuizzesTaken());
        assertEquals(0.0, presenter.output.getOverallAccuracy());
        assertEquals("Complete a quiz to see your progress!", presenter.output.getInsight());
    }

    @Test
    void handlesHighAccuracy() {
        FakeDataAccess dataAccess = new FakeDataAccess(
                List.of(new QuizResult(9, 10, LocalDateTime.now())), 10);
        FakePresenter presenter = new FakePresenter();
        AnalyticsInteractor interactor = new AnalyticsInteractor(dataAccess, presenter);

        interactor.execute(new AnalyticsInputData());

        assertEquals(90.0, presenter.output.getOverallAccuracy());
        assertEquals("Great job! You are doing very well!", presenter.output.getInsight());
    }

    private static class FakeDataAccess implements AnalyticsDataAccessInterface {
        private final List<QuizResult> results;
        private final int wordCount;

        FakeDataAccess(List<QuizResult> results, int wordCount) {
            this.results = new ArrayList<>(results);
            this.wordCount = wordCount;
        }

        @Override
        public List<QuizResult> getQuizResults() {
            return results;
        }

        @Override
        public int getSavedWordCount() {
            return wordCount;
        }
    }

    private static class FakePresenter implements AnalyticsOutputBoundary {
        private AnalyticsOutputData output;

        @Override
        public void present(AnalyticsOutputData outputData) {
            this.output = outputData;
        }
    }
}
