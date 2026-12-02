package ui.components;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;

public class CustomComboBox<T> extends JComboBox<T> {
    public CustomComboBox(T[] items) {
        this(items, 196, 35, new Color(0xF6F8F9));
    }

    public CustomComboBox(T[] items, int width, int height, Color background) {
        super(items);
        setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton("▾");
                button.setForeground(new Color(0x232B30));
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setFocusPainted(false);
                button.setContentAreaFilled(false);
                button.setOpaque(false);
                return button;
            }

            // 둥근 배경 위에 기본 UI의 사각형을 그리지 않는다.
            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds,
                                                     boolean hasFocus) {}
        });
        setOpaque(false);
        setBackground(background);
        setForeground(new Color(0x232B30));
        setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        setBorder(BorderFactory.createEmptyBorder(1, 4, 1, 4));
        setPreferredSize(new Dimension(width, height));
        setMaximumSize(new Dimension(width, height));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(CustomComboBox.this.getFont());
                label.setForeground(new Color(0x232B30));
                label.setBackground(isSelected ? new Color(0xE0E8E7) : background);
                label.setOpaque(index >= 0);
                return label;
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        RoundedStyle.paint(g, getWidth(), getHeight(), 6, getBackground(),
            hasFocus() ? new Color(0x097F75) : new Color(0xD2DAE0));
        super.paintComponent(g);
    }
}
