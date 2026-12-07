package app;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SidebarShell extends JPanel {

    private static final Color SIDEBAR = new Color(33, 23, 45);
    private static final Color CREAM = new Color(247, 242, 240);
    private static final Color LAVENDER = new Color(206, 128, 122);
    private static final String[] PAGE_NAMES = {
        "Home", "Discover", "Flashcards", "Quiz", "Analytics"
    };

    public SidebarShell(JTabbedPane tabs) {
        setLayout(new BorderLayout());
        setBackground(CREAM);

        // Keep the existing UC4 tab contents and controller wiring;
        // display those pages without a native tab strip.
        tabs.setTabPlacement(JTabbedPane.TOP);
        tabs.setUI(new HiddenTabsUI());
        tabs.setBorder(BorderFactory.createEmptyBorder());
        tabs.setBackground(CREAM);

        add(createSidebar(tabs), BorderLayout.WEST);

        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.setBackground(CREAM);
        rightSide.add(createTopBar(), BorderLayout.NORTH);
        rightSide.add(tabs, BorderLayout.CENTER);
        add(rightSide, BorderLayout.CENTER);
    }

    private JPanel createSidebar(JTabbedPane tabs) {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(290, 0));
        sidebar.setBorder(new EmptyBorder(32, 20, 28, 20));

        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        brand.add(new LogoTile(), BorderLayout.WEST);

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("VocabularyApp");
        name.setFont(new Font("Georgia", Font.BOLD, 19));
        name.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("Learn something new.");
        tagline.setFont(new Font("Georgia", Font.PLAIN, 12));
        tagline.setForeground(new Color(184, 174, 203));
        brandText.add(name);
        brandText.add(Box.createVerticalStrut(5));
        brandText.add(tagline);
        brand.add(brandText, BorderLayout.CENTER);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));

        JLabel sectionTitle = new JLabel("WORKSPACE");
        sectionTitle.setFont(new Font("Georgia", Font.BOLD, 11));
        sectionTitle.setForeground(new Color(156, 143, 181));
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        navigation.add(sectionTitle);
        navigation.add(Box.createVerticalStrut(18));

        SidebarButton[] buttons = new SidebarButton[PAGE_NAMES.length];
        for (int i = 0; i < PAGE_NAMES.length; i++) {
            SidebarButton button = new SidebarButton(PAGE_NAMES[i]);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 57));
            buttons[i] = button;

            int tabIndex = tabs.indexOfTab(PAGE_NAMES[i]);
            if (tabIndex < 0 && i < tabs.getTabCount()) {
                tabIndex = i;
            }
            if (tabIndex < 0) {
                button.setEnabled(false);
            } else {
                final int targetTab = tabIndex;
                button.addActionListener(event -> tabs.setSelectedIndex(targetTab));
            }

            navigation.add(button);
            navigation.add(Box.createVerticalStrut(10));
        }

        tabs.addChangeListener(event -> {
            int selected = tabs.getSelectedIndex();
            for (int i = 0; i < buttons.length; i++) {
                int tabIndex = tabs.indexOfTab(PAGE_NAMES[i]);
                if (tabIndex < 0 && i < tabs.getTabCount()) {
                    tabIndex = i;
                }
                buttons[i].setActive(tabIndex == selected);
            }
        });
        if (tabs.getTabCount() > 0) {
            int selected = tabs.getSelectedIndex();
            for (int i = 0; i < buttons.length; i++) {
                int tabIndex = tabs.indexOfTab(PAGE_NAMES[i]);
                if (tabIndex < 0 && i < tabs.getTabCount()) tabIndex = i;
                buttons[i].setActive(tabIndex == selected);
            }
        }

        JPanel navigationContainer = new JPanel(new BorderLayout());
        navigationContainer.setOpaque(false);
        navigationContainer.setBorder(new EmptyBorder(65, 0, 0, 0));
        navigationContainer.add(navigation, BorderLayout.NORTH);
        sidebar.add(navigationContainer, BorderLayout.CENTER);

        JLabel footer = new JLabel(
                "<html>BUILD YOUR VOCABULARY<br>"
                        + "<span style='color:#BEB3D0;'>One word at a time.</span></html>"
        );
        footer.setFont(new Font("Georgia", Font.PLAIN, 12));
        footer.setForeground(LAVENDER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(255, 252, 248));
        topBar.setBorder(new EmptyBorder(20, 32, 20, 32));

        JLabel left = new JLabel("YOUR LEARNING SPACE");
        left.setFont(new Font("Georgia", Font.BOLD, 12));
        left.setForeground(new Color(122, 112, 134));

        JLabel right = new JLabel("DISCOVER  /  SAVE  /  PRACTICE");
        right.setFont(new Font("Georgia", Font.PLAIN, 12));
        right.setForeground(new Color(130, 120, 140));

        topBar.add(left, BorderLayout.WEST);
        topBar.add(right, BorderLayout.EAST);
        return topBar;
    }

    private static class HiddenTabsUI extends BasicTabbedPaneUI {
        @Override
        protected int calculateTabAreaHeight(int placement, int runCount,
                                             int maxHeight) {
            return 0;
        }

        @Override
        protected void paintTabArea(Graphics g, int placement, int selectedIndex) {
            // Navigation appears in the sidebar instead.
        }

        @Override
        protected void paintContentBorder(Graphics g, int placement,
                                          int selectedIndex) {
            // No default gray frame around the page.
        }
    }

    private static class LogoTile extends JComponent {
        LogoTile() {
            setPreferredSize(new Dimension(52, 52));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(105, 65, 111),
                    52, 52, new Color(161, 75, 91)));
            g.fillRoundRect(0, 0, 52, 52, 16, 16);
            g.setColor(new Color(222, 198, 215));
            g.fillRoundRect(11, 11, 25, 29, 6, 6);
            g.setColor(new Color(255, 249, 242));
            g.fillRoundRect(17, 15, 25, 29, 6, 6);
            g.setColor(new Color(99, 65, 105));
            g.setStroke(new BasicStroke(2.2f));
            g.drawLine(22, 25, 36, 25);
            g.drawLine(22, 32, 32, 32);
            g.setColor(new Color(228, 135, 118));
            g.fillOval(35, 10, 9, 9);
            g.dispose();
        }
    }

    private static class SidebarButton extends JButton {
        private boolean active;
        private boolean hovered;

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

        void setActive(boolean value) {
            active = value;
            setForeground(active ? Color.WHITE : new Color(198, 189, 216));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            if (active || hovered) {
                g.setColor(active
                        ? new Color(87, 53, 79)
                        : new Color(64, 42, 68));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            }
            if (active) {
                g.setColor(LAVENDER);
                g.fillRoundRect(0, 12, 4, getHeight() - 24, 4, 4);
            }
            g.setColor(active ? LAVENDER : new Color(140, 128, 167));
            g.fillOval(18, getHeight() / 2 - 5, 10, 10);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
