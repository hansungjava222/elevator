package ui.components;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;

// CSS의 background, border, border-radius를 공통으로 그린다.
final class RoundedStyle {
    private RoundedStyle() {}

    static void paint(Graphics g, int width, int height, int radius,
                      Color background, Color border) {
        if (width <= 1 || height <= 1) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D shape = new RoundRectangle2D.Double(
            0.5, 0.5, width - 1.0, height - 1.0, radius * 2.0, radius * 2.0);
        g2.setColor(background);
        g2.fill(shape);
        if (border != null) {
            g2.setColor(border);
            g2.draw(shape);
        }
        g2.dispose();
    }
}
