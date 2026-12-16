/** Round-Robin scheduler. It runs in the main thread. */
public class Scheduler {
    private final RaceState state;
    private final RaceDisplay display;   // null = no output (used by the tests)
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
                        continue;                       // finished cars get no turn
                    }
                    Turn turn = state.grantTurn(car.id, cycle);
                    if (display != null) display.showTurn(turn);
                    Thread.sleep(delayMs);              // the lock is not held here
                }

                if (display != null) display.showTrack();
                cycle++;
            }
        } finally {
            state.stopRace();                           // no car is left waiting
        }
    }
}
