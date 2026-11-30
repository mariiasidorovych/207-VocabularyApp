package view;

import use_case.learning_analytics.AnalyticsProgressPoint;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AnalyticsProgressChart extends JPanel {

    private List<AnalyticsProgressPoint> progressPoints = List.of();

    public AnalyticsProgressChart() {
        setPreferredSize(new Dimension(600, 250));
        setBackground(Color.WHITE);
    }

    public void setProgressPoints(List<AnalyticsProgressPoint> points) {
        this.progressPoints = List.copyOf(points);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        try {
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int left = 55;
            int right = 25;
            int top = 25;
            int bottom = getHeight() - 45;

            int chartWidth = getWidth() - left - right;
            int chartHeight = bottom - top;

            if (chartWidth <= 0 || chartHeight <= 0) {
                return;
            }

            // Draw horizontal grid lines and percentage labels.
            g.setColor(Color.LIGHT_GRAY);

            for (int percent = 0; percent <= 100; percent += 25) {
                int y = bottom - percent * chartHeight / 100;

                g.drawLine(left, y, left + chartWidth, y);
                g.drawString(percent + "%", 10, y + 5);
            }

            // Display a message when no quizzes have been completed.
            if (progressPoints.isEmpty()) {
                g.setColor(Color.DARK_GRAY);
                g.drawString(
                        "Complete a quiz to see your progress!",
                        left + 20,
                        top + chartHeight / 2
                );
                return;
            }

            g.setColor(new Color(59, 130, 246));
            g.setStroke(new BasicStroke(3));

            int previousX = -1;
            int previousY = -1;

            DateTimeFormatter dateFormat =
                    DateTimeFormatter.ofPattern("MMM d");

            for (int i = 0; i < progressPoints.size(); i++) {
                AnalyticsProgressPoint point = progressPoints.get(i);

                int x;
                if (progressPoints.size() == 1) {
                    x = left + chartWidth / 2;
                } else {
                    x = left + i * chartWidth
                            / (progressPoints.size() - 1);
                }

                double accuracy = Math.max(
                        0, Math.min(100, point.getAccuracy())
                );

                int y = bottom - (int) (accuracy * chartHeight / 100);

                // Connect consecutive quiz results.
                if (previousX != -1) {
                    g.drawLine(previousX, previousY, x, y);
                }

                // Draw a point for each quiz.
                g.fillOval(x - 5, y - 5, 10, 10);

                // Display dates, limiting labels to avoid overlap.
                if (progressPoints.size() <= 5
                        || i == 0
                        || i == progressPoints.size() - 1) {

                    String date = point.getTakenAt().format(dateFormat);
                    g.setColor(Color.DARK_GRAY);
                    g.drawString(date, x - 18, bottom + 20);
                    g.setColor(new Color(59, 130, 246));
                }

                previousX = x;
                previousY = y;
            }
        } finally {
            g.dispose();
        }
    }
}
