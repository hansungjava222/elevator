package ui.panels;

import javax.swing.*;
import java.awt.*;
import ui.components.*;
import model.Call;

public class SettingsPanel extends RoundedPanel {
    private static final Color TEXT = new Color(0x232B30);
    private static final Color MUTED = new Color(0x777E85);
    private static final Color LIGHT = new Color(0xF6F8F9);
    private static final Color BORDER = new Color(0xD2DAE0);
    private static final Color GREEN = new Color(0x097F75);
    private static final int CALL_ROW_HEIGHT = 18;
    private static final int CALL_LIST_HEIGHT = 8 * CALL_ROW_HEIGHT + 2;

    // 나중에 이벤트와 SimulationEngine을 연결할 때 사용할 변수
    private CustomComboBox<String> comboStrategy, comboStartFloor, comboTargetFloor;
    private CustomTextField tickField;
    private CustomButton addButton, runButton, resetButton, parallelButton;
    private RoundedPanel callListPanel;
    private CustomLabel callListLabel;
    private DefaultListModel<Call> callModel = new DefaultListModel<>();
    private JList<Call> callList;
    private JScrollPane callScroll;
    private CustomButton deleteButton;
    private int nextId = 1;
    private boolean running;
    private JCheckBox testMode;
    private Runnable onReset = this::resetCalls;

    public SettingsPanel() {
        super(232, 660, 0);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        // Figma: content-stack은 x=18, action은 x=14
        setBorder(BorderFactory.createEmptyBorder(18, 14, 0, 0));

        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.add(Box.createHorizontalStrut(4));
        row.add(createContentStack());
        size(row, 200, row.getPreferredSize().height);
        add(row);
        add(Box.createVerticalStrut(12));

        // 3개 스레드 병렬 실행 버튼 (action)
        parallelButton = new CustomButton("3개 스레드 병렬 실행", 196, 42,
            GREEN, Color.WHITE, null, 13, Font.BOLD, 7);
        size(parallelButton, 196, 42);
        add(parallelButton);
        add(Box.createVerticalStrut(8));
        // 실제 전략이 완성되기 전에는 테스트 모드로 UI 확인
        testMode = new JCheckBox("UI 테스트 모드", true);
        testMode.setOpaque(false);
        testMode.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        testMode.setForeground(MUTED);
        testMode.setToolTipText("임시 전략으로 동작 확인 (실제 알고리즘 비교 아님)");
        size(testMode, 196, 23);
        add(testMode);
        add(Box.createVerticalGlue());

        // 버튼 이벤트 연결
        addButton.addActionListener(e -> addCall());
        deleteButton.addActionListener(e -> deleteCall());
        resetButton.addActionListener(e -> onReset.run());
        comboStrategy.addActionListener(e -> updateRunText());
        testMode.addActionListener(e -> updateRunText());
        updateRunText();
    }

    private void updateRunText() {
        runButton.setText(isTestMode() ? "테스트 운행" : getSelectedStrategy() + " 실행");
        parallelButton.setText(isTestMode() ? "3개 스레드 테스트" : "3개 스레드 병렬 실행");
    }

    public boolean isTestMode() {
        return testMode.isSelected();
    }

    public void setOnParallel(Runnable action) {
        parallelButton.addActionListener(e -> action.run());
    }

