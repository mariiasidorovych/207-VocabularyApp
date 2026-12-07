package view;

import use_case.learning_analytics.AnalyticsProgressPoint;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Responsive progress chart used by Learning Analytics.
 * Empty charts display a centered message instead of gridlines.
 */
public class AnalyticsProgressChart extends JPanel {

    private static final Color PLUM = new Color(107, 52, 130);
    private static final Color CORAL = new Color(232, 128, 111);
    private static final Color GRID = new Color(240, 232, 242);
    private static final Color MUTED = new Color(122, 111, 134);
    private static final Color DARK = new Color(35, 27, 46);
    private static final Color LAVENDER = new Color(241, 231, 245);

    private List<AnalyticsProgressPoint> progressPoints = List.of();

    public AnalyticsProgressChart() {
        setPreferredSize(new Dimension(600, 220));
        setBackground(Color.WHITE);
        setOpaque(true);
    }

    public void setProgressPoints(List<AnalyticsProgressPoint> points) {
        progressPoints = points == null ? List.of() : List.copyOf(points);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Keep the empty state completely separate from the graph grid.
            if (progressPoints.isEmpty()) {
                paintEmptyState(g);
                return;
            }

            int left = 60;
            int right = 30;
            int top = 22;
            int bottom = getHeight() - 40;
            int chartWidth = getWidth() - left - right;
            int chartHeight = bottom - top;
            if (chartWidth <= 0 || chartHeight <= 0) {
                return;
            }

            g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
            FontMetrics tickMetrics = g.getFontMetrics();

            // Three quiet guides are enough for reading progress.
            for (int percent = 0; percent <= 100; percent += 50) {
                int y = bottom - percent * chartHeight / 100;
                g.setColor(GRID);
                g.setStroke(new BasicStroke(1));
                g.drawLine(left, y, left + chartWidth, y);

                String tick = percent + "%";
                g.setColor(MUTED);
                g.drawString(tick,
                        left - tickMetrics.stringWidth(tick) - 12, y + 5);
            }

            int size = progressPoints.size();
            int[] xs = new int[size];
            int[] ys = new int[size];
            for (int i = 0; i < size; i++) {
                AnalyticsProgressPoint point = progressPoints.get(i);
                xs[i] = size == 1
                        ? left + chartWidth / 2
                        : left + (int) ((long) i * chartWidth / (size - 1));
                double accuracy = Math.max(0,
                        Math.min(100, point.getAccuracy()));
                ys[i] = bottom - (int) Math.round(
                        accuracy * chartHeight / 100);
            }

            Path2D line = new Path2D.Double();
            line.moveTo(xs[0], ys[0]);
            for (int i = 1; i < size; i++) {
                line.lineTo(xs[i], ys[i]);
            }

            if (size > 1) {
                Path2D area = new Path2D.Double();
                area.moveTo(xs[0], bottom);
                for (int i = 0; i < size; i++) {
                    area.lineTo(xs[i], ys[i]);
                }
                area.lineTo(xs[size - 1], bottom);
                area.closePath();

                g.setPaint(new GradientPaint(
                        0, top, new Color(107, 52, 130, 35),
                        0, bottom, new Color(107, 52, 130, 0)
                ));
                g.fill(area);
            }

            g.setColor(PLUM);
            g.setStroke(new BasicStroke(2.5f,
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(line);

            for (int i = 0; i < size; i++) {
                g.setColor(Color.WHITE);
                g.fillOval(xs[i] - 7, ys[i] - 7, 14, 14);
                g.setColor(i == size - 1 ? CORAL : PLUM);
                g.fillOval(xs[i] - 5, ys[i] - 5, 10, 10);
            }

            // Space date labels based on available chart width.
            DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("MMM d");
            g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
            FontMetrics dateMetrics = g.getFontMetrics();
            int minSpacing = 80;
            int lastRightEdge = Integer.MIN_VALUE;
            for (int i = 0; i < size; i++) {
                if (size > 5 && i != 0 && i != size - 1
                        && i % Math.max(1, (int) Math.ceil(
                        (double) size * minSpacing / chartWidth)) != 0) {
                    continue;
                }
                String date = progressPoints.get(i)
                        .getTakenAt().format(dateFormat);
                int textX = xs[i] - dateMetrics.stringWidth(date) / 2;
                int rightEdge = textX + dateMetrics.stringWidth(date);
                if (i != size - 1 && textX < lastRightEdge + 10) {
                    continue;
                }
                g.setColor(MUTED);
                g.drawString(date, textX, bottom + 26);
                lastRightEdge = rightEdge;
            }
        } finally {
            g.dispose();
        }
    }

    private void paintEmptyState(Graphics2D g) {
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        // Lightweight chart icon inside a lavender circle.
        g.setColor(LAVENDER);
        g.fillOval(cx - 25, cy - 58, 50, 50);
        g.setColor(PLUM);
        g.setStroke(new BasicStroke(2.5f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(cx - 13, cy - 22, cx - 4, cy - 32);
        g.drawLine(cx - 4, cy - 32, cx + 4, cy - 25);
        g.drawLine(cx + 4, cy - 25, cx + 13, cy - 41);

        String title = "No quiz results yet";
        g.setFont(getFont().deriveFont(Font.BOLD, 19f));
        FontMetrics titleMetrics = g.getFontMetrics();
        g.setColor(DARK);
        g.drawString(title,
                cx - titleMetrics.stringWidth(title) / 2, cy + 18);

        String subtitle = "Complete a quiz to start tracking your progress.";
        g.setFont(getFont().deriveFont(Font.PLAIN, 13f));
        FontMetrics subtitleMetrics = g.getFontMetrics();
        g.setColor(MUTED);
        g.drawString(subtitle,
                cx - subtitleMetrics.stringWidth(subtitle) / 2, cy + 43);
    }
}
