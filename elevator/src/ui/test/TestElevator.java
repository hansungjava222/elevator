package ui.test;

import model.Elevator;

// 테스트 모드에서만 0층을 건너뛴다. 팀원의 Elevator.java는 수정하지 않음.
public class TestElevator extends Elevator {
    public TestElevator(int id) {
        super(id);
    }

    @Override
    public void move() {
        super.move();
        if (getCurrentFloor() == 0) {
            setCurrentFloor(getDirection());
        }
    }
}