    private JPanel createContentStack() {
        JPanel panel = column();

        // 제목과 설명 (auto-layout, gap 3px)
        JPanel header = column();
        size(header, 196, 38);
        header.add(label("설정", 18, Font.BOLD, TEXT, 196, 22));
        header.add(Box.createVerticalStrut(3));
        header.add(label("이동 요청을 등록해주세요", 11, Font.PLAIN, MUTED, 196, 13));
        panel.add(header);
        panel.add(Box.createVerticalStrut(8));

        // 배차 전략
        String[] strategies = {"SCAN", "LOOK", "CustomSlot"};
        comboStrategy = new CustomComboBox<>(strategies, 196, 35, LIGHT);
        panel.add(field("배차 전략", comboStrategy, 196, 35));
        panel.add(Box.createVerticalStrut(8));

        // 출발층과 목적층 (94px + 8px + 94px)
        String[] floors = {"B2", "B1", "1F", "2F", "3F", "4F", "5F", "6F",
                           "7F", "8F", "9F", "10F", "11F", "12F"};
        comboStartFloor = new CustomComboBox<>(floors, 94, 37, Color.WHITE);
        comboTargetFloor = new CustomComboBox<>(floors, 94, 37, Color.WHITE);
        comboStartFloor.setSelectedItem("3F");
        comboTargetFloor.setSelectedItem("8F");

        JPanel floorPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        floorPanel.setOpaque(false);
        size(floorPanel, 196, 57);
        floorPanel.add(field("출발층 · B2~12F", comboStartFloor, 94, 37));
        floorPanel.add(field("목적층 · B2~12F", comboTargetFloor, 94, 37));
        panel.add(floorPanel);
        panel.add(Box.createVerticalStrut(8));

        // 발생 Tick
        tickField = new CustomTextField("0", 196, 36);
        panel.add(field("발생 Tick", tickField, 196, 36));
        panel.add(Box.createVerticalStrut(8));

        // 호출 추가
        addButton = new CustomButton("+ 호출 추가", 196, 39, Color.WHITE,
            TEXT, BORDER, 13, Font.BOLD, 6);
        size(addButton, 196, 39);
        panel.add(addButton);
        panel.add(Box.createVerticalStrut(8));

        // 등록된 호출 (빈 상태 또는 스크롤 가능한 호출 목록)
        callListPanel = new RoundedPanel(196, CALL_LIST_HEIGHT, 0, 6, LIGHT, null);
        callListPanel.setLayout(new BorderLayout());
        callListLabel = new CustomLabel("아직 등록된 호출이 없습니다", 11, Font.PLAIN, MUTED);
        callListLabel.setHorizontalAlignment(SwingConstants.CENTER);
        callListPanel.add(callListLabel, BorderLayout.CENTER);

        callList = new JList<>(callModel);
        callList.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
        callList.setBackground(LIGHT);
        callList.setForeground(TEXT);
        callList.setSelectionBackground(new Color(0xDDEDEA));
        callList.setSelectionForeground(TEXT);
        callList.setFixedCellHeight(CALL_ROW_HEIGHT);
        callList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        callList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list,
                    Object value, int index, boolean selected, boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, selected, focus);
                if (value instanceof Call) {
                    Call call = (Call) value;
                    label.setText("<html>#" + call.getId() + " " + floorName(call.getStartFloor())
                        + " → " + floorName(call.getTargetFloor()) + " · T" + call.getRequestTick()
                        + " " + coloredStatus(call.getStatus()) + "</html>");
                }
                return label;
            }
        });
        callScroll = new JScrollPane(callList,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        callScroll.setBorder(BorderFactory.createEmptyBorder(1, 4, 1, 4));
        callScroll.setBackground(LIGHT);

        // 등록된 호출 제목 오른쪽에 삭제 버튼 배치
        JPanel listHeader = new JPanel(new BorderLayout());
        listHeader.setOpaque(false);
        size(listHeader, 196, 15);
        listHeader.add(new CustomLabel("등록된 호출", 12, Font.PLAIN, MUTED), BorderLayout.WEST);
        deleteButton = new CustomButton("삭제", 36, 15, Color.WHITE,
            MUTED, null, 11, Font.PLAIN, 4);
        deleteButton.setEnabled(false);
        listHeader.add(deleteButton, BorderLayout.EAST);
        callList.addListSelectionListener(e ->
            deleteButton.setEnabled(!running && callList.getSelectedIndex() >= 0));

        JPanel listField = column();
        size(listField, 196, 15 + 5 + CALL_LIST_HEIGHT);
        listField.add(listHeader);
        listField.add(Box.createVerticalStrut(5));
        size(callListPanel, 196, CALL_LIST_HEIGHT);
        listField.add(callListPanel);
        panel.add(listField);
        panel.add(Box.createVerticalStrut(8));

        // 구분선
        JPanel divider = new JPanel();
        divider.setBackground(BORDER);
        size(divider, 196, 1);
        panel.add(divider);
        panel.add(Box.createVerticalStrut(8));

        // 실행 및 초기화
        runButton = new CustomButton("SCAN 실행", 196, 42, LIGHT,
            TEXT, BORDER, 13, Font.BOLD, 6);
        size(runButton, 196, 42);
        panel.add(runButton);
        panel.add(Box.createVerticalStrut(8));

        resetButton = new CustomButton("초기화", 196, 32, Color.WHITE,
            TEXT, BORDER, 13, Font.BOLD, 6);
        size(resetButton, 196, 32);
        panel.add(resetButton);
        return panel;
    }

    // 호출 추가 버튼을 눌렀을 때 실행
    private void addCall() {
        Call call;
        try {
            call = createCall();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        }

        callModel.addElement(call);
        nextId++;
        refreshCallList();
        callList.ensureIndexIsVisible(callModel.size() - 1);
    }

    // 입력값 검사 후 팀원이 만든 Call 객체 생성
    private Call createCall() {
        int startFloor = floorNumber((String) comboStartFloor.getSelectedItem());
        int targetFloor = floorNumber((String) comboTargetFloor.getSelectedItem());

        if (startFloor == targetFloor) {
            throw new IllegalArgumentException("출발층과 목적층은 달라야 합니다.");
        }

        int requestTick;
        try {
            requestTick = Integer.parseInt(tickField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("발생 Tick은 정수로 입력해주세요.");
        }
        if (requestTick < 0) {
            throw new IllegalArgumentException("발생 Tick은 0 이상이어야 합니다.");
        }

        return new Call(nextId, startFloor, targetFloor, requestTick);
    }

    // 선택한 호출만 삭제 (나머지 호출의 id는 유지)
    private void deleteCall() {
        int index = callList.getSelectedIndex();
        if (index == -1) return;
        callModel.remove(index);
        callList.clearSelection();
        refreshCallList();
    }

    // 호출 목록과 입력값 초기화
    public void resetCalls() {
        callModel.clear();
        nextId = 1;
        comboStartFloor.setSelectedItem("3F");
        comboTargetFloor.setSelectedItem("8F");
        tickField.setText("0");
        refreshCallList();
    }

    // 호출이 없으면 안내 문구, 있으면 JList 표시
    private void refreshCallList() {
        callListPanel.removeAll();
        if (callModel.isEmpty()) {
            callListPanel.add(callListLabel, BorderLayout.CENTER);
        } else {
            callListPanel.add(callScroll, BorderLayout.CENTER);
        }
        deleteButton.setEnabled(!running && callList.getSelectedIndex() >= 0);
        callListPanel.revalidate();
        callListPanel.repaint();
    }

    // "B2" -> -2, "3F" -> 3
    private int floorNumber(String floor) {
        if (floor.startsWith("B")) {
            return -Integer.parseInt(floor.substring(1));
        }
        return Integer.parseInt(floor.substring(0, floor.length() - 1));
    }

    private String floorName(int floor) {
        if (floor < 0) return "B" + (-floor);
        return floor + "F";
    }

    // 엔진에 넘길 호출 배열 (실행마다 새로운 Call 객체 생성)
    public Call[] getCalls() {
        Call[] calls = new Call[callModel.size()];
        for (int i = 0; i < calls.length; i++) {
            Call call = callModel.getElementAt(i);
            calls[i] = new Call(call.getId(), call.getStartFloor(),
                call.getTargetFloor(), call.getRequestTick());
        }
        return calls;
    }

    public String getSelectedStrategy() {
        return (String) comboStrategy.getSelectedItem();
    }

    // Controller에서 실행 및 초기화 버튼의 동작을 연결
    public void setOnRun(Runnable action) {
        runButton.addActionListener(e -> action.run());
    }

    public void setOnReset(Runnable action) {
        onReset = action;
    }

    // 실행 중에는 입력값을 변경하지 못하게 함 (초기화는 가능)
    public void setRunning(boolean running) {
        this.running = running;
        comboStrategy.setEnabled(!running);
        comboStartFloor.setEnabled(!running);
        comboTargetFloor.setEnabled(!running);
        tickField.setEnabled(!running);
        addButton.setEnabled(!running);
        runButton.setEnabled(!running);
        deleteButton.setEnabled(!running && callList.getSelectedIndex() >= 0);
        parallelButton.setEnabled(!running);
        testMode.setEnabled(!running);
    }

    // 엔진에서 바뀐 호출 상태만 목록에 반영
    public void updateCallStatuses(Call[] calls) {
        for (int i = 0; i < callModel.size(); i++) {
            Call item = callModel.getElementAt(i);
            for (Call call : calls) {
                if (item.getId() == call.getId()) {
                    item.setStatus(call.getStatus());
                    break;
                }
            }
        }
        callList.repaint();
    }

    private String coloredStatus(String status) {
        switch (status) {
            case "WAITING": return "<font color='#8A4B00'>대기</font>";
            case "BOARDED": return "<font color='#185CBC'>탑승</font>";
            case "COMPLETED": return "<font color='#08685A'>완료</font>";
            default: return "<font color='#5C6470'>미발생</font>";
        }
    }

    // flex-direction: column
    private JPanel column() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    // 라벨과 입력 컴포넌트를 세로로 묶음 (gap: 5px)
    private JPanel field(String text, JComponent control, int width, int height) {
        JPanel panel = column();
        size(panel, width, 15 + 5 + height);
        panel.add(label(text, 12, Font.PLAIN, MUTED, width, 15));
        panel.add(Box.createVerticalStrut(5));
        size(control, width, height);
        panel.add(control);
        return panel;
    }

    private CustomLabel label(String text, int fontSize, int style, Color color,
                              int width, int height) {
        CustomLabel label = new CustomLabel(text, fontSize, style, color);
        size(label, width, height);
        return label;
    }

    // Figma에서 지정한 고정 너비와 높이 (BoxLayout이 늘리지 않도록 설정)
    private void size(JComponent component, int width, int height) {
        Dimension d = new Dimension(width, height);
        component.setPreferredSize(d);
        component.setMinimumSize(d);
        component.setMaximumSize(d);
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
    }
}
