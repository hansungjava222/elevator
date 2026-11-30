package strategy;

import model.Call;
import model.Elevator;

public interface DispatchStrategy {
	void assignCalls(Elevator[] elevators, Call[] calls); //엘리베이터 3대 중 어떤 호기가 승객의 호출을 담당할지 결정
	void decideDirection(Elevator[] elevators); //다음 Tick에 이동 방향을 정해줌.
}
