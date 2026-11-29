package strategy;

public interface DispatchStrategy {
	void assignCalls(); //엘리베이터 3대 중 어떤 호기가 승객의 호출을 담당할지 결정
	void decideDirection(); //다음 Tick에 이동 방향을 정해줌.
}
