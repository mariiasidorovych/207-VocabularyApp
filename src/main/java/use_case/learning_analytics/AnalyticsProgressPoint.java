package use_case.learning_analytics;

import java.time.LocalDateTime;

public class AnalyticsProgressPoint {

    private final LocalDateTime takenAt;
    private final double accuracy;

    public AnalyticsProgressPoint(LocalDateTime takenAt, double accuracy) {
        this.takenAt = takenAt;
        this.accuracy = accuracy;
    }

    public LocalDateTime getTakenAt() {
        return takenAt;
    }

    public double getAccuracy() {
        return accuracy;
    }
}
