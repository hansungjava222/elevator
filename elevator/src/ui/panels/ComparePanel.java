package ui.panels;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;
import ui.components.CustomLabel;
import ui.components.RoundedPanel;

public class ComparePanel extends RoundedPanel {
    private final Color text = new Color(0x232B30);
    private final Color muted = new Color(0x777E85);
    private final Color green = new Color(0x097F75);
    private final String[] names = {"SCAN", "LOOK", "CustomSlot"};
    private final CustomLabel[] titles = new CustomLabel[3];
    private final CustomLabel[] states = new CustomLabel[3];
    private final CustomLabel[] metrics = new CustomLabel[3];
    private final CustomLabel summary;

    public ComparePanel() {
        super(620, 630, 22);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(new CustomLabel("알고리즘 병렬 실행", 18, Font.BOLD, text));
        add(Box.createVerticalStrut(8));
        summary = new CustomLabel("실행 준비", 12, Font.PLAIN, muted);
        add(summary);
        add(Box.createVerticalStrut(18));
        for (int i = 0; i < names.length; i++) {
            RoundedPanel card = new RoundedPanel(540, 108, 14);
            card.setLayout(new BorderLayout(0, 8));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);
            titles[i] = new CustomLabel(names[i], 15, Font.BOLD, text);
            states[i] = new CustomLabel("대기 중", 12, Font.PLAIN, muted);
            header.add(titles[i], BorderLayout.WEST);
            header.add(states[i], BorderLayout.EAST);
            card.add(header, BorderLayout.NORTH);
            metrics[i] = new CustomLabel("평균 대기시간 —   |   총 이동 층수 —", 13, Font.PLAIN, text);
            card.add(metrics[i], BorderLayout.CENTER);
            add(card);
            add(Box.createVerticalStrut(12));
        }
        add(Box.createVerticalGlue());
    }

    public void begin(boolean testMode) {
        summary.setText(testMode ? "동일한 임시 전략 3회 · 성능 비교 아님" : "동일한 호출 및 초기 위치로 실행");
        for (int i = 0; i < names.length; i++) {
            titles[i].setText((testMode ? "테스트 " + (i + 1) : names[i]) + " · Thread " + (i + 1));
            states[i].setText("실행 중");
            states[i].setForeground(muted);
            metrics[i].setText("평균 대기시간 —   |   총 이동 층수 —");
        }
    }

    public void finish(int index, boolean success, double wait, int move, String status) {
        states[index].setText(success ? "완료" : "미완료");
        states[index].setForeground(success ? green : new Color(0xA54732));
        metrics[index].setText(success
            ? String.format(Locale.ROOT, "평균 대기시간 %.1f Tick   |   총 이동 층수 %d층", wait, move)
            : status);
    }

    public void setSummary(String text) {
        summary.setText(text);
    }
}
