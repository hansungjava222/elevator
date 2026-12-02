package ui.panels;

import javax.swing.*;
import java.awt.*;
import ui.components.RoundedPanel;
import ui.components.CustomLabel;

public class ShaftPanel extends RoundedPanel {

    // 위에서 아래 순서 (0층 없음)
    private final int[] floors = {12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, -1, -2};
    private final int[] elevatorFloors = {3, 7, 1};

    private final Color textColor = new Color(0x232B30);
    private final Color subColor = new Color(0x777E85);
    private final Color lineColor = new Color(0xDADFE2);
    private JPanel drawingPanel;
    private CustomLabel statusLabel;

    public ShaftPanel() {
        super(620, 630, 22);
        setLayout(new BorderLayout(0, 14));

        // 상단 제목과 상태
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(new CustomLabel("운행 현황", 18, Font.BOLD, textColor), BorderLayout.WEST);
        statusLabel = new CustomLabel("호출 등록 전", 12, Font.PLAIN, subColor);
        header.add(statusLabel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // 엘리베이터를 직접 그리는 영역
        drawingPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawShafts(g, getWidth(), getHeight());
            }
        };
        drawingPanel.setOpaque(false);
        add(drawingPanel, BorderLayout.CENTER);

        // 하단 안내 문구
        add(new CustomLabel("출발층과 목적층을 선택한 뒤 호출을 추가하세요.",
                12, Font.PLAIN, subColor), BorderLayout.SOUTH);
    }

    private void drawShafts(Graphics g, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int top = 34;
        int bottom = height - 6;
        int left = Math.max(54, width * 15 / 100);
        int right = width - 14;
        int graphWidth = right - left;
        if (graphWidth < 90 || bottom - top < 14 * 10) {
            g2.dispose();
            return;
        }

        double floorHeight = (bottom - top) / (double) floors.length;
        double columnWidth = graphWidth / 3.0;
        int shaftWidth = (int) (columnWidth * 0.60);

        // 1. 층별 가로선과 층 이름
        g2.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        for (int i = 0; i < floors.length; i++) {
            int y = (int) Math.round(top + (i + 1) * floorHeight);
            int centerY = (int) Math.round(top + (i + 0.5) * floorHeight);
            g2.setColor(lineColor);
            g2.drawLine(left, y, right, y);
            g2.setColor(subColor);
            String name = floorName(floors[i]);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(name, left - 12 - fm.stringWidth(name),
                    centerY + (fm.getAscent() - fm.getDescent()) / 2);
        }

        // 2. 승강로 3개와 엘리베이터 3대
        for (int i = 0; i < elevatorFloors.length; i++) {
            int centerX = (int) Math.round(left + (i + 0.5) * columnWidth);
            int x = centerX - shaftWidth / 2;

            g2.setFont(new Font("맑은 고딕", Font.BOLD, 14));
            g2.setColor(textColor);
            drawCentered(g2, (i + 1) + "호기", centerX, top / 2);

            g2.setColor(new Color(0xF6F8F9));
            g2.fillRoundRect(x, top, shaftWidth, bottom - top, 8, 8);
            g2.setColor(lineColor);
            g2.drawRoundRect(x, top, shaftWidth, bottom - top, 8, 8);

            int row = floorIndex(elevatorFloors[i]);
            int carHeight = Math.max(8, (int) (floorHeight * 0.80));
            int carWidth = shaftWidth - 12;
            int carX = centerX - carWidth / 2;
            int carY = (int) Math.round(top + (row + 0.5) * floorHeight - carHeight / 2.0);

            g2.setColor(new Color(0xEBEFF0));
            g2.fillRoundRect(carX, carY, carWidth, carHeight, 7, 7);
            g2.setColor(textColor);
            g2.drawRoundRect(carX, carY, carWidth, carHeight, 7, 7);
            g2.setFont(new Font("맑은 고딕", Font.BOLD, 12));
            drawCentered(g2, (i + 1) + "호기 " + floorName(elevatorFloors[i]),
                    centerX, carY + carHeight / 2);
        }
        g2.dispose();
    }

    // 글자를 사각형의 중앙에 정렬
    private void drawCentered(Graphics2D g2, String text, int x, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, x - fm.stringWidth(text) / 2,
                y + (fm.getAscent() - fm.getDescent()) / 2);
    }

    private String floorName(int floor) {
        return floor < 0 ? "B" + (-floor) : floor + "F";
    }

    private int floorIndex(int floor) {
        for (int i = 0; i < floors.length; i++) {
            if (floors[i] == floor) return i;
        }
        return -1;
    }

    public void setStatus(String text) {
        statusLabel.setText(text);
    }

    // 나중에 시뮬레이션에서 호출 (Swing EDT에서 호출)
    public void setElevatorFloor(int id, int floor) {
        if (id < 1 || id > elevatorFloors.length || floorIndex(floor) == -1) {
            throw new IllegalArgumentException("잘못된 호기 또는 층입니다.");
        }
        elevatorFloors[id - 1] = floor;
        drawingPanel.repaint();
    }
}
