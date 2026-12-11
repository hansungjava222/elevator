package strategy;

import model.Call;
import model.Elevator;

public interface DispatchStrategy {
	
	public static final int NOT_AVAILABLE = Integer.MAX_VALUE;
	
	void assignCalls(Elevator[] elevators, Call[] calls); //엘리베이터 3대 중 어떤 호기가 승객의 호출을 담당할지 결정
	int calcCost(Elevator elevator, Call call);
	void decideDirection(Elevator[] elevators, Call[] calls); //다음 Tick에 움직일 방향(1, -1, 0) 결정
}
