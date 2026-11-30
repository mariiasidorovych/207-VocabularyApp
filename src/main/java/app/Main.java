package app;

import data_access.DictionaryApiDataAccessObject;
import data_access.JsonSavedVocabularyDataAccessObject;
import interface_adaptor.save_vocab.VocabController;
import use_case.save_vocab.VocabInteractor;
import view.DiscoverView;
import data_access.JsonSavedVocabularyDataAccessObject;
import use_case.save_vocab.SavedVocabularyDataAccessInterface;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.plaf.FontUIResource;

public class Main {

    private static final Color SIDEBAR = new Color(33, 23, 45);
    private static final Color CREAM = new Color(247, 242, 240);
    private static final Color INK = new Color(48, 36, 51);
    private static final Color LAVENDER = new Color(206, 128, 122);

    public static void main(String[] args) {
        applyGeorgiaFont();
        SwingUtilities.invokeLater(Main::createWindow);
    }

    private static void applyGeorgiaFont() {
        for (Object key : UIManager.getDefaults().keySet()) {
            Object value = UIManager.getDefaults().get(key);

            if (value instanceof Font font) {
                UIManager.put(
                        key,
                        new FontUIResource(
                                "Georgia",
                                font.getStyle(),
                                font.getSize()
                        )
                );
            }
        }
    }

    private static void createWindow() {
        JFrame frame = new JFrame("VocabularyApp");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1250, 790);
        frame.setMinimumSize(new Dimension(980, 650));
        frame.setLocationRelativeTo(null);

        // Keep the existing working UC1 connections
        DictionaryApiDataAccessObject dictionary =
                new DictionaryApiDataAccessObject();

        SavedVocabularyDataAccessInterface savedVocabulary =
                new JsonSavedVocabularyDataAccessObject();

        VocabInteractor interactor =
                new VocabInteractor(dictionary, savedVocabulary);

        VocabController controller =
                new VocabController(interactor);

        // Page switching
        CardLayout cardLayout = new CardLayout();
        JPanel pagesPanel = new JPanel(cardLayout);

        pagesPanel.add(new DiscoverView(controller), "Discover");
        pagesPanel.add(
                createPlaceholder("Flashcard Study"), "Flashcards"
        );
        pagesPanel.add(
                createPlaceholder("Vocabulary Quiz"), "Quiz"
        );
        pagesPanel.add(
                createPlaceholder("Learning Analytics"), "Analytics"
        );

        // Main layout
        JPanel application = new JPanel(new BorderLayout());

