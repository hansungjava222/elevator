package ui.components;

import javax.swing.*;
import java.awt.*;

public class RoundedPanel extends JPanel {
    private final int radius;
    private final Color borderColor;

    public RoundedPanel(int width, int height, int padding) {
        this(width, height, padding, 7, Color.WHITE, new Color(0xDADFE2));
    }

    public RoundedPanel(int width, int height, int padding, int radius,
                        Color background, Color borderColor) {
        this.radius = radius;
        this.borderColor = borderColor;
        setPreferredSize(new Dimension(width, height));
        setBackground(background);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        RoundedStyle.paint(g, getWidth(), getHeight(), radius, getBackground(), borderColor);
    }
}
