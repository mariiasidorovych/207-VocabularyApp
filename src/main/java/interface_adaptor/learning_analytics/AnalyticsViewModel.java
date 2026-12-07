package interface_adaptor.learning_analytics;

import use_case.learning_analytics.AnalyticsProgressPoint;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

public class AnalyticsViewModel {

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private String savedWords = "0";
    private String quizzesTaken = "0";
    private String overallAccuracy = "0.0%";
    private String insight = "Complete a quiz to see your progress!";
    private List<AnalyticsProgressPoint> progressPoints = List.of();

    public String getSavedWords() {
        return savedWords;
    }

    public String getQuizzesTaken() {
        return quizzesTaken;
    }

    public String getOverallAccuracy() {
        return overallAccuracy;
    }

    public String getInsight() {
        return insight;
    }

    public List<AnalyticsProgressPoint> getProgressPoints() {
        return progressPoints;
    }

    public void update(String savedWords, String quizzesTaken,
                       String overallAccuracy, String insight) {
        update(savedWords, quizzesTaken, overallAccuracy, insight, List.of());
    }

    public void update(String savedWords, String quizzesTaken,
                       String overallAccuracy, String insight,
                       List<AnalyticsProgressPoint> progressPoints) {

        this.savedWords = savedWords;
        this.quizzesTaken = quizzesTaken;
        this.overallAccuracy = overallAccuracy;
        this.insight = insight;
        this.progressPoints = List.copyOf(progressPoints);

        support.firePropertyChange("analytics", null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
