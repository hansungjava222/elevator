package ui.panels;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;
import ui.components.CustomLabel;
import ui.components.RoundedPanel;

public class ResultPanel extends RoundedPanel {

    private final Color textColor = new Color(0x232B30);
    private final Color subColor = new Color(0x777E85);
    private final Color lineColor = new Color(0xD2DAE0);

    // 실행 결과를 표시할 라벨
    private CustomLabel waitLabel, moveLabel, scoreLabel, modeLabel;

    public ResultPanel() {
        super(260, 630, 18);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // 제목 및 설명
        add(new CustomLabel("결과", 18, Font.BOLD, textColor));
        add(Box.createVerticalStrut(3));
        modeLabel = new CustomLabel("한 번에 하나씩 실행", 11, Font.PLAIN, subColor);
        add(modeLabel);
        add(Box.createVerticalStrut(8));
        addDivider();

        // 평균 대기시간
        waitLabel = new CustomLabel("—", 30, Font.BOLD, textColor);
        addMetric("평균 대기시간", waitLabel, "실행 후 계산");
        add(Box.createVerticalStrut(8));
        addDivider();

        // 총 이동 층수
        moveLabel = new CustomLabel("—", 30, Font.BOLD, textColor);
        addMetric("총 이동 층수", moveLabel, "실행 후 계산");
        add(Box.createVerticalStrut(8));
        addDivider();

        // 최종 점수
        scoreLabel = new CustomLabel("—", 30, Font.BOLD, textColor);
        addMetric("최종 점수 (비교 후)", scoreLabel, "3개 전략 결과 확보 후 계산");

        // 남은 공간을 아래쪽에 배치
        add(Box.createVerticalGlue());
    }

    // 결과 항목의 공통 레이아웃
    private void addMetric(String title, CustomLabel value, String desc) {
        add(Box.createVerticalStrut(8));
        add(new CustomLabel(title, 13, Font.BOLD, subColor));
        add(Box.createVerticalStrut(5));
        add(value);
        add(Box.createVerticalStrut(5));
        add(new CustomLabel(desc, 11, Font.PLAIN, subColor));
    }

    // 가로 구분선 (1px)
    private void addDivider() {
        JPanel line = new JPanel();
        line.setBackground(lineColor);
        line.setPreferredSize(new Dimension(1, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setMinimumSize(new Dimension(0, 1));
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(line);
    }

    // 실행 결과 표시 (Swing EDT에서 호출)
    public void setResult(double averageWait, int movedFloors) {
        waitLabel.setText(String.format(Locale.ROOT, "%.1f Tick", averageWait));
        moveLabel.setText(movedFloors + " 층");
    }

    // 세 가지 전략 비교 후 점수 표시
    public void setScore(double score) {
        scoreLabel.setText(String.format(Locale.ROOT, "%.2f", score));
    }

    public void setMode(String text) {
        modeLabel.setText(text);
    }

    // 새로운 실행 전 초기화
    public void resetResult() {
        waitLabel.setText("—");
        moveLabel.setText("—");
        scoreLabel.setText("—");
    }
}
