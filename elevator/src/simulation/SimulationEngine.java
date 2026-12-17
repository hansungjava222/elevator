package simulation;

import model.Call;
import model.Elevator;
import strategy.DispatchStrategy;

public class SimulationEngine {
	private Elevator[] elevators;
    private Call[] calls;
    private DispatchStrategy strategy;
    private int currentTick; // 현재 틱
    
	// Tick 타이머 제어용 필드, 실제로 안쓰여서 주석처리
    // private boolean isRunning;
    
    public void init(Elevator[] elevators, Call[] calls, DispatchStrategy strategy) { // 초기화
    		this.currentTick = 0;
        //this.isRunning = false; // 안쓰임
        this.elevators = elevators; // 다른 함수에서도 써야되기 때문에, 클래스 전체가 공유하는 필드로 옮겨담아야 함.
        this.calls = calls;
        this.strategy = strategy;
    }
    
    /* 만들긴 했으나 실제로 시뮬레이션에선 안쓰이는 부분. 관련 명령 SimulationController에서 수행함(함수 중복).
    // 시뮬레이션 시작
    public void start() {
        if (isRunning) return;
        isRunning = true;

        while (isRunning) {
            stepTick(); // 1 Tick 진행

            // 모든 호출이 완료되면 종료
            if (isAllCompleted()) {
                stop();
            }
        }
    }
    
    // 시뮬레이션 정지
    public void stop() {
        isRunning = false;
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
    */
    
    // Tick 넘어갈 때 모든 걸 업데이트하는 핵심 메소드!!
    public void stepTick() {
    	
    		// move 함수를 1번으로 수정!! 그래야 화면(ui)에 보이는 call 상태와 실제 엔진 내부의 상태 싱크가 맞음.
		// 1. 직전 tick에서 결정한 방향으로 한 층 이동
		for (int j = 0; j < elevators.length; j++) {
			elevators[j].move();
		}
		
    		// 2. 현재 Tick에 발생한 호출 깨우기 (UNOCCURRED -> WAITING)
    		for (int i = 0; i < calls.length; i++) {
    			if (calls[i] != null && calls[i].getRequestTick() == this.currentTick) {
    				calls[i].setStatus("WAITING");
    			}
    		}
    		
    		// 3. 대기 중인 호출을 엘리베이터에 배정
    		strategy.assignCalls(elevators, calls);
    		
    		// 4. 각 엘리베이터 승객 하차 후 탑승
    		for (int j = 0; j < elevators.length; j++) {
    			elevators[j].alight(currentTick);
			elevators[j].board(calls, currentTick);
    		}
    		
    		// 5. 다음 Tick에 움직일 방향(1, -1, 0) 결정
    		strategy.decideDirection(elevators, calls);
    		
    		this.currentTick++;
    }
    
    public int getCurrentTick() {
        return currentTick;
    }
    
    // 평균 대기시간 계산
    public double getAverageWaitTime() {
        if (calls == null || calls.length == 0) return 0.0;
        int total = 0;
        for (int i = 0; i < calls.length; i++) {
            if (calls[i] != null) {
                total += calls[i].getBoardTick() - calls[i].getRequestTick();
            }
        }
        return (double) total / calls.length;
    }
    
    // 총 이동 층수 계산
    public int getTotalMovedFloors() {
        if (elevators == null) return 0;
        int total = 0;
        for (int i = 0; i < elevators.length; i++) {
            if (elevators[i] != null) {
                total += elevators[i].getMovedFloors();
            }
        }
        return total;
    }
    
    // 최종 점수 계산 (대기시간 점수 × 0.7 + 이동 층수 점수 × 0.3)
    public double calculateScore() {
    		// 반비례 감소
    		// 왜 하필 0.1과 0.02을 곱할까? => 체급 맞추기
    		// 평균 대기시간(Tick)과 총 이동 층수(층)는 기본 숫자 크기(스케일)가 약 5배 차이 나기 때문 [AI]
        double waitScore = 100.0 / (1.0 + getAverageWaitTime() * 0.1);
        double moveScore = 100.0 / (1.0 + getTotalMovedFloors() * 0.02);
        return waitScore * 0.7 + moveScore * 0.3;
    }
}