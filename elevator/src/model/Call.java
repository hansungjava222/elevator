package model;

public class Call {
	Call() {
		
	}
	
	private int id; // 호출 id
	private int startFloor; // 탑승층
	private int targetFloor; // 하차층
	private int requestTick; // 호출할 때의 Tick. 최종 점수 계산용.
	private int boardTick; // 탑승할 때의 Tick. 최종 점수 계산용.
	private int alightTick; // 하차할 때의 Tick.
	private String status; // 미발생(UNOCCURRED), 대기(WAITING), 탑승(BOARDED), 완료(COMPLETED)
}
