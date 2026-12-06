package view;

import entity.Word;
import interface_adaptor.save_vocab.VocabController;
import interface_adaptor.save_vocab.VocabViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

public class DiscoverView extends JPanel {

    private static final Color DARK_BLUE = new Color(48, 36, 51);
    private static final Color PRIMARY_BLUE = new Color(104, 65, 110);
    private static final Color GREEN = new Color(22, 163, 74);

    private final VocabController controller;
    private final VocabViewModel viewModel;

    private final JTextField searchField = new JTextField();
    private final JButton searchButton = new ModernButton(
            "Search",
            new Color(107, 52, 130),
            Color.WHITE
    );

    private final JButton saveButton = new ModernButton(
            "Save Word",
            new Color(107, 52, 130),
            Color.WHITE
    );

    private final JLabel wordLabel = new JLabel("Your word will appear here");
    private final JLabel statusLabel =
            new JLabel("Search for a word to begin.");

    private final DefinitionSectionsPanel definitionsPanel =
            new DefinitionSectionsPanel();

    private Word currentWord;

    public DiscoverView(
        VocabController controller,
        VocabViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout());

        // Blue gradient background
        JPanel background = new GradientPanel();
        background.setLayout(new BorderLayout(0, 25));
        background.setBorder(
                new EmptyBorder(30, 45, 35, 45)
        );

        // Page heading
        JLabel title = new JLabel("Discover Vocabulary");
        title.setFont(new Font("Georgia", Font.BOLD, 30));
        title.setForeground(new Color(36, 34, 39));

        JLabel subtitle = new JLabel(
                "Search a word, explore its meanings, and save it."
        );
        subtitle.setFont(new Font("Georgia", Font.PLAIN, 15));
        subtitle.setForeground(new Color(112, 105, 104));

        JPanel headingPanel = new JPanel();
        headingPanel.setOpaque(false);
        headingPanel.setLayout(
                new BoxLayout(headingPanel, BoxLayout.Y_AXIS)
        );

        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        headingPanel.add(title);
        headingPanel.add(Box.createVerticalStrut(8));
        headingPanel.add(subtitle);

        // White search card
        JPanel searchCard = new RoundedPanel();
        searchCard.setLayout(new BorderLayout(0, 13));
        searchCard.setBorder(
                new EmptyBorder(22, 25, 22, 25)
        );

