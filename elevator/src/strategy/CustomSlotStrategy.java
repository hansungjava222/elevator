package strategy;

import model.Call;
import model.Elevator;

public class CustomSlotStrategy implements DispatchStrategy {
	
	private static final int MAX_SLOTS = 2; // 추가 픽업 최대 허용 슬롯
	private boolean isExtraPickup; // 추가 픽업이냐??
	
	@Override
	public void assignCalls(Elevator[] elevators, Call[] calls) {
		for (int i = 0; i < calls.length; i++) {
			if (calls[i] != null 
	                && calls[i].getStatus().equals("WAITING") 
	                && calls[i].getAssignedElevatorId() == -1) {
				
				Elevator best = null;
				int bestCost = NOT_AVAILABLE;
				boolean bestUsesSlot = false; // 최종 선택된 호기의 후진 여부만 저장 [AI]
				
				for (int j = 0; j < elevators.length; j++) {
					int cost = calcCost(elevators[j], calls[i]);
					if (cost < bestCost) {
						bestCost = cost;
						best = elevators[j];
						bestUsesSlot = isExtraPickup;
					}
				}
				if (best != null) { // [AI]
	                calls[i].setAssignedElevatorId(best.getId());
	                
	                // 후진해서 추가로 배정된 호출이면 슬롯 1개 할당
	                if (bestUsesSlot == true) {
	                	best.allocateSlot();
	                	calls[i].setUsedSlot(true);
	                }
	            }
			}
		}
	}

	private int calcCost(Elevator elevator, Call call) {
		isExtraPickup = false;
		
		int cur = elevator.getCurrentFloor();
		int start = call.getStartFloor();
		int distance = Elevator.getDistance(cur, start);
		
		/*
		if (distance <= 1
				&& elevator.getDirection() != 0
				&& elevator.getDirection() == call.getDirection()) {
			return distance;
		}
		*/
		
		if (elevator.getDirection() == 0) {
			return distance;
		}
		if (elevator.getDirection() == 1 && call.getDirection() == 1 && cur <= start) {
			return distance;
		}
		if (elevator.getDirection() == -1 && call.getDirection() == -1 && cur >= start) {
			return distance;
		}
		
		// 일반 진행 방향엔 없지만, 바로 1층 뒤쪽 호출이고 슬롯 여유가 있으면 배정 허용: CustomSlot 알고리즘의 핵심!!
		if (distance <= 1
				&& elevator.getDirection() == call.getDirection()
				&& elevator.getSlot() < MAX_SLOTS) {
			if (elevator.getDirection() == 1 && cur > start) {
				isExtraPickup = true;
				return distance;
			}
			else if (elevator.getDirection() == -1 && cur < start) {
				isExtraPickup = true;
				return distance;
			}
		}
		
		return NOT_AVAILABLE; // 이번 틱에는 배정 불가(안 함)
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
			
			/*
			// 올라가는 중인데 바로 1층 아래(cur - 1)에 내 대기 호출이 있으면 잠깐 후진
			if (elevators[i].getDirection() == 1
					&& hasWaitingCall(elevators[i], calls, elevators[i].getCurrentFloor() - 1)) {
				elevators[i].setDirection(-1);
			}
			// 내려가는 중인데 바로 1층 위(cur + 1)에 내 대기 호출이 있으면 잠깐 후진
			else if (elevators[i].getDirection() == -1
					&& hasWaitingCall(elevators[i], calls, elevators[i].getCurrentFloor() + 1)) {
				elevators[i].setDirection(1);
			}
			*/
			// -> 0층이 없는데 그 점을 고려하지 않고 계산하는 문제 해결 [AI 도움]
			// 올라가는 중인데 바로 1층 아래에 내 대기 호출이 있으면 잠깐 후진: CustomSlot 알고리즘의 핵심!!
			if (elevators[i].getDirection() == 1
					&& hasWaitingCall(elevators[i], calls, floorBehind(elevators[i].getCurrentFloor(), 1))) {
				elevators[i].setDirection(-1);
			}
			// 내려가는 중인데 바로 1층 위에 내 대기 호출이 있으면 잠깐 후진
			else if (elevators[i].getDirection() == -1
					&& hasWaitingCall(elevators[i], calls, floorBehind(elevators[i].getCurrentFloor(), -1))) {
				elevators[i].setDirection(1);
			}
			
			// 멈춰 있던 상태라면 목표 층 방향으로 출발
			else if (elevators[i].getDirection() == 0) {
				if (elevators[i].getCurrentFloor() < targetFloor) {
					elevators[i].setDirection(1);
				}
				else if (elevators[i].getCurrentFloor() > targetFloor) {
					elevators[i].setDirection(-1);
				}
			}
			
			// 올라가는 중이었는데, 더 이상 윗층에 볼 일이 없으면 하강으로 방향 전환(LOOK 기반)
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
	
	// 진행 방향의 바로 1층 뒤 층수 계산 (0층 없음 반영)
	private int floorBehind(int cur, int direction) {
		int behind = cur - direction; // 상승(1)이면 cur - 1, 하강(-1)이면 cur + 1
		if (behind == 0) {
			behind -= direction; // 0층이면 한 칸 더 건너뜀 (-1층 또는 1층)
		}
		return behind;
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
				if (calls[i] != null 
						&& calls[i].getStatus().equals("WAITING")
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
	
	private boolean hasWaitingCall(Elevator elevator, Call[] calls, int floor) { // [AI]
		if (calls == null) return false;
		for (int i = 0; i < calls.length; i++) {
			if (calls[i] != null
					&& calls[i].getStatus().equals("WAITING")
					&& calls[i].getAssignedElevatorId() == elevator.getId()
					&& calls[i].getStartFloor() == floor) {
				return true;
			}
		}
		return false;
	}
}
