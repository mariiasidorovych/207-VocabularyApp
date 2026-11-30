package use_case.learning_analytics;

import java.util.List;

public class AnalyticsOutputData {

    private final int savedWordCount;
    private final int quizzesTaken;
    private final double overallAccuracy;
    private final String insight;
    private final List<AnalyticsProgressPoint> progressPoints;

    public AnalyticsOutputData(int savedWordCount, int quizzesTaken,
                               double overallAccuracy, String insight) {
        this(savedWordCount, quizzesTaken, overallAccuracy,
                insight, List.of());
    }

    public AnalyticsOutputData(int savedWordCount, int quizzesTaken,
                               double overallAccuracy, String insight,
                               List<AnalyticsProgressPoint> progressPoints) {
        this.savedWordCount = savedWordCount;
        this.quizzesTaken = quizzesTaken;
        this.overallAccuracy = overallAccuracy;
        this.insight = insight;
        this.progressPoints = List.copyOf(progressPoints);
    }

    public int getSavedWordCount() {
        return savedWordCount;
    }

    public int getQuizzesTaken() {
        return quizzesTaken;
    }

    public double getOverallAccuracy() {
        return overallAccuracy;
    }

    public String getInsight() {
        return insight;
    }

    public List<AnalyticsProgressPoint> getProgressPoints() {
        return progressPoints;
    }
}
