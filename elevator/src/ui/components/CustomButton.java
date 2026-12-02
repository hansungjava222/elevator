package ui.components;

import javax.swing.*;
import java.awt.*;

public class CustomButton extends JButton {
    private final Color borderColor;
    private final int radius;

    public CustomButton(String text, int width, int height, Color background,
                        Color foreground, Color borderColor, int fontSize,
                        int fontStyle, int radius) {
        super(text);
        this.borderColor = borderColor;
        this.radius = radius;
        setBackground(background);
        setForeground(foreground);
        setFont(new Font("맑은 고딕", fontStyle, fontSize));
        setPreferredSize(new Dimension(width, height));
        setMaximumSize(new Dimension(width, height));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setBorder(BorderFactory.createEmptyBorder());
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Color background = getBackground();
        if (isEnabled() && getModel().isPressed()) background = background.darker();
        RoundedStyle.paint(g, getWidth(), getHeight(), radius, background,
            hasFocus() ? new Color(0x097F75).darker() : borderColor);
        super.paintComponent(g);
    }
}
