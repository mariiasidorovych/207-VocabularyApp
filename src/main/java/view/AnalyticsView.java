package view;

import interface_adaptor.learning_analytics.AnalyticsController;
import interface_adaptor.learning_analytics.AnalyticsViewModel;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class AnalyticsView extends JPanel {

    private static final Color BACKGROUND = new Color(250, 247, 251);
    private static final Color PLUM = new Color(107, 52, 130);
    private static final Color DARK = new Color(35, 27, 46);
    private static final Color MUTED = new Color(122, 111, 134);
    private static final Color BORDER = new Color(239, 230, 241);
    private static final Color LAVENDER = new Color(241, 231, 245);

    private final AnalyticsViewModel viewModel;
    private final JLabel savedWordsLabel = new JLabel("0");
    private final JLabel quizzesTakenLabel = new JLabel("0");
    private final JLabel accuracyLabel = new JLabel("—");
    private final JLabel insightLabel = new JLabel();
    private final AccuracyBar accuracyBar = new AccuracyBar();
    private final AnalyticsProgressChart progressChart = new AnalyticsProgressChart();

    public AnalyticsView(AnalyticsController controller,
                         AnalyticsViewModel viewModel) {
        this.viewModel = viewModel;
        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        // Track the window size: use a balanced 1100px content column on
        // large Mac screens, with comfortable margins on smaller windows.
        DashboardColumn content = new DashboardColumn();
        content.setBackground(BACKGROUND);
        content.setBorder(new EmptyBorder(28, 32, 28, 32));
        content.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                int horizontalPadding = Math.max(
                        32, (content.getWidth() - 1100) / 2
                );
                if (content.getInsets().left != horizontalPadding) {
                    content.setBorder(new EmptyBorder(
                            28, horizontalPadding, 28, horizontalPadding
                    ));
                    content.revalidate();
                }
            }
        });

        // Title and refresh action share the top row.
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);

        JLabel title = new JLabel("Learning Analytics");
        title.setForeground(DARK);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 32f));

        JLabel subtitle = new JLabel("Your vocabulary progress, all in one place.");
        subtitle.setForeground(MUTED);
        subtitle.setFont(subtitle.getFont().deriveFont(15f));

        heading.add(title);
        heading.add(Box.createVerticalStrut(8));
        heading.add(subtitle);
        header.add(heading, BorderLayout.WEST);

        JButton refreshButton = new OutlineButton("Refresh Analytics");
        refreshButton.addActionListener(event -> controller.execute());
        JPanel refreshArea = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        refreshArea.setOpaque(false);
        refreshArea.add(refreshButton);
        header.add(refreshArea, BorderLayout.EAST);

        // Critical: a BoxLayout must not stretch the header vertically.
        // Otherwise it creates the huge blank gap above the stat cards.
        header.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, header.getPreferredSize().height
        ));

        content.add(header);
        content.add(Box.createVerticalStrut(26));

        // Three equal cards instead of plain text rows.
        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 156));
        stats.setPreferredSize(new Dimension(800, 156));

        stats.add(statCard("Saved words", savedWordsLabel,
                "Words in your library", 0, null));
        stats.add(statCard("Quizzes taken", quizzesTakenLabel,
                "Completed practice sessions", 1, null));
        stats.add(statCard("Overall accuracy", accuracyLabel,
                "Across completed quizzes", 2, accuracyBar));

        content.add(stats);
        content.add(Box.createVerticalStrut(24));

        RoundedCard chartCard = new RoundedCard(Color.WHITE);
        chartCard.setLayout(new BorderLayout(0, 14));
        chartCard.setBorder(new EmptyBorder(22, 26, 26, 26));
        chartCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        // The chart grows to use spare vertical space on full-screen Macs,
        // while the page scrolls normally on smaller laptop windows.
        chartCard.setMinimumSize(new Dimension(0, 245));
        chartCard.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, Integer.MAX_VALUE
        ));
        chartCard.setPreferredSize(new Dimension(800, 250));

        JPanel chartHeading = new JPanel();
        chartHeading.setOpaque(false);
        chartHeading.setLayout(new BoxLayout(chartHeading, BoxLayout.Y_AXIS));

        JLabel chartTitle = new JLabel("Quiz performance");
        chartTitle.setForeground(DARK);
        chartTitle.setFont(chartTitle.getFont().deriveFont(Font.BOLD, 20f));

        JLabel chartDescription = new JLabel("Accuracy over your completed quizzes");
        chartDescription.setForeground(MUTED);
        chartDescription.setFont(chartDescription.getFont().deriveFont(13f));

        chartHeading.add(chartTitle);
        chartHeading.add(Box.createVerticalStrut(6));
        chartHeading.add(chartDescription);
        chartCard.add(chartHeading, BorderLayout.NORTH);
        chartCard.add(progressChart, BorderLayout.CENTER);

        content.add(chartCard);
        content.add(Box.createVerticalStrut(24));

        RoundedCard insightCard = new RoundedCard(LAVENDER);
        insightCard.setLayout(new BorderLayout(0, 10));
        insightCard.setBorder(new EmptyBorder(21, 24, 23, 24));
        insightCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        insightCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        insightCard.setPreferredSize(new Dimension(800, 104));

        JLabel insightTitle = new JLabel("Learning insight");
        insightTitle.setForeground(PLUM);
        insightTitle.setFont(insightTitle.getFont().deriveFont(Font.BOLD, 17f));

        insightLabel.setForeground(DARK);
        insightLabel.setFont(insightLabel.getFont().deriveFont(14f));
        insightCard.add(insightTitle, BorderLayout.NORTH);
        insightCard.add(insightLabel, BorderLayout.CENTER);
        content.add(insightCard);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(event -> {
            if ("analytics".equals(event.getPropertyName())) {
                SwingUtilities.invokeLater(this::updateLabels);
            }
        });
        updateLabels();
    }

    // Keeps the dashboard as tall as its window when possible, but allows
    // vertical scrolling when the window is too small for all cards.
    private static class DashboardColumn extends JPanel implements Scrollable {
        DashboardColumn() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect,
                                              int orientation,
                                              int direction) {
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect,
                                               int orientation,
                                               int direction) {
            return Math.max(40, visibleRect.height - 60);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            Container parent = getParent();
            return parent instanceof JViewport
                    && parent.getHeight() > getPreferredSize().height;
        }
    }

    private JPanel statCard(String title, JLabel value,
                            String description, int iconType,
                            AccuracyBar bar) {
        RoundedCard card = new RoundedCard(Color.WHITE);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(18, 21, 21, 21));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel heading = new JLabel(title);
        heading.setForeground(MUTED);
        heading.setFont(heading.getFont().deriveFont(Font.PLAIN, 14f));
        top.add(heading, BorderLayout.WEST);
        top.add(new StatIcon(iconType), BorderLayout.EAST);

        value.setForeground(PLUM);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 38f));

        JPanel bottom = new JPanel(new BorderLayout(0, 7));
        bottom.setOpaque(false);
        JLabel context = new JLabel(description);
        context.setForeground(MUTED);
        context.setFont(context.getFont().deriveFont(12f));
        bottom.add(context, BorderLayout.NORTH);
        if (bar != null) {
            bottom.add(bar, BorderLayout.SOUTH);
        }

        card.add(top, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void updateLabels() {
        savedWordsLabel.setText(String.valueOf(viewModel.getSavedWords()));
        String quizzes = String.valueOf(viewModel.getQuizzesTaken());
        quizzesTakenLabel.setText(quizzes);

        String accuracy = String.valueOf(viewModel.getOverallAccuracy());
        boolean noQuizzes = "0".equals(quizzes);
        accuracyLabel.setText(noQuizzes ? "—" : accuracy);
        accuracyBar.setPercentage(noQuizzes ? 0 : parsePercentage(accuracy));

        insightLabel.setText(String.valueOf(viewModel.getInsight()));
        progressChart.setProgressPoints(viewModel.getProgressPoints());
    }

    private static int parsePercentage(String text) {
        try {
            String numeric = text.replace("%", "").trim();
            return Math.max(0, Math.min(100,
                    (int) Math.round(Double.parseDouble(numeric))));
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private static class RoundedCard extends JPanel {
        private final Color fill;

        RoundedCard(Color fill) {
            this.fill = fill;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g.setColor(new Color(30, 21, 48, 13));
            g.fillRoundRect(3, 5, w - 6, h - 8, 22, 22);
            g.setColor(fill);
            g.fillRoundRect(1, 1, w - 5, h - 8, 22, 22);
            g.setColor(BORDER);
            g.setStroke(new BasicStroke(1f));
            g.drawRoundRect(1, 1, w - 6, h - 9, 22, 22);
            g.dispose();
        }
    }

    private static class OutlineButton extends JButton {
        private boolean hovered;

        OutlineButton(String text) {
            super(text);
            setForeground(PLUM);
            setFont(getFont().deriveFont(Font.BOLD, 14f));
            setPreferredSize(new Dimension(178, 44));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(getModel().isPressed() ? LAVENDER :
                    hovered ? new Color(248, 241, 251) : Color.WHITE);
            g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
            g.setColor(new Color(218, 199, 226));
            g.drawRoundRect(1, 1, getWidth() - 4, getHeight() - 4, 18, 18);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class StatIcon extends JComponent {
        private final int type;

        StatIcon(int type) {
            this.type = type;
            setPreferredSize(new Dimension(34, 34));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(LAVENDER);
            g.fillRoundRect(0, 0, 34, 34, 11, 11);
            g.setColor(PLUM);
            g.setStroke(new BasicStroke(1.8f,
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (type == 0) { // bookmark
                g.drawRoundRect(12, 8, 11, 18, 2, 2);
                g.drawLine(12, 23, 17, 20);
                g.drawLine(17, 20, 23, 23);
            } else if (type == 1) { // completed quiz
                g.drawOval(9, 9, 16, 16);
                g.drawLine(13, 17, 16, 20);
                g.drawLine(16, 20, 21, 14);
            } else { // target
                g.drawOval(9, 9, 16, 16);
                g.drawOval(13, 13, 8, 8);
                g.fillOval(16, 16, 2, 2);
            }
            g.dispose();
        }
    }

    private static class AccuracyBar extends JComponent {
        private int percentage;

        AccuracyBar() {
            setPreferredSize(new Dimension(100, 6));
        }

        void setPercentage(int value) {
            percentage = value;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            g.setColor(LAVENDER);
            g.fillRoundRect(0, 0, w, 6, 6, 6);
            g.setColor(PLUM);
            int fillWidth = w * percentage / 100;
            if (fillWidth > 0) {
                g.fillRoundRect(0, 0, fillWidth, 6, 6, 6);
            }
            g.dispose();
        }
    }
}
