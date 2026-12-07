package view;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;

public class LandingView extends JPanel {

  public LandingView(Runnable onDiscover,
                     Runnable onFlashcards,
                     Runnable onQuiz,
                     Runnable onAnalytics) {

    setLayout(new GridBagLayout());
    setBackground(new Color(248, 245, 250));
    setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

    JPanel content = new JPanel();
    content.setOpaque(false);
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

    JLabel welcome = new JLabel("WELCOME TO VOCABULARYAPP");
    welcome.setFont(new Font("SansSerif", Font.BOLD, 14));
    welcome.setForeground(new Color(137, 78, 170));

    JLabel title = new JLabel("Your words. Your progress.");
    title.setFont(new Font("Georgia", Font.BOLD, 36));
    title.setForeground(new Color(65, 38, 82));

    JLabel subtitle = new JLabel(
        "Discover, practice, and grow your vocabulary."
    );
    subtitle.setFont(new Font("Georgia", Font.PLAIN, 18));
    subtitle.setForeground(new Color(110, 92, 123));

    welcome.setAlignmentX(Component.CENTER_ALIGNMENT);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);


    JPanel welcomeCard = new JPanel() {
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
            0, 0, getWidth() - 1, getHeight() - 1,
            30, 30
        );

        g.dispose();
      }
    };

    welcomeCard.setOpaque(false);
    welcomeCard.setLayout(new BoxLayout(welcomeCard, BoxLayout.Y_AXIS));
    welcomeCard.setBorder(
        BorderFactory.createEmptyBorder(35, 45, 35, 45)
    );
    welcomeCard.setMaximumSize(new Dimension(800, 260));
    welcomeCard.setAlignmentX(Component.CENTER_ALIGNMENT);

    welcomeCard.add(welcome);
    welcomeCard.add(Box.createVerticalStrut(20));
    welcomeCard.add(title);
    welcomeCard.add(Box.createVerticalStrut(15));
    welcomeCard.add(subtitle);

    content.add(welcomeCard);
    content.add(Box.createVerticalStrut(35));


    JPanel buttons = new JPanel(new GridLayout(2, 2, 16, 16));
    buttons.setOpaque(false);
    buttons.setMaximumSize(new Dimension(750, 280));
    buttons.setAlignmentX(Component.CENTER_ALIGNMENT);

    addButton(buttons, "🔎", "Discover Words",
        "Explore and save new vocabulary", onDiscover);

    addButton(buttons, "📚", "Flashcards",
        "Review words you've learned", onFlashcards);

    addButton(buttons, "✦", "Take a Quiz",
        "Challenge your vocabulary skills", onQuiz);

    addButton(buttons, "📈", "My Progress",
        "Track your learning journey", onAnalytics);

    content.add(buttons);
    add(content);
  }


  private void addButton(JPanel panel, String icon, String title,
                         String subtitle, Runnable action) {
    JButton button = new JButton(
        "<html><center>"
            + "<font size='6'>" + icon + "</font>"
            + "<br><br><b>" + title + "</b>"
            + "<br><br><font size='3'>" + subtitle + "</font>"
            + "</center></html>"
    ) {
      @Override
      protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        if (getModel().isRollover()) {
          g.setColor(new Color(145, 91, 178));
        } else {
          g.setColor(new Color(119, 65, 153));
        }

        g.fillRoundRect(
            0, 0, getWidth() - 1, getHeight() - 1,
            22, 22
        );

        g.dispose();
        super.paintComponent(graphics);
      }
    };

    button.setFont(new Font("Georgia", Font.BOLD, 18));
    button.setForeground(Color.WHITE);
    button.setContentAreaFilled(false);
    button.setBorderPainted(false);
    button.setFocusPainted(false);
    button.setOpaque(false);
    button.setRolloverEnabled(true);

    button.setBorder(
        BorderFactory.createEmptyBorder(18, 25, 18, 25)
    );

    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.addActionListener(event -> action.run());

    panel.add(button);
  }

}
