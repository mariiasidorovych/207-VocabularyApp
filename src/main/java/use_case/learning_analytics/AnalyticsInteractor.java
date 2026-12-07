package use_case.learning_analytics;

import entity.QuizResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AnalyticsInteractor implements AnalyticsInputBoundary {

    private final AnalyticsDataAccessInterface dataAccess;
    private final AnalyticsOutputBoundary outputBoundary;

    public AnalyticsInteractor(AnalyticsDataAccessInterface dataAccess,
                               AnalyticsOutputBoundary outputBoundary) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(AnalyticsInputData inputData) {
        List<QuizResult> results = dataAccess.getQuizResults();
        int savedWords = dataAccess.getSavedWordCount();
        // Sort quiz results from oldest to newest
        List<QuizResult> sortedResults = new ArrayList<>(results);
        sortedResults.sort(Comparator.comparing(QuizResult::getTakenAt));

        int totalCorrect = 0;
        int totalQuestions = 0;
        List<AnalyticsProgressPoint> progressPoints = new ArrayList<>();

        for (QuizResult result : sortedResults) {
            totalCorrect += result.getScore();
            totalQuestions += result.getTotalQuestions();
            double quizAccuracy = 0.0;

            if (result.getTotalQuestions() > 0) {
                quizAccuracy = (double) result.getScore()
                        / result.getTotalQuestions() * 100;
            }

            progressPoints.add(new AnalyticsProgressPoint(
                    result.getTakenAt(), quizAccuracy
            ));
        }

        double accuracy = 0.0;
        if (totalQuestions > 0) {
            accuracy = (double) totalCorrect / totalQuestions * 100;
        }

        String insight;
        if (results.isEmpty()) {
            insight = "Complete a quiz to see your progress!";
        } else if (accuracy >= 80) {
            insight = "Great job! You are doing very well!";
        } else if (accuracy >= 60) {
            insight = "Good progress! Keep practicing!";
        } else {
            insight = "Keep studying your vocabulary to improve!";
        }

        AnalyticsOutputData outputData = new AnalyticsOutputData(
                savedWords, results.size(), accuracy, insight, progressPoints
        );

        outputBoundary.present(outputData);
    }
}