        application.add(
                createSidebar(cardLayout, pagesPanel),
                BorderLayout.WEST
        );

        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.setBackground(CREAM);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(255, 252, 248));
        topBar.setBorder(new EmptyBorder(20, 32, 20, 32));

        JLabel topLabel = new JLabel("YOUR LEARNING SPACE");
        topLabel.setFont(
                new Font("Georgia", Font.BOLD, 12)
        );
        topLabel.setForeground(new Color(122, 112, 134));

        JLabel topRight = new JLabel(
                "DISCOVER  /  SAVE  /  PRACTICE"
        );
        topRight.setFont(
                new Font("Georgia", Font.PLAIN, 12)
        );
        topRight.setForeground(new Color(130, 120, 140));

        topBar.add(topLabel, BorderLayout.WEST);
        topBar.add(topRight, BorderLayout.EAST);

        rightSide.add(topBar, BorderLayout.NORTH);
        rightSide.add(pagesPanel, BorderLayout.CENTER);

        application.add(rightSide, BorderLayout.CENTER);

        frame.setContentPane(application);
        frame.setVisible(true);
    }

    private static JPanel createSidebar(
            CardLayout cardLayout,
            JPanel pagesPanel) {

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(290, 0));
        sidebar.setBorder(new EmptyBorder(32, 20, 28, 20));

        // Brand / logo
        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);

        brand.add(new LogoTile(), BorderLayout.WEST);

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(
                new BoxLayout(brandText, BoxLayout.Y_AXIS)
        );

        JLabel name = new JLabel("VocabularyApp");
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Georgia", Font.BOLD, 19));

        JLabel tagline = new JLabel("Learn something new.");
        tagline.setForeground(new Color(184, 174, 203));
        tagline.setFont(new Font("Georgia", Font.PLAIN, 12));

        brandText.add(name);
        brandText.add(Box.createVerticalStrut(5));
        brandText.add(tagline);

        brand.add(brandText, BorderLayout.CENTER);

        // Navigation
        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setLayout(
                new BoxLayout(navigation, BoxLayout.Y_AXIS)
        );

        JLabel sectionTitle = new JLabel("WORKSPACE");
        sectionTitle.setFont(
                new Font("Georgia", Font.BOLD, 11)
        );
        sectionTitle.setForeground(new Color(156, 143, 181));
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        navigation.add(sectionTitle);
        navigation.add(Box.createVerticalStrut(18));

        String[] pageNames = {
                "Discover", "Flashcards", "Quiz", "Analytics"
        };

        SidebarButton[] buttons =
                new SidebarButton[pageNames.length];

        for (int i = 0; i < pageNames.length; i++) {
            SidebarButton button =
                    new SidebarButton(pageNames[i]);

            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 57)
            );

            buttons[i] = button;
            navigation.add(button);
            navigation.add(Box.createVerticalStrut(10));
        }

        for (int i = 0; i < buttons.length; i++) {
            final int selected = i;

            buttons[i].addActionListener(event -> {
                cardLayout.show(
                        pagesPanel, pageNames[selected]
                );

                for (int j = 0; j < buttons.length; j++) {
                    buttons[j].setActive(j == selected);
                }
            });
        }

        buttons[0].setActive(true);

        JPanel navigationContainer =
                new JPanel(new BorderLayout());
        navigationContainer.setOpaque(false);
        navigationContainer.setBorder(
                new EmptyBorder(65, 0, 0, 0)
        );
        navigationContainer.add(navigation, BorderLayout.NORTH);

        // Footer
        JLabel footer = new JLabel(
                "<html>BUILD YOUR VOCABULARY<br>"
                        + "<span style='color:#BEB3D0;'>"
                        + "One word at a time.</span></html>"
        );
        footer.setFont(
                new Font("Georgia", Font.PLAIN, 12)
        );
        footer.setForeground(LAVENDER);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navigationContainer, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private static JPanel createPlaceholder(String text) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CREAM);

        JLabel label = new JLabel(text);
        label.setForeground(INK);
        label.setFont(
                new Font("Georgia", Font.BOLD, 28)
        );

        panel.add(label);
        return panel;
    }

    private static class LogoTile extends JComponent {

        LogoTile() {
            setPreferredSize(new Dimension(52, 52));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            // Purple-to-burgundy background
            g.setPaint(new GradientPaint(
                    0, 0, new Color(105, 65, 111),
                    52, 52, new Color(161, 75, 91)
            ));
            g.fillRoundRect(0, 0, 52, 52, 16, 16);

            // Back vocabulary card
            g.setColor(new Color(222, 198, 215));
            g.fillRoundRect(11, 11, 25, 29, 6, 6);

            // Front vocabulary card
            g.setColor(new Color(255, 249, 242));
            g.fillRoundRect(17, 15, 25, 29, 6, 6);

            // Two lines representing a vocabulary definition
            g.setColor(new Color(99, 65, 105));
            g.setStroke(new BasicStroke(2.2f));
            g.drawLine(22, 25, 36, 25);
            g.drawLine(22, 32, 32, 32);

            // Small coral accent
            g.setColor(new Color(228, 135, 118));
            g.fillOval(35, 10, 9, 9);

            g.dispose();
        }
    }

    // Matte navigation button with a soft selected state
    private static class SidebarButton extends JButton {

        private boolean active = false;
        private boolean hovered = false;

        SidebarButton(String text) {
            super(text);

            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("Georgia", Font.BOLD, 16));
            setForeground(new Color(198, 189, 216));

            setBorder(new EmptyBorder(17, 43, 17, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);

            setCursor(
                    Cursor.getPredefinedCursor(
                            Cursor.HAND_CURSOR
                    )
            );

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

        void setActive(boolean value) {
            active = value;
            setForeground(
                    active ? Color.WHITE
                            : new Color(198, 189, 216)
            );
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            if (active || hovered) {
                g.setColor(
                        active
                                ? new Color(87, 53, 79)
                                : new Color(64, 42, 68)
                );

                g.fillRoundRect(
                        0, 0,
                        getWidth(), getHeight(),
                        18, 18
                );
            }

            if (active) {
                g.setColor(LAVENDER);
                g.fillRoundRect(
                        0, 12, 4,
                        getHeight() - 24, 4, 4
                );
            }

            g.setColor(
                    active ? LAVENDER
                            : new Color(140, 128, 167)
            );
            g.fillOval(
                    18,
                    getHeight() / 2 - 5,
                    10, 10
            );

            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
