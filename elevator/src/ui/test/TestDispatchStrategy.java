package ui.test;

import model.Call;
import model.Elevator;
import strategy.DispatchStrategy;

// 화면 및 엔진 연결 확인 전용. 실제 배차 알고리즘이 아님.
public class TestDispatchStrategy implements DispatchStrategy {
    private Call[] calls;

    @Override
    public void assignCalls(Elevator[] elevators, Call[] calls) {
        this.calls = calls;
    }

    @Override
    public void decideDirection(Elevator[] elevators, Call[] calls) {
        boolean[] assigned = new boolean[calls.length];
        for (Elevator elevator : elevators) {
            int floor = elevator.getCurrentFloor();
            int target = floor;
            boolean hasPassenger = false;
            // 탑승객이 있으면 먼저 목적층으로 이동
            for (Call passenger : elevator.getPassengers()) {
                if (passenger != null) {
                    target = passenger.getTargetFloor();
                    hasPassenger = true;
                    break;
                }
            }
            // 빈 엘리베이터는 아직 배정하지 않은 가까운 호출로 이동
            if (!hasPassenger) {
                int index = -1;
                int distance = Integer.MAX_VALUE;
                for (int i = 0; i < calls.length; i++) {
                    Call call = calls[i];
                    if (assigned[i] || !"WAITING".equals(call.getStatus())) continue;
                    int d = Math.abs(floorIndex(floor) - floorIndex(call.getStartFloor()));
                    if (d < distance) {
                        index = i;
                        distance = d;
                    }
                }
                if (index != -1) {
                    assigned[index] = true;
                    target = calls[index].getStartFloor();
                }
            }
            elevator.setDirection(Integer.compare(target, floor));
        }
    }

    private int floorIndex(int floor) {
        return floor > 0 ? floor - 1 : floor;
    }

	@Override
	public int calcCost(Elevator elevator, Call call) {
		// TODO Auto-generated method stub
		return 0;
	}
}
