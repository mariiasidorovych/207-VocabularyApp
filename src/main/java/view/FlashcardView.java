package view;

import data_access.UserDataAccessObject;
import interface_adaptor.flashcard.FlashcardState;
import interface_adaptor.flashcard.FlashcardViewModel;
import interface_adaptor.flashcard.FlashcardViewModelListener;
import interface_adaptor.flashcard.FlashcardController;

//for temp main method
import interface_adaptor.flashcard.FlashcardPresenter;
import use_case.flashcard.FlashcardInputBoundary;
import use_case.flashcard.FlashcardInteractor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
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

    private final JLabel wordField = new JLabel();

    private final JButton flip;
    private final JButton next;
    private final JButton cancel;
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

        wordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JPanel buttons = new JPanel();
        cancel = new OutlineButton("Cancel");
        buttons.add(cancel);
        next = new OutlineButton("Next");
        buttons.add(next);
        flip = new OutlineButton("Flip");
        buttons.add(flip);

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

        cancel.addActionListener(this);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(title);
        this.add(wordField);
        this.add(buttons);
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
        wordField.setText(currState.getDisplay());
    }

    public void setFlashcardController(FlashcardController flashcardController) {
        this.flashcardController = flashcardController;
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
    }
    /**
     * temp main method for testing
     * @param args unneeded
     */
    public static void main(String[] args) {
        final JFrame application = new JFrame("User Login Example");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        FlashcardViewModel flashcardViewModel = new FlashcardViewModel();
        FlashcardView flashcardView = new FlashcardView(flashcardViewModel);

        application.add(flashcardView);

        FlashcardPresenter flashcardPresenter = new FlashcardPresenter(flashcardViewModel);
        FlashcardInputBoundary flashcardInteractor = new FlashcardInteractor(new UserDataAccessObject(""), flashcardPresenter);
        FlashcardController flashcardController = new FlashcardController(flashcardInteractor);

        flashcardView.setFlashcardController(flashcardController);
        flashcardView.flashcardController.executeNext("");

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}