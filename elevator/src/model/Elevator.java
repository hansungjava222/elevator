package model;

public class Elevator {
	Elevator() {
		
	}
	
	private int id; // 1호기, 2호기, 3호기를 구분하는 번호
	private int currentFloor; // 현재 엘레베이터 위치(층)
	private int direction; // 다음 Tick에 움직일 방향(1: 상승, -1: 하강, 0: 정지)
	private Call[] passengers; // 엘레베이터 안에 타고 있는 승객 명단
	//private boolean[] targetFloors; 
	private int movedFloors; // 총 몇 층 움직였는지 누적하는 카운터. 최종 점수 계산용.
	private int usedExtraSlots; // 현재 사용 중인 슬롯 개수(CustomSlotStrategy용)
	
	public void board() { // 승객 탑승 처리
		
	};
	public void alight() { // 승객 하차 처리
		
	}; 
	public void move() { // 층 이동
		
	}; 
}
