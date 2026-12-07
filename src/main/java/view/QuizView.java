package view;

import interface_adaptor.vocab_quiz.QuizController;
import interface_adaptor.vocab_quiz.QuizState;
import interface_adaptor.vocab_quiz.QuizViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class QuizView extends JPanel {

    private static final int NUM_OPTIONS = 4;

    private final QuizController controller;
    private final QuizViewModel viewModel;

    private final JLabel questionLabel = new JLabel();
    private final JLabel feedbackLabel = new JLabel();
    private final JLabel scoreLabel = new JLabel();
    private final JButton[] optionButtons = new JButton[NUM_OPTIONS];
    private final JButton startButton = new JButton("Start Quiz");
    private final JButton nextButton = new JButton("Next Question");
    private final JSpinner questionCountSpinner =
            new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
    public QuizView(QuizController controller,
                    QuizViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Vocabulary Quiz");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        headerPanel.add(title);
        headerPanel.add(questionLabel);

        JPanel optionsPanel = new JPanel(new GridLayout(NUM_OPTIONS, 1, 10, 10));

        for (int i = 0; i < NUM_OPTIONS; i++) {
            optionButtons[i] = new JButton();

            final int index = i;
            optionButtons[i].addActionListener(
                event -> controller.answer(index)
            );

            optionsPanel.add(optionButtons[i]);
        }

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

        add(headerPanel, BorderLayout.NORTH);
        add(optionsPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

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
            showIdle("Quiz complete!");
            scoreLabel.setText("Final Score: " + state.getScoreText());
        } else if (state.getQuestion().isEmpty()) {
            showIdle("Press Start Quiz to begin");
        } else {
            showQuestion(state);
        }
    }

    private void showQuestion(QuizState state) {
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
}
