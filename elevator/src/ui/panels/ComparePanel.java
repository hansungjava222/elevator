package ui.panels;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;
import ui.components.CustomLabel;
import ui.components.RoundedPanel;

public class ComparePanel extends RoundedPanel {
    private static final String EMPTY_METRICS = "평균 대기시간 —   |   총 이동 층수 —   |   최종 점수 —";

    private final Color text = new Color(0x232B30);
    private final Color muted = new Color(0x777E85);
    private final Color green = new Color(0x097F75);
    private final String[] names = {"SCAN", "LOOK", "CustomSlot"};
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
            String title = names[i] + " · Thread " + (i + 1);
            states[i] = new CustomLabel("대기 중", 12, Font.PLAIN, muted);
            header.add(new CustomLabel(title, 15, Font.BOLD, text), BorderLayout.WEST);
            header.add(states[i], BorderLayout.EAST);
            card.add(header, BorderLayout.NORTH);
            metrics[i] = new CustomLabel(EMPTY_METRICS, 13, Font.PLAIN, text);
            card.add(metrics[i], BorderLayout.CENTER);
            add(card);
            add(Box.createVerticalStrut(12));
        }
        add(Box.createVerticalGlue());
    }

    public void begin() {
        summary.setText("동일한 호출 및 초기 위치로 실행");
        for (int i = 0; i < names.length; i++) {
            states[i].setText("실행 중");
            states[i].setForeground(muted);
            metrics[i].setText(EMPTY_METRICS);
        }
    }

    public void finish(int index, boolean success, double wait, int move, double score, String status) {
        states[index].setText(success ? "완료" : "미완료");
        states[index].setForeground(success ? green : new Color(0xA54732));
        metrics[index].setText(success
            ? String.format(Locale.ROOT, "평균 대기시간 %.1f Tick   |   총 이동 층수 %d층   |   최종 점수 %.2f점",
                wait, move, score)
            : status);
    }

    public void setSummary(String text) {
        summary.setText(text);
    }
}
