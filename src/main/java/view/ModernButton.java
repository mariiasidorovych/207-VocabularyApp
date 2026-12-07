package view;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ModernButton extends JButton {

    private Color buttonColor;
    private boolean hovered = false;

    public ModernButton(String text, Color background, Color foreground) {
        super(text);

        buttonColor = background;

        setForeground(foreground);
        setFont(new Font("Georgia", Font.BOLD, 16));

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);

        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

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

    public void setTheme(Color background, Color foreground) {
        buttonColor = background;
        setForeground(foreground);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        int textWidth = getFontMetrics(getFont()).stringWidth(getText());

        return new Dimension(
                Math.max(145, textWidth + 48),
                56
        );
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        int width = getWidth();
        int height = getHeight();

        boolean pressed = getModel().isPressed();
        int offset = pressed ? 2 : hovered ? 0 : 1;

        // Soft shadow
        g.setColor(new Color(50, 25, 65, 35));
        g.fillRoundRect(4, 7, width - 8, height - 11, 20, 20);

        // Matte button surface
        Color surfaceColor;

        if (!isEnabled()) {
            surfaceColor = new Color(199, 191, 202);
        } else if (pressed) {
            surfaceColor = buttonColor.darker();
        } else if (hovered) {
            surfaceColor = buttonColor.brighter();
        } else {
            surfaceColor = buttonColor;
        }

        g.setColor(surfaceColor);
        g.fillRoundRect(
                3, 2 + offset,
                width - 6, height - 10,
                20, 20
        );

        // Center button text
        String text = getText();
        g.setFont(getFont());
        g.setColor(isEnabled()
                ? getForeground()
                : new Color(99, 90, 105));

        FontMetrics metrics = g.getFontMetrics();

        int x = (width - metrics.stringWidth(text)) / 2;
        int y = (height - 10 + metrics.getAscent()
                - metrics.getDescent()) / 2 + offset;

        g.drawString(text, x, y);

        g.dispose();
    }
}
