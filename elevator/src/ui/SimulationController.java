package ui;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import model.Call;
import model.Elevator;
import simulation.SimulationEngine;
import strategy.DispatchStrategy;
import strategy.ScanStrategy;
import strategy.LookStrategy;
import strategy.CustomSlotStrategy;
import ui.panels.SettingsPanel;
import ui.panels.ShaftPanel;
import ui.panels.ResultPanel;
import ui.panels.ComparePanel;
import ui.test.TestDispatchStrategy;
import ui.test.TestElevator;

// GUI 제어는 EDT에서, 병렬 계산은 별도의 작업 스레드에서 처리
public class SimulationController {
    private final SettingsPanel panelSettings;
    private final ShaftPanel panelShaft;
    private final ResultPanel panelResult;
    private final ComparePanel panelCompare;
    private final JLabel lblStep;
    private final Runnable showShaft, showCompare;
    private final Timer timer;
    private final int[] startFloors = {3, 7, 1};
    private final String[] names = {"SCAN", "LOOK", "CustomSlot"};

    private Run singleRun;
    private boolean running;
    private ExecutorService pool;
    private int runId; // 초기화 이후 늦게 도착한 결과는 무시
    private int finished, succeeded;

    public SimulationController(SettingsPanel panelSettings, ShaftPanel panelShaft,
            ResultPanel panelResult, JLabel lblStep, ComparePanel panelCompare,
            Runnable showShaft, Runnable showCompare) {
        this.panelSettings = panelSettings;
        this.panelShaft = panelShaft;
        this.panelResult = panelResult;
        this.lblStep = lblStep;
        this.panelCompare = panelCompare;
        this.showShaft = showShaft;
        this.showCompare = showCompare;
        timer = new Timer(1000, e -> stepTick());
        panelSettings.setOnRun(this::start);
        panelSettings.setOnReset(this::reset);
        panelSettings.setOnParallel(this::startParallel);
        panelSettings.setRunning(false);
    }

    private DispatchStrategy createStrategy(String name, boolean testMode) {
        if (testMode) return new TestDispatchStrategy();
        switch (name) {
            case "SCAN": return new ScanStrategy();
            case "LOOK": return new LookStrategy();
            case "CustomSlot": return new CustomSlotStrategy();
            default: throw new IllegalArgumentException("알 수 없는 배차 전략");
        }
    }

    private boolean validateCalls(Call[] calls) {
        if (calls.length == 0) {
            showShaft.run();
            panelShaft.setStatus("호출을 먼저 등록하세요.");
            return false;
        }
        for (Call call : calls) {
            if (call.getRequestTick() > 1000) {
                showShaft.run();
                panelShaft.setStatus("테스트용 발생 Tick 제한: 1000");
                return false;
            }
        }
        return true;
    }

    public void start() {
        if (running) return;
        Call[] calls = panelSettings.getCalls();
        if (!validateCalls(calls)) return;
        boolean test = panelSettings.isTestMode();
        singleRun = new Run(calls, panelSettings.getSelectedStrategy(), test);
        showShaft.run();
        panelResult.resetResult();
        panelResult.setMode(test ? "UI 테스트 결과 · 임시 전략" : "한 번에 하나씩 실행");
        running = true;
        panelSettings.setRunning(true);
        lblStep.setText("02 / 05 · 시뮬레이션 실행");
        updateScreen();
        timer.start();
    }

    // 개별 실행: 한 Tick씩 진행하고 화면 갱신
    void stepTick() {
        if (!running || singleRun == null) return;
        try {
            String failure = singleRun.step();
            if (failure != null) {
                stopSingle(failure, false);
                return;
            }
            updateScreen();
            if (singleRun.allCompleted()) {
                panelResult.setResult(singleRun.averageWait(), singleRun.totalMove());
                stopSingle("Tick " + singleRun.engine.getCurrentTick() + " · 완료", true);
            } else if (singleRun.limitReached()) {
                stopSingle("Tick 제한 도달 · 미완료", false);
            }
        } catch (RuntimeException e) {
            e.printStackTrace();
            stopSingle("운행 오류 · 콘솔 확인", false);
        }
    }

    private void updateScreen() {
        for (Elevator elevator : singleRun.elevators) {
            panelShaft.setElevatorFloor(elevator.getId(), elevator.getCurrentFloor());
        }
        panelSettings.updateCallStatuses(singleRun.calls);
        panelShaft.setStatus((singleRun.test ? "테스트 · " : "") + "Tick "
                + singleRun.engine.getCurrentTick() + " · 실행 중");
    }

    private void stopSingle(String status, boolean completed) {
        timer.stop();
        if (singleRun != null) {
            panelSettings.updateCallStatuses(singleRun.calls);
            if (singleRun.test) status = "테스트 · " + status;
        }
        singleRun = null;
        running = false;
        panelSettings.setRunning(false);
        panelShaft.setStatus(status);
        lblStep.setText(completed ? "03 / 05 · 실행 결과" : "02 / 05 · 실행 중단");
    }

