package strategy;

import model.Call;
import model.Elevator;

public class LookStrategy implements DispatchStrategy{

	@Override
	public void assignCalls(Elevator[] elevators, Call[] calls) {
		for (int i = 0; i < calls.length; i++) {
			if (calls[i] != null 
	                && calls[i].getStatus().equals("WAITING") 
	                && calls[i].getAssignedElevatorId() == -1) {
				
				Elevator best = null;
				int bestCost = NOT_AVAILABLE;
				for (int j = 0; j < elevators.length; j++) {
					int cost = calcCost(elevators[j], calls[i]);
					if (cost < bestCost) {
						bestCost = cost;
						best = elevators[j];
					}
				}
				if (best != null) { // [AI]
	                calls[i].setAssignedElevatorId(best.getId());
	            }
			}
		}
	}

	@Override
	public int calcCost(Elevator elevator, Call call) {
		int cur = elevator.getCurrentFloor();
		int start = call.getStartFloor();

		if (elevator.getDirection() == 0) {
			return Elevator.getDistance(cur, start);
		}
		if (elevator.getDirection() == 1 && call.getDirection() == 1 && cur <= start) {
			return Elevator.getDistance(cur, start);
		}
		if (elevator.getDirection() == -1 && call.getDirection() == -1 && cur >= start) {
			return Elevator.getDistance(cur, start);
		}
		
		return NOT_AVAILABLE; // 이번 틱에는 배정 불가
	}

	@Override
	public void decideDirection(Elevator[] elevators, Call[] calls) {
		for (int i = 0; i < elevators.length; i++) {
			Integer targetFloor = findTargetFloor(elevators[i], calls);
			
			// 안에 탄 승객도, 배정받은 대기 호출도 없으면 정지, 다음 엘레베이터 보러 continue
			if (targetFloor == null) {
				elevators[i].setDirection(0); 
				continue;
			}
			
			// 멈춰 있던 상태라면 목표 층 방향으로 출발
			if (elevators[i].getDirection() == 0) {
				if (elevators[i].getCurrentFloor() < targetFloor) {
					elevators[i].setDirection(1);
				}
				else if (elevators[i].getCurrentFloor() > targetFloor) {
					elevators[i].setDirection(-1);
				}
			}
			
			// 올라가는 중이었는데, 더 이상 윗층에 볼 일이 없으면 하강으로 방향 전환
			else if (elevators[i].getDirection() == 1
					&& hasTarget(elevators[i], calls, 1) == false) {
				elevators[i].setDirection(-1);
			}
			
			// 내려가는 중이었는데, 더 이상 아랫층에 볼 일이 없으면 상승으로 방향 전환
			else if (elevators[i].getDirection() == -1
					&& hasTarget(elevators[i], calls, -1) == false) {
				elevators[i].setDirection(1);
			}
		}
	}
	
	// 이 호기가 처리해야 할 목표 층이 하나라도 있는지 확인 (없으면 null 리턴(Integer 선언이라 가능))
	private Integer findTargetFloor(Elevator elevator, Call[] calls) {
		// 1순위: 엘리베이터 안에 타고 있는 승객의 목적층
		Call[] passengers = elevator.getPassengers();
		for (int i = 0; i < passengers.length; i++) {
			if (passengers[i] != null) {
				return passengers[i].getTargetFloor();
			}
		}
		
		// 2순위: 이 호기에 배정되어 기다리고 있는 호출의 출발층
		if (calls != null) {
			for (int i = 0; i < calls.length; i++) {
				if (calls[i] != null 
						&& calls[i].getStatus().equals("WAITING") 
						&& calls[i].getAssignedElevatorId() == elevator.getId()) {
					return calls[i].getStartFloor();
				}
			}
		}	
		return null;
	}
	
	private boolean hasTarget(Elevator elevator, Call[] calls, int direction) {
		// 엘리베이터 안에 타고 있는 승객의 목적층 확인
		Call[] passengers = elevator.getPassengers();
		for (int i = 0; i < passengers.length; i++) {
			if (passengers[i] != null) {
				if (direction == 1 && passengers[i].getTargetFloor() > elevator.getCurrentFloor())
					return true;
				else if (direction == -1 && passengers[i].getTargetFloor() < elevator.getCurrentFloor())
					return true;
			}
		}
		
		// 이 호기에 배정되어 기다리고 있는 호출의 출발층 확인
		if (calls != null) {
			for (int i = 0; i < calls.length; i++) {
				if (calls[i] != null && calls[i].getStatus().equals("WAITING")
						&& calls[i].getAssignedElevatorId() == elevator.getId()) {
					
					if (direction == 1 && calls[i].getStartFloor() > elevator.getCurrentFloor())
						return true;
					else if (direction == -1 && calls[i].getStartFloor() < elevator.getCurrentFloor())
						return true;
				}
			}
		}
		return false;
	}
}
