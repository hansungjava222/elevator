package simulation;

import model.Call;
import model.Elevator;
import strategy.DispatchStrategy;

public class SimulationEngine {
	private Elevator[] elevators;
    private Call[] calls;
    private DispatchStrategy strategy;
    private int currentTick; // 현재 틱
    private double averageWaitTime; // 최종 점수 계산용
    private int totalMovedFloors;
    
	// Tick 타이머 제어용 필드
    private boolean isRunning;
    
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

            // 모든 호출이 완료되었거나, 비상 안전 제한(500 Tick)에 도달하면 종료
            if (isAllCompleted() || currentTick >= 500) {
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
    
    // 모든 Call의 상태가 COMPLETED인지 확인 [AI]
    private boolean isAllCompleted() {
        if (calls == null) return true;
        
        for (int i = 0; i < calls.length; i++) {
            if (calls[i] != null && !calls[i].getStatus().equals("COMPLETED")) {
                return false; // 하나라도 완료되지 않은 호출이 있으면 false
            }
        }
        return true;
    }
    
    /*
    // 현재 상태 출력하는 임시 함수
    private void printTickStatus() {
        System.out.println("=== [Tick " + currentTick + "] ===");
        for (int i = 0; i < elevators.length; i++) {
            if (elevators[i] != null) {
                System.out.println("  " + elevators[i].getId() + "호기 | 현재 층: " 
                        + elevators[i].getCurrentFloor() + "층 | 방향: " 
                        + elevators[i].getDirection());
            }
        }
    }
    */
    
    // Tick 넘어갈 때 모든 걸 업데이트하는 핵심 메소드!!
    public void stepTick() {
    		// 1. 현재 Tick에 발생한 호출 깨우기 (UNOCCURRED -> WAITING)
    		for (int i = 0; i < calls.length; i++) {
    			if (calls[i] != null && calls[i].getRequestTick() == this.currentTick) {
    				calls[i].setStatus("WAITING");
    			}
    		}
    		
    		// 2. 대기 중인 호출을 엘리베이터에 배정
    		strategy.assignCalls(elevators, calls);
    		
    		// 3. 각 엘리베이터 승객 하차 후 탑승
    		for (int j = 0; j < elevators.length; j++) {
    			elevators[j].alight(currentTick);
			elevators[j].board(calls, currentTick);
    		}
    		
    		// 4. 다음 Tick에 움직일 방향(1, -1, 0) 결정
    		strategy.decideDirection(elevators, calls);
    		
    		// 5. 결정된 방향으로 한 층 이동
    		for (int j = 0; j < elevators.length; j++) {
    			elevators[j].move();
    		}
    
    		//printTickStatus();
    		this.currentTick++;
    }
    
    // 최종 점수 계산
    public void calculateResult() {
    		
    }
    
    public int getCurrentTick() {
        return currentTick;
    }
}