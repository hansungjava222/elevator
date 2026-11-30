package simulation;

import model.Call;
import model.Elevator;
import strategy.DispatchStrategy;

public class SimulationEngine {
	private Elevator[] elevators;
    private Call[] calls;
    private DispatchStrategy strategy;
    private int currentTick; // 현재 틱
    
	// Tick 타이머 제어용 필드
    private boolean isRunning;
    private int tickIntervalMs = 1000;
    
    public void init(Elevator[] elevators, Call[] calls, DispatchStrategy strategy) { // 초기화
    		this.currentTick = 0;
        this.isRunning = false;
        this.elevators = elevators; // 다른 함수에서도 써야되기 때문에, 클래스 전체가 공유하는 필드로 옮겨담아야 함.
        this.calls = calls;
        this.strategy = strategy;
    }
    
    // 시뮬레이션 시작
    public void start() {
        if (isRunning) return;
        isRunning = true;

        while (isRunning) {
            stepTick(); // 1 Tick 진행

            // 임시 안전장치: 무한 루프 방지용 (나중에 '모든 Call 완료 시 stop()'으로 교체!)
            if (currentTick >= 20) {
                stop();
            }
        }
    }
    
    // 시뮬레이션 정지
    public void stop() {
        isRunning = false;
        System.out.println("=== 시뮬레이션 종료 ===");
        //calculateResult();
    }
    public void stepTick() { // Tick 넘어갈 때 모든 걸 업데이트하는 핵심 메소드!!
    	
    }
    public void calculateResult() { // 최종 점수 계산
    	
    }
    public int getCurrentTick() {
        return currentTick;
    }
}
