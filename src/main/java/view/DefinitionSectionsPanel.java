package view;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;

public class DefinitionSectionsPanel extends JPanel {

    private static final Color TEXT_COLOR = new Color(25, 42, 77);

    public DefinitionSectionsPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(5, 0, 10, 0));

        showMessage("Search a word to explore its meanings.");
    }

    public void setDefinitions(String formattedDefinitions) {
        removeAll();

        if (formattedDefinitions == null
                || formattedDefinitions.isBlank()) {
            showMessage("No definitions available.");
            return;
        }

        String[] sections =
                formattedDefinitions.trim().split("\\R\\s*\\R");

        // Display common word categories in a consistent order.
        Arrays.sort(sections, Comparator.comparingInt(
                section -> categoryOrder(section.split("\\R")[0])
        ));

        int displayed = 0;

        for (String sectionText : sections) {
            String[] lines = sectionText.trim().split("\\R");

            if (lines.length < 2) {
                continue;
            }

            String category = lines[0].trim();

            JPanel section = new JPanel(new BorderLayout(18, 0));
            section.setOpaque(false);
            section.setBorder(new EmptyBorder(17, 4, 17, 4));
            section.setAlignmentX(Component.LEFT_ALIGNMENT);

            // Left side: colored category badge
            JPanel badgeContainer =
                    new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            badgeContainer.setOpaque(false);
            badgeContainer.setPreferredSize(new Dimension(145, 40));

            Color[] colors = colorsFor(category);

            JLabel badge = new RoundedBadge(
                    category, colors[0], colors[1]
            );

            badgeContainer.add(badge);
            section.add(badgeContainer, BorderLayout.WEST);

            // Right side: definitions
            JPanel definitionColumn = new JPanel();
            definitionColumn.setOpaque(false);
            definitionColumn.setLayout(
                    new BoxLayout(definitionColumn, BoxLayout.Y_AXIS)
            );

            for (int i = 1; i < lines.length; i++) {
                String definition = lines[i].trim();

                if (definition.isEmpty()) {
                    continue;
                }

                definition = definition.replaceFirst(
                        "^[•\\-]\\s*", ""
                );

                String html = "<html><div style='width: 440px;'>"
                        + "<font color='#2563EB'>"
                        + "&#8226;</font>&nbsp;&nbsp;"
                        + escapeHtml(definition)
                        + "</div></html>";

                JLabel definitionLabel = new JLabel(html);
                definitionLabel.setFont(
                        new Font("Georgia", Font.PLAIN, 15)
                );
                definitionLabel.setForeground(TEXT_COLOR);
                definitionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                definitionColumn.add(definitionLabel);
                definitionColumn.add(Box.createVerticalStrut(8));
            }

            section.add(definitionColumn, BorderLayout.CENTER);
            section.setMaximumSize(new Dimension(
                    Integer.MAX_VALUE,
                    section.getPreferredSize().height
            ));

            if (displayed > 0) {
                JSeparator separator = new JSeparator();
                separator.setForeground(new Color(225, 233, 246));
                separator.setMaximumSize(
                        new Dimension(Integer.MAX_VALUE, 1)
                );
                separator.setAlignmentX(Component.LEFT_ALIGNMENT);
                add(separator);
            }

            add(section);
            displayed++;
        }

        revalidate();
        repaint();
    }

    public void showMessage(String message) {
        removeAll();

        JLabel label = new JLabel(message);
        label.setFont(new Font("Georgia", Font.PLAIN, 15));
        label.setForeground(new Color(100, 115, 140));
        label.setBorder(new EmptyBorder(15, 5, 15, 5));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(label);
        revalidate();
        repaint();
    }

    private static int categoryOrder(String category) {
        return switch (category.trim().toLowerCase(Locale.ROOT)) {
            case "adjective" -> 0;
            case "verb" -> 1;
            case "noun" -> 2;
            case "adverb" -> 3;
            default -> 4;
        };
    }

    private static Color[] colorsFor(String category) {
        return switch (category.toLowerCase(Locale.ROOT)) {
            case "adjective" -> new Color[]{
                    new Color(219, 234, 254),
                    new Color(29, 78, 216)
            };
            case "verb" -> new Color[]{
                    new Color(237, 221, 255),
                    new Color(109, 40, 180)
            };
            case "noun" -> new Color[]{
                    new Color(220, 252, 231),
                    new Color(21, 128, 61)
            };
            case "adverb" -> new Color[]{
                    new Color(255, 237, 213),
                    new Color(194, 65, 12)
            };
            default -> new Color[]{
                    new Color(226, 232, 240),
                    new Color(51, 65, 85)
            };
        };
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static class RoundedBadge extends JLabel {

        private final Color backgroundColor;

        RoundedBadge(String text, Color background, Color foreground) {
            super(text);
            this.backgroundColor = background;

            setOpaque(false);
            setForeground(foreground);
            setFont(new Font("Georgia", Font.BOLD, 15));
            setBorder(new EmptyBorder(8, 15, 8, 15));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g.setColor(backgroundColor);
            g.fillRoundRect(
                    0, 0, getWidth(), getHeight(), 28, 28
            );

            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
