package ui.components;

import javax.swing.*;
import java.awt.*;

public class CustomTextField extends JTextField {
    public CustomTextField(String text, int width, int height) {
        super(text);
        setBackground(Color.WHITE);
        setForeground(new Color(0x232B30));
        setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        setHorizontalAlignment(JTextField.CENTER);
        setPreferredSize(new Dimension(width, height));
        setMaximumSize(new Dimension(width, height));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(1, 10, 1, 10));
    }

    @Override
    protected void paintComponent(Graphics g) {
        RoundedStyle.paint(g, getWidth(), getHeight(), 6, getBackground(),
            hasFocus() ? new Color(0x097F75) : new Color(0xD2DAE0));
        super.paintComponent(g);
    }
}