        searchField.setFont(
                new Font("Georgia", Font.PLAIN, 17)
        );
        searchField.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(200, 216, 245), 1
                        ),
                        new EmptyBorder(12, 16, 12, 16)
                )
        );

        JPanel searchRow = new JPanel(
                new BorderLayout(14, 0)
        );
        searchRow.setOpaque(false);

        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchButton, BorderLayout.EAST);

        statusLabel.setFont(
                new Font("Georgia", Font.BOLD, 13)
        );
        statusLabel.setForeground(new Color(90, 105, 130));

        searchCard.add(searchRow, BorderLayout.CENTER);
        searchCard.add(statusLabel, BorderLayout.SOUTH);

        // White definition card
        JPanel resultCard = new RoundedPanel();
        resultCard.setLayout(new BorderLayout(0, 16));
        resultCard.setBorder(
                new EmptyBorder(25, 30, 22, 30)
        );

        wordLabel.setFont(
                new Font("Georgia", Font.PLAIN, 46)
        );
        wordLabel.setForeground(DARK_BLUE);

        JScrollPane scrollPane = new JScrollPane(definitionsPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setPreferredSize(
                new Dimension(0, 0)
        );

        saveButton.setEnabled(false);

        JPanel savePanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0)
        );
        savePanel.setOpaque(false);
        savePanel.add(saveButton);

        resultCard.add(wordLabel, BorderLayout.NORTH);
        resultCard.add(scrollPane, BorderLayout.CENTER);
        resultCard.add(savePanel, BorderLayout.SOUTH);

        // Arrange cards
        JPanel content = new JPanel(
                new BorderLayout(0, 20)
        );
        content.setOpaque(false);

        content.add(searchCard, BorderLayout.NORTH);
        content.add(resultCard, BorderLayout.CENTER);

        background.add(headingPanel, BorderLayout.NORTH);
        background.add(content, BorderLayout.CENTER);

        add(background, BorderLayout.CENTER);

        // Button actions
        searchButton.addActionListener(event -> search());
        searchField.addActionListener(event -> search());
        saveButton.addActionListener(event -> saveWord());

        viewModel.addPropertyChangeListener(event -> {
            if ("state".equals(event.getPropertyName())) {
                SwingUtilities.invokeLater(this::updateFromViewModel);
            }
        });

    }

    private void updateFromViewModel() {
        String word = viewModel.getWord();

        if (!word.isBlank()) {
            wordLabel.setText(word);
            definitionsPanel.setDefinitions(
                viewModel.getMeaning()
            );
        } else if (viewModel.isError()) {
            wordLabel.setText("No results");
            definitionsPanel.showMessage(
                "No definition found. Try another word."
            );
        }

        if (!viewModel.getMessage().isBlank()) {
            Color statusColor = viewModel.isError()
                ? new Color(220, 38, 38)
                : GREEN;

            showStatus(
                viewModel.getMessage(),
                statusColor
            );
        }
    }

    private void search() {
        String query = searchField.getText().trim();

        if (query.isEmpty()) {
            showStatus("Please enter a word.", Color.RED);
            return;
        }

        currentWord = null;
        saveButton.setEnabled(false);
        searchButton.setEnabled(false);
        searchField.setEnabled(false);

        wordLabel.setText("Searching...");
        definitionsPanel.showMessage("Searching definitions...");
        showStatus("Looking up your word...", PRIMARY_BLUE);

        SwingWorker<Optional<Word>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Optional<Word> doInBackground() {
                        return controller.searchWord(query);
                    }

                    @Override
                    protected void done() {
                        searchButton.setEnabled(true);
                        searchField.setEnabled(true);

                        try {
                            Optional<Word> result = get();

                            if (result.isPresent()) {
                                currentWord = result.get();

                                wordLabel.setText(currentWord.getWord());

                                definitionsPanel.setDefinitions(
                                        currentWord.getMeaning()
                                );

                                saveButton.setEnabled(true);
                                showStatus("Word found!", GREEN);
                            } else {
                                wordLabel.setText("No results");
                                definitionsPanel.showMessage(
                                        "No definition found. Try another word."
                                );
                                showStatus(
                                        "Word not found.",
                                        new Color(220, 38, 38)
                                );
                            }
                        } catch (InterruptedException exception) {
                            Thread.currentThread().interrupt();
                            wordLabel.setText("Search interrupted");
                            showStatus("Search interrupted.", Color.RED);
                        } catch (ExecutionException exception) {
                            wordLabel.setText("Something went wrong");
                            showStatus(
                                    "Could not retrieve a definition. Try again.",
                                    new Color(220, 38, 38)
                            );
                        }
                    }
                };

        worker.execute();
    }

    private void saveWord() {
        if (currentWord == null) {
            return;
        }

        boolean saved = controller.saveWord(currentWord);

        if (saved) {
            showStatus("Word saved successfully!", GREEN);
        } else {
            showStatus(
                    "This word is already saved.",
                    new Color(234, 88, 12)
            );
        }
    }

    private void showStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }

    // Blue-to-cyan gradient background
    private static class GradientPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(249, 244, 242),
                    getWidth(), getHeight(),
                    new Color(237, 221, 226)
            );

            g.setPaint(gradient);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.dispose();
        }
    }

    // Rounded white cards
    private static class RoundedPanel extends JPanel {

        public RoundedPanel() {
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

            g.setColor(Color.WHITE);
            g.fillRoundRect(
                    0, 0, getWidth(), getHeight(), 24, 24
            );

            g.dispose();
        }
    }

    // Rounded colored buttons
    private static class RoundedButton extends JButton {

        private final Color buttonColor;

        public RoundedButton(String text, Color color) {
            super(text);
            buttonColor = color;

            setForeground(Color.WHITE);
            setFont(new Font("Georgia", Font.BOLD, 15));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(13, 25, 13, 25));
            setCursor(
                    new Cursor(Cursor.HAND_CURSOR)
            );
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            if (isEnabled()) {
                g.setColor(buttonColor);
            } else {
                g.setColor(new Color(150, 170, 195));
            }

            g.fillRoundRect(
                    0, 0, getWidth(), getHeight(), 18, 18
            );

            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