    // 병렬 실행: 각각 다른 엔진, 엘리베이터, 호출 및 전략 객체 사용
    public void startParallel() {
        if (running) return;
        if (!validateCalls(panelSettings.getCalls())) return;
        boolean test = panelSettings.isTestMode();
        final int id = ++runId;
        finished = 0;
        succeeded = 0;
        running = true;
        panelSettings.setRunning(true);
        // 개별 운행의 호출 상태를 초기 상태로 되돌림
        panelSettings.updateCallStatuses(panelSettings.getCalls());
        panelResult.resetResult();
        panelResult.setMode("병렬 결과는 중앙 화면에 표시");
        showCompare.run();
        panelCompare.begin(test);
        lblStep.setText("04 / 05 · 병렬 실행");

        pool = Executors.newFixedThreadPool(3);
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            // EDT에서 호출 복사. 작업 스레드는 Swing 객체에 접근하지 않음.
            final Run run = new Run(panelSettings.getCalls(), names[i], test);
            pool.submit(() -> {
                Outcome outcome = calculate(run);
                SwingUtilities.invokeLater(() -> acceptResult(id, index, outcome, test));
            });
        }
        pool.shutdown(); // 등록된 세 작업이 모두 끝나면 스레드 종료
    }

    private Outcome calculate(Run run) {
        try {
            while (!Thread.currentThread().isInterrupted() && !run.limitReached()) {
                String failure = run.step();
                if (failure != null) return new Outcome(false, 0, 0, failure);
                if (run.allCompleted()) {
                    return new Outcome(true, run.averageWait(), run.totalMove(), "완료");
                }
            }
            return new Outcome(false, 0, 0, "Tick 제한 또는 실행 취소");
        } catch (RuntimeException e) {
            e.printStackTrace();
            return new Outcome(false, 0, 0, "운행 오류 · 콘솔 확인");
        }
    }

    // 결과만 EDT로 전달하여 Swing의 스레드 안전성 유지
    private void acceptResult(int id, int index, Outcome outcome, boolean test) {
        if (id != runId || !running) return;
        panelCompare.finish(index, outcome.success, outcome.wait, outcome.move, outcome.status);
        finished++;
        if (outcome.success) succeeded++;
        if (finished == names.length) {
            running = false;
            pool = null;
            panelSettings.setRunning(false);
            panelCompare.setSummary((test ? "테스트 · 성능 비교 아님 · " : "")
                + "완료 " + succeeded + " / " + names.length + " · 점수 계산 미연결");
            lblStep.setText("05 / 05 · 병렬 실행 결과");
        }
    }

    public void reset() {
        timer.stop();
        runId++;
        if (pool != null) {
            pool.shutdownNow();
            pool = null;
        }
        running = false;
        singleRun = null;
        panelSettings.resetCalls();
        panelSettings.setRunning(false);
        panelResult.resetResult();
        panelResult.setMode("한 번에 하나씩 실행");
        for (int i = 0; i < startFloors.length; i++) {
            panelShaft.setElevatorFloor(i + 1, startFloors[i]);
        }
        showShaft.run();
        panelShaft.setStatus("호출 등록 전");
        lblStep.setText("01 / 05 · 호출 설정");
    }

    // 실행 단위의 데이터: 개별 실행과 병렬 실행에서 동일한 규칙 사용
    private class Run {
        final SimulationEngine engine = new SimulationEngine();
        final Elevator[] elevators = new Elevator[startFloors.length];
        final Call[] calls;
        final boolean test;
        final int maxTick;

        Run(Call[] calls, String name, boolean test) {
            this.calls = calls;
            this.test = test;
            int lastRequest = 0;
            for (Call call : calls) lastRequest = Math.max(lastRequest, call.getRequestTick());
            maxTick = lastRequest + 100; // 기존 임시 안전 제한
            for (int i = 0; i < elevators.length; i++) {
                elevators[i] = test ? new TestElevator(i + 1) : new Elevator(i + 1);
                elevators[i].setCurrentFloor(startFloors[i]);
            }
            engine.init(elevators, calls, createStrategy(name, test));
        }

        String step() {
            engine.stepTick();
            for (Elevator elevator : elevators) {
                int floor = elevator.getCurrentFloor();
                if (floor == 0 || floor < -2 || floor > 12) {
                    return "운행 중단: " + floor + "층 (층 이동 확인)";
                }
            }
            return null;
        }

        boolean allCompleted() {
            for (Call call : calls) {
                if (!"COMPLETED".equals(call.getStatus())) return false;
            }
            return true;
        }

        boolean limitReached() {
            return engine.getCurrentTick() >= maxTick;
        }

        double averageWait() {
            long total = 0;
            for (Call call : calls) total += (long) call.getBoardTick() - call.getRequestTick();
            return (double) total / calls.length;
        }

        int totalMove() {
            int total = 0;
            for (Elevator elevator : elevators) total += elevator.getMovedFloors();
            return total;
        }
    }

    private static class Outcome {
        final boolean success;
        final double wait;
        final int move;
        final String status;
        Outcome(boolean success, double wait, int move, String status) {
            this.success = success;
            this.wait = wait;
            this.move = move;
            this.status = status;
        }
    }
}
