package ui.components;

import javax.swing.*;
import java.awt.*;

public class CustomLabel extends JLabel {
    public CustomLabel(String text, int size, int style, Color color) {
        super(text);
        setFont(new Font("맑은 고딕", style, size));
        setForeground(color);
        setAlignmentX(Component.LEFT_ALIGNMENT);
    }
}
