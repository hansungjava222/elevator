package strategy;

import model.Call;
import model.Elevator;

public class ScanStrategy implements DispatchStrategy {

    // 현재 건물 전체에 대기 중인("WAITING") 호출이 하나라도 있는지 기록
    private boolean hasWaitingCalls;

    // 대기 중인("WAITING") 호출을 주행 중인 엘리베이터의 이동 경로에 우선 배정하고,
    // 남은 호출은 가장 가까운 정지 상태 엘리베이터와 매칭해 출발 방향을 설정한다.
    @Override
    public void assignCalls(Elevator[] elevators, Call[] calls) {
        this.hasWaitingCalls = false;
        boolean[] handled = new boolean[calls.length];

        // 1순위: 이미 움직이는 호기의 '가는 길목'에 있는 호출은 먼저 배정 완료 처리
        for (int i = 0; i < calls.length; i++) {
            if (calls[i] == null || !calls[i].getStatus().equals("WAITING")) {
                handled[i] = true;
                continue;
            }
            this.hasWaitingCalls = true;

            for (int j = 0; j < elevators.length; j++) {
                if (isOnPath(elevators[j], calls[i])) {
                    handled[i] = true;
                    break;
                }
            }
        }

        // 2순위: 남은 호출들과 정지(0) 호기 중 인덱스 순서와 무관하게 가장 가까운 쌍부터 매칭
        while (true) {
            Elevator bestElev = null;
            Call bestCall = null;
            int bestIdx = -1;
            int minDist = 999;

            for (int i = 0; i < calls.length; i++) {
                if (handled[i]) continue;

                // 이전 루프에서 방금 깨운 호기가 이 호출도 가는 길에 태울 수 있다면 패스
                boolean alreadyCovered = false;
                for (int j = 0; j < elevators.length; j++) {
                    if (isOnPath(elevators[j], calls[i])) {
                        handled[i] = true;
                        alreadyCovered = true;
                        break;
                    }
                }
                if (alreadyCovered) continue;

                for (int j = 0; j < elevators.length; j++) {
                    if (elevators[j].getDirection() == 0) {
                        int dist = Math.abs(elevators[j].getCurrentFloor() - calls[i].getStartFloor());
                        if (dist < minDist) {
                            minDist = dist;
                            bestElev = elevators[j];
                            bestCall = calls[i];
                            bestIdx = i;
                        }
                    }
                }
            }

            // 더 이상 짝지을 정지 호기나 남은 대기 호출이 없으면 종료
            if (bestElev == null) {
                break;
            }

            // 가장 가까운 1쌍 확정 후 출발 방향 설정
            if (bestCall.getStartFloor() > bestElev.getCurrentFloor()) {
                bestElev.setDirection(1);
            } else if (bestCall.getStartFloor() < bestElev.getCurrentFloor()) {
                bestElev.setDirection(-1);
            } else {
                bestElev.setDirection(bestCall.getTargetFloor() > bestCall.getStartFloor() ? 1 : -1);
            }
            handled[bestIdx] = true;
        }
    }

    // 탑승객과 대기 호출이 모두 없으면 엘리베이터를 정지시키고,
    // 건물 양 끝층에 도달했을 때만 진행 방향을 반전시키며 그 외에는 기존 방향을 유지한다.
    @Override
    public void decideDirection(Elevator[] elevators) {
        for (int i = 0; i < elevators.length; i++) {
            Elevator e = elevators[i];

            // 1. 대기 호출도 없고 내부 탑승객도 0명이면 빈 차로 헛돌지 않도록 정지
            if (!this.hasWaitingCalls && !hasPassengers(e)) {
                e.setDirection(0);
            }
            // 2. 건물 양 끝층(최고층/최저층)에 도달했으면 방향 반전 (SCAN 핵심)
            else if (isAtEndFloor(e)) {
                e.setDirection(-e.getDirection());
            }
            // 3. 그 외 중간 층에서는 기존 진행 방향 그대로 직진 유지
        }
    }

    // 호기 e가 현재 진행 방향 그대로 가는 길목에 call을 태울 수 있는지 판별
    private boolean isOnPath(Elevator e, Call c) {
        return (c.getTargetFloor() > c.getStartFloor()
                && e.getDirection() == 1
                && e.getCurrentFloor() <= c.getStartFloor())
            || (c.getTargetFloor() < c.getStartFloor()
                && e.getDirection() == -1
                && e.getCurrentFloor() >= c.getStartFloor());
    }

    // 엘리베이터가 진행 방향 기준 건물 양 끝층에 도달했는지 판별
    private boolean isAtEndFloor(Elevator e) {
        return (e.getDirection() == 1 && e.getCurrentFloor() >= Elevator.MAX_FLOOR)
            || (e.getDirection() == -1 && e.getCurrentFloor() <= Elevator.MIN_FLOOR);
    }

    // 엘리베이터 내부에 탑승 중인 승객이 1명이라도 있는지 확인
    private boolean hasPassengers(Elevator e) {
        Call[] passengers = e.getPassengers();
        for (int i = 0; i < passengers.length; i++) {
            if (passengers[i] != null) {
                return true;
            }
        }
        return false;
    }
}