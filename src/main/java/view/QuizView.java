package view;

import interface_adaptor.vocab_quiz.QuizController;
import interface_adaptor.vocab_quiz.QuizState;
import interface_adaptor.vocab_quiz.QuizViewModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class QuizView extends JPanel {

    private static final int NUM_OPTIONS = 4;

    private final QuizController controller;
    private final QuizViewModel viewModel;

    private final JLabel statusLabel = new JLabel("READY TO PRACTICE");
    private final JLabel congratulationsLabel = new JLabel();
    private final JLabel questionLabel = new JLabel();
    private final JLabel feedbackLabel = new JLabel();
    private final JLabel scoreLabel = new JLabel();
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);
    private final JLabel resultScoreLabel = new JLabel();
    private final JButton[] optionButtons = new JButton[NUM_OPTIONS];
    private final JButton startButton = new JButton("Start Quiz");
    private final JButton nextButton = new JButton("Next Question");
    private final JSpinner questionCountSpinner =
            new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
    public QuizView(QuizController controller,
                    QuizViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout());
        setBackground(new Color(248, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        RoundedPanel mainCard = new RoundedPanel();
        mainCard.setLayout(new BorderLayout(15, 20));
        mainCard.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));


        JLabel title = new JLabel("Vocabulary Quiz");

        title.setFont(new Font("Georgia", Font.BOLD, 32));
        title.setForeground(new Color(35, 27, 46));

        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusLabel.setForeground(new Color(126, 76, 160));

        questionLabel.setFont(new Font("Georgia", Font.BOLD, 22));
        questionLabel.setForeground(new Color(65, 38, 82));

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        questionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerPanel.add(statusLabel);
        headerPanel.add(Box.createVerticalStrut(12));
        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(24));
        headerPanel.add(questionLabel);


        JPanel optionsPanel = new JPanel(new GridLayout(NUM_OPTIONS, 1, 10, 10));

        for (int i = 0; i < NUM_OPTIONS; i++) {
            optionButtons[i] = new AnswerButton();

            final int index = i;
            optionButtons[i].addActionListener(
                event -> controller.answer(index)
            );

            optionsPanel.add(optionButtons[i]);
        }


        JPanel resultsScreen = new JPanel(new GridBagLayout());
        resultsScreen.setOpaque(false);

        JPanel resultsCard = new ResultCard();
        resultsCard.setLayout(
            new BoxLayout(resultsCard, BoxLayout.Y_AXIS)
        );
        resultsCard.setPreferredSize(new Dimension(560, 300));
        resultsCard.setBorder(
            BorderFactory.createEmptyBorder(30, 35, 30, 35)
        );

        JLabel trophyLabel = new JLabel("✦");
        trophyLabel.setFont(new Font("Georgia", Font.BOLD, 45));
        trophyLabel.setForeground(new Color(137, 78, 170));

        JLabel scoreHeading = new JLabel("YOUR FINAL SCORE");
        scoreHeading.setFont(new Font("SansSerif", Font.BOLD, 13));
        scoreHeading.setForeground(new Color(137, 78, 170));

        resultScoreLabel.setFont(new Font("Georgia", Font.BOLD, 58));
        resultScoreLabel.setForeground(new Color(65, 38, 82));

        congratulationsLabel.setFont(new Font("Georgia", Font.BOLD, 25));
        congratulationsLabel.setForeground(new Color(65, 38, 82));

        JLabel subtitle = new JLabel(
            "Every word you learn is progress."
        );
        subtitle.setFont(new Font("Georgia", Font.PLAIN, 16));
        subtitle.setForeground(new Color(110, 92, 123));

        JLabel[] labels = {
            trophyLabel,
            scoreHeading,
            resultScoreLabel,
            congratulationsLabel,
            subtitle
        };

        for (JLabel label : labels) {
            label.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        resultsCard.add(Box.createVerticalGlue());
        resultsCard.add(trophyLabel);
        resultsCard.add(Box.createVerticalStrut(10));
        resultsCard.add(scoreHeading);
        resultsCard.add(Box.createVerticalStrut(12));
        resultsCard.add(resultScoreLabel);
        resultsCard.add(Box.createVerticalStrut(12));
        resultsCard.add(congratulationsLabel);
        resultsCard.add(Box.createVerticalStrut(8));
        resultsCard.add(subtitle);
        resultsCard.add(Box.createVerticalGlue());

        resultsScreen.add(resultsCard);

        contentPanel.setOpaque(false);
        contentPanel.add(optionsPanel, "questions");
        contentPanel.add(resultsScreen, "results");


        startButton.addActionListener(event ->
                controller.start((Integer) questionCountSpinner.getValue())
        );
        nextButton.addActionListener(event -> controller.next());

        JPanel bottomPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        bottomPanel.add(feedbackLabel);
        bottomPanel.add(scoreLabel);
        bottomPanel.add(nextButton);
        JPanel startPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        startPanel.add(new JLabel("Number of questions:"));
        startPanel.add(questionCountSpinner);
        startPanel.add(startButton);
        bottomPanel.add(startPanel);

        headerPanel.setOpaque(false);
        optionsPanel.setOpaque(false);
        bottomPanel.setOpaque(false);
        startPanel.setOpaque(false);

        mainCard.add(headerPanel, BorderLayout.NORTH);
        mainCard.add(contentPanel, BorderLayout.CENTER);
        mainCard.add(bottomPanel, BorderLayout.SOUTH);

        add(mainCard, BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(event -> {
            if ("state".equals(event.getPropertyName())) {
                SwingUtilities.invokeLater(this::updateLabels);
            }
        });

        updateLabels();
    }

    private void updateLabels() {
        QuizState state = viewModel.getState();

        if (!state.getError().isEmpty()) {
            showIdle(state.getError());
        } else if (state.isFinished()) {
            showFinished(state);
            scoreLabel.setText("Final Score: " + state.getScoreText());
        } else if (state.getQuestion().isEmpty()) {
            showIdle("Press Start Quiz to begin");
        } else {
            showQuestion(state);
        }
    }

    private void showQuestion(QuizState state) {
        contentLayout.show(contentPanel, "questions");
        statusLabel.setText("QUIZ IN PROGRESS");
        questionLabel.setText("What does \"" + state.getQuestion() + "\" mean?");

        List<String> options = state.getOptions();
        for (int i = 0; i < NUM_OPTIONS; i++) {
            if (i < options.size()) {
                optionButtons[i].setText(options.get(i));
                optionButtons[i].setVisible(true);
                optionButtons[i].setEnabled(!state.isAnswered());
            } else {
                optionButtons[i].setVisible(false);
            }
        }

        feedbackLabel.setText(state.getFeedback());
        scoreLabel.setText("");
        nextButton.setEnabled(state.isAnswered());
        questionCountSpinner.setEnabled(false);
        startButton.setEnabled(false);
    }

    private void showIdle(String message) {
        contentLayout.show(contentPanel, "questions");
        statusLabel.setText("READY TO PRACTICE");
        questionLabel.setText(message);
        for (JButton button : optionButtons) {
            button.setVisible(false);
        }
        feedbackLabel.setText("");
        scoreLabel.setText("");
        nextButton.setEnabled(false);
        startButton.setEnabled(true);
        questionCountSpinner.setEnabled(true);
    }

    private static class RoundedPanel extends JPanel {

        RoundedPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g.setColor(Color.WHITE);
            g.fillRoundRect(
                0, 0, getWidth(), getHeight(), 28, 28
            );

            g.dispose();
            super.paintComponent(graphics);
        }
    }


    private static class AnswerButton extends JButton {

        private boolean hovered = false;

        AnswerButton() {
            setFont(new Font("Georgia", Font.BOLD, 17));
            setForeground(new Color(65, 38, 82));

            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);

            setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            // Lavender background when hovering
            if (!isEnabled()) {
                g.setColor(new Color(250, 248, 252));
            } else if (hovered) {
                g.setColor(new Color(242, 232, 250));
            } else {
                g.setColor(Color.WHITE);
            }

            g.fillRoundRect(
                1, 1, getWidth() - 3, getHeight() - 3, 24, 24
            );

            // Purple border
            if (!isEnabled()) {
                g.setColor(new Color(229, 225, 232));
            } else if (hovered) {
                g.setColor(new Color(120, 76, 154));
            } else {
                g.setColor(new Color(219, 202, 234));
            }

            g.setStroke(new BasicStroke(
                hovered && isEnabled() ? 2f : 1.2f
            ));

            g.drawRoundRect(
                1, 1, getWidth() - 3, getHeight() - 3, 24, 24
            );

            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private void showFinished(QuizState state) {
        statusLabel.setText("QUIZ COMPLETE");
        questionLabel.setText("Here's how you did!");

        feedbackLabel.setText("");
        scoreLabel.setText("");

        resultScoreLabel.setText(state.getScoreText());

        String[] scoreParts = state.getScoreText().split("\\s*/\\s*");

        String message = "Keep practicing! You've got this!";

        if (scoreParts.length == 2) {
            try {
                int correct = Integer.parseInt(scoreParts[0]);
                int total = Integer.parseInt(scoreParts[1]);

                if (total > 0 && correct == total) {
                    message = "Perfect score!";
                } else if (total > 0 && correct * 2 >= total) {
                    message = "Great job! Keep it up!";
                }
            } catch (NumberFormatException exception) {
                message = "Keep learning, one word at a time!";
            }
        }

        congratulationsLabel.setText(message);

        contentLayout.show(contentPanel, "results");

        nextButton.setEnabled(false);
        startButton.setEnabled(true);
        questionCountSpinner.setEnabled(true);
    }


    private static class ResultCard extends JPanel {

        ResultCard() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g.setPaint(new GradientPaint(
                0, 0, new Color(248, 239, 255),
                getWidth(), getHeight(),
                new Color(232, 214, 246)
            ));

            g.fillRoundRect(
                0, 0,
                getWidth() - 1, getHeight() - 1,
                30, 30
            );

            g.setColor(new Color(215, 190, 232));
            g.drawRoundRect(
                0, 0,
                getWidth() - 1, getHeight() - 1,
                30, 30
            );

            g.dispose();
        }
    }



}