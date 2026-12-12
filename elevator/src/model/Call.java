package model;

public class Call {
	private int id; //호출 id
	private int startFloor; //탑승층
	private int targetFloor; //하차층
	private int requestTick; //호출할 때의 Tick. 최종 점수 계산용.
	private int boardTick; //탑승할 때의 Tick. 최종 점수 계산용.
	private int alightTick; //하차할 때의 Tick.
	private String status; //미발생(UNOCCURRED), 대기(WAITING), 탑승(BOARDED), 완료(COMPLETED)
	private int direction; //이동 방향
	private int assignedElevatorId; // 배정된 호기 번호 (-1: 미배정) [AI 도움]
	private boolean usedSlot; // 슬롯을 사용하여 배정된 호출인지 여부 (기본값 false)
	
	//생성자(초기화)
	public Call(int id, int startFloor, int targetFloor, int requestTick) {
		this.id = id;	
		this.startFloor = startFloor;
		this.targetFloor = targetFloor;
		this.requestTick = requestTick;
		this.boardTick = -1;
		this.alightTick = -1;
		this.status = "UNOCCURRED";
		if (this.startFloor - this.targetFloor > 0)
			this.setDirection(-1);
		else
			this.setDirection(1);
		this.setAssignedElevatorId(-1);
	}
	
	// Getters, Setters 함수. 이클립스 기능으로 자동 생성.
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getStartFloor() {
		return startFloor;
	}
	public void setStartFloor(int startFloor) {
		this.startFloor = startFloor;
	}
	public int getTargetFloor() {
		return targetFloor;
	}
	public void setTargetFloor(int targetFloor) {
		this.targetFloor = targetFloor;
	}
	public int getRequestTick() {
		return requestTick;
	}
	public void setRequestTick(int requestTick) {
		this.requestTick = requestTick;
	}
	public int getBoardTick() {
		return boardTick;
	}
	public void setBoardTick(int boardTick) {
		this.boardTick = boardTick;
	}
	public int getAlightTick() {
		return alightTick;
	}
	public void setAlightTick(int alightTick) {
		this.alightTick = alightTick;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public int getDirection() {
		return direction;
	}
	public void setDirection(int direction) {
		this.direction = direction;
	}
	public int getAssignedElevatorId() {
		return assignedElevatorId;
	}
	public void setAssignedElevatorId(int assignedElevatorId) {
		this.assignedElevatorId = assignedElevatorId;
	}
	public boolean isUsedSlot() { // Getter
		return usedSlot;
	}
	public void setUsedSlot(boolean usedSlot) { // Setter
		this.usedSlot = usedSlot;
	}
}
