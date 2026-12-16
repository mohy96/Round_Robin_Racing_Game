public class Scheduler {
    private final RaceState state;
    private final RaceDisplay display;
    private final int delayMs;

    Scheduler(RaceState state, RaceDisplay display, int delayMs) {
        this.state = state;
        this.display = display;
        this.delayMs = delayMs;
    }

    void run() throws InterruptedException {
        int cycle = 1;
        try {
            while (!state.isRaceOver()) {
                if (display != null) display.showCycle(cycle);

                for (Car car : state.getCars()) {
                    if (state.statusOf(car.id) == CarStatus.FINISHED) {
                        if (display != null) display.showSkipped(car);
                        continue;
                    }
                    Turn turn = state.grantTurn(car.id, cycle);
                    if (display != null) display.showTurn(turn);
                    Thread.sleep(delayMs);
                }

                if (display != null) display.showTrack();
                cycle++;
            }
        } finally {
            state.stopRace();
        }
    }
}
