package model;

public class Elevator {
	private int id; //1호기, 2호기, 3호기를 구분하는 번호
	private int currentFloor; //현재 엘레베이터 위치(층)
	private int direction; //다음 Tick에 움직일 방향(1: 상승, -1: 하강, 0: 정지)
	private Call[] passengers; //엘레베이터 안에 타고 있는 승객 명단
	private int movedFloors; //총 몇 층 움직였는지 누적하는 카운터. 최종 점수 계산용.
	public static final int MAX_CAPACITY = 10; // 최대 정원 상수
	public static final int MIN_FLOOR = -2;  // 지하 2층(B2)
	public static final int MAX_FLOOR = 12; // 지상 12층(12F)
	private int slot; //현재 사용 중인 슬롯 개수(CustomSlotStrategy용)
	
	//생성자(초기화)
	public Elevator(int id) {
		this.id = id;
		this.currentFloor = 1; //초기 위치: 1층
		this.direction = 0; //초기 상태: 정지 상태
		this.passengers = new Call[MAX_CAPACITY]; //최대 탑승 승객: 10
		this.movedFloors = 0;
		this.slot = 0;
	}
	
	// 층 이동 처리 함수
	public void move() { 
		this.currentFloor += this.direction; // 현재층 값의 변화. direction이 1(상승), -1(하강), 0(정지)이므로 이렇게만 해주면 됨. [AI 도움]
		if (this.currentFloor == 0) {
	        this.currentFloor += this.direction; // 1층에서 하강 시 -1층으로, -1층에서 상승 시 1층으로 이동
	    }
		if (this.direction != 0)
			this.movedFloors++;
	}
	
	// 승객 탑승 처리 함수
	public void board(Call[] calls, int currentTick) {
		for (int i = 0; i < calls.length; i++) {
			if (calls[i] != null && // 값이 null인 배열의 .getStatus() 함수에 접근할시 오류가 발생! (안전장치) [AI 도움]
				calls[i].getStatus().equals("WAITING") &&
				calls[i].getAssignedElevatorId() == this.id && // 배정된 호기 확인
				calls[i].getStartFloor() == this.currentFloor) {
				for (int j = 0; j < MAX_CAPACITY; j++) {
					if (passengers[j] == null) {
						passengers[j] = calls[i]; // 엘베를 호출한 승객을 엘베 안으로 들이기
						calls[i].setStatus("BOARDED");
						calls[i].setBoardTick(currentTick);
						break; // 좌석 찾기 반복문을 빠져나온다. (안 빠져나오면 한 명이 10자리를 다 차지해 버림) [AI]
					}
				}
			}
		}
	}
	
	// 승객 하차 처리 함수
	public void alight(int currentTick) { 
		for (int j = 0; j < MAX_CAPACITY; j++) {
			if (passengers[j] != null &&
				passengers[j].getStatus().equals("BOARDED") &&
				passengers[j].getTargetFloor() == this.currentFloor) {
					passengers[j].setStatus("COMPLETED");
					passengers[j].setAlightTick(currentTick);
					if (passengers[j].isUsedSlot()) { // 슬롯을 점유했던 승객이면 하차 시 반납
						freeSlot();
					}
					passengers[j] = null;
					// break; 삭제! (같은 층에 여러 명이 동시에 내릴 수 있음) [AI 도움]
			}
		}
	}
	
	// 두 층 사이의 실제 이동 칸수 계산 (0층 없음 반영) [AI]
	public static int getDistance(int floor1, int floor2) {
		int idx1 = floor1;
		if (floor1 > 0) {
			idx1 = floor1 - 1;
		}
		
		int idx2 = floor2;
		if (floor2 > 0) {
			idx2 = floor2 - 1;
		}
		return Math.abs(idx1 - idx2);
	}
	
	// Getters, Setters 함수. 이클립스 기능으로 자동 생성.
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getCurrentFloor() {
		return currentFloor;
	}
	public void setCurrentFloor(int currentFloor) {
		this.currentFloor = currentFloor;
	}
	public int getDirection() {
		return direction;
	}
	public void setDirection(int direction) {
		this.direction = direction;
	}
	public Call[] getPassengers() {
		return passengers;
	}
	public void setPassengers(Call[] passengers) {
		this.passengers = passengers;
	}
	public int getMovedFloors() {
		return movedFloors;
	}
	public void setMovedFloors(int movedFloors) {
		this.movedFloors = movedFloors;
	}
	public int getSlot() {
		return slot;
	}
	public void allocateSlot() {
		this.slot++;
	}
	public void freeSlot() {
		if (this.slot > 0) { // 0 미만 방지 안전장치
			this.slot--;
		}
	}
}