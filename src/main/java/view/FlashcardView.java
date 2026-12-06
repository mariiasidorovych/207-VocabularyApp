package view;

import interface_adaptor.flashcard.FlashcardController;
import interface_adaptor.flashcard.FlashcardState;
import interface_adaptor.flashcard.FlashcardViewModel;
import interface_adaptor.flashcard.FlashcardViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class FlashcardView extends JPanel implements ActionListener, FlashcardViewModelListener {

    private static final Color BACKGROUND = new Color(250, 247, 251);
    private static final Color PLUM = new Color(107, 52, 130);
    private static final Color DARK = new Color(35, 27, 46);
    private static final Color MUTED = new Color(122, 111, 134);
    private static final Color BORDER = new Color(239, 230, 241);
    private static final Color LAVENDER = new Color(241, 231, 245);

    private final FlashcardViewModel flashcardViewModel;

    private final JLabel wordField;
    private final DefinitionSectionsPanel definitionsPanel;
    private final CardLayout faceLayout;
    private final JPanel faceContainer;

    private final JButton flip;
    private final JButton next;

    private FlashcardController flashcardController = null;

    public FlashcardView(FlashcardViewModel flashcardViewModel) {

        this.flashcardViewModel = flashcardViewModel;
        this.flashcardViewModel.addListener(this);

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

        JLabel title = new JLabel("Flashcard Practice");
        title.setForeground(DARK);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 32f));

        JLabel subtitle = new JLabel("Practice your vocabulary skills with flashcards.");
        subtitle.setForeground(MUTED);
        subtitle.setFont(subtitle.getFont().deriveFont(15f));

        heading.add(title);
        heading.add(Box.createVerticalStrut(8));
        heading.add(subtitle);
        header.add(heading, BorderLayout.WEST);

        // Critical: a BoxLayout must not stretch the header vertically.
        // Otherwise it creates the huge blank gap above the stat cards.
        header.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, header.getPreferredSize().height
        ));

        content.add(header);
        content.add(Box.createVerticalStrut(26));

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

// switch between the front and back of the flashcard
        faceLayout = new CardLayout();
        faceContainer = new JPanel(faceLayout);
        faceContainer.setOpaque(false);


        // FRONT: Styled vocabulary study card
        JPanel frontPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);

                Graphics2D g = (Graphics2D) graphics.create();
                g.setPaint(new GradientPaint(
                    0, 0, new Color(250, 242, 255),
                    0, getHeight(), Color.WHITE
                ));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.dispose();
            }
        };
        frontPanel.setOpaque(false);

        JPanel frontContent = new JPanel();
        frontContent.setOpaque(false);
        frontContent.setLayout(
            new BoxLayout(frontContent, BoxLayout.Y_AXIS)
        );

        // Small lavender label
        JLabel badge = new JLabel("VOCABULARY PRACTICE");
        badge.setFont(new Font("Georgia", Font.BOLD, 14));
        badge.setForeground(PLUM);
        badge.setBackground(LAVENDER);
        badge.setOpaque(true);
        badge.setBorder(new EmptyBorder(10, 20, 10, 20));
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Large vocabulary word
        wordField = new JLabel("", SwingConstants.CENTER);
        wordField.setForeground(PLUM);
        wordField.setFont(new Font("Georgia", Font.BOLD, 60));
        wordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Decorative purple line
        JPanel accentLine = new JPanel();
        accentLine.setBackground(PLUM);
        accentLine.setPreferredSize(new Dimension(80, 3));
        accentLine.setMaximumSize(new Dimension(80, 3));
        accentLine.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Study prompt
        JLabel question = new JLabel(
            "Can you recall the meaning?"
        );
        question.setFont(new Font("Georgia", Font.BOLD, 20));
        question.setForeground(DARK);
        question.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel(
            "Press Flip to reveal the definitions"
        );
        hint.setFont(new Font("Georgia", Font.PLAIN, 15));
        hint.setForeground(MUTED);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        frontContent.add(badge);
        frontContent.add(Box.createVerticalStrut(35));
        frontContent.add(wordField);
        frontContent.add(Box.createVerticalStrut(25));
        frontContent.add(accentLine);
        frontContent.add(Box.createVerticalStrut(25));
        frontContent.add(question);
        frontContent.add(Box.createVerticalStrut(12));
        frontContent.add(hint);

        frontPanel.add(frontContent);
        faceContainer.add(frontPanel, "front");


// BACK: reuse the design from UC1
        definitionsPanel = new DefinitionSectionsPanel();
        definitionsPanel.setBorder(new EmptyBorder(14, 16, 14, 16));

        JScrollPane definitionsScroll = new JScrollPane(definitionsPanel);
        definitionsScroll.setBorder(BorderFactory.createEmptyBorder());
        definitionsScroll.getViewport().setBackground(Color.WHITE);
        definitionsScroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        definitionsScroll.getVerticalScrollBar().setUnitIncrement(18);

        faceContainer.add(definitionsScroll, "back");

        chartCard.add(faceContainer, BorderLayout.CENTER);
        faceLayout.show(faceContainer, "front");


        content.add(chartCard);

        JPanel buttons = new JPanel(new GridLayout(1, 3, 16, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 156));
        buttons.setPreferredSize(new Dimension(800, 100));
        next = new OutlineButton("Next");
        next.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (evt.getSource().equals(next)) {
                            FlashcardState currState = flashcardViewModel.getState();
                            flashcardController.executeNext(currState.getDisplay());
                        }
                    }
                }
        );
        JPanel nextArea = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        nextArea.setOpaque(false);
        nextArea.add(next);
        buttons.add(nextArea);
        flip = new OutlineButton("Flip");
        flip.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (evt.getSource().equals(flip)) {
                            FlashcardState currState = flashcardViewModel.getState();
                            flashcardController.executeFlip(currState.getDisplay());
                        }
                    }
                }
        );
        JPanel flipArea = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        flipArea.setOpaque(false);
        flipArea.add(flip);
        buttons.add(flipArea);
        content.add(buttons);
        content.add(Box.createVerticalStrut(24));

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);
    }

    /**
     * React to a button click that results in evt.
     * @param evt the ActionEvent to react to
     */
    public void actionPerformed(ActionEvent evt) {
        System.out.println("Click " + evt.getActionCommand());
    }

    @Override
    public void stateChanged() {
        FlashcardState currState = flashcardViewModel.getState();

        if (currState.isShowingDefinitions()) {
            definitionsPanel.setDefinitions(currState.getDisplay());
            faceLayout.show(faceContainer, "back");
        } else {
            wordField.setText(currState.getDisplay());
            faceLayout.show(faceContainer, "front");
        }
    }


    public void setFlashcardController(
        FlashcardController flashcardController) {

        this.flashcardController = flashcardController;
        this.flashcardController.executeRefresh();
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
}
