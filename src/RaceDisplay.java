/** Prints the race while it is running. */
public class RaceDisplay {
    private static final int WIDTH = 40;
    private final RaceConfig config;
    private final RaceState state;
    private boolean winnerShown = false;

    RaceDisplay(RaceConfig config, RaceState state) {
        this.config = config;
        this.state = state;
    }

    void showConfig() {
        System.out.println("\n===== ROUND-ROBIN RACE =====");
        System.out.println("Finish line : " + config.finishLine + " units");
        System.out.println("Quantum     : " + config.quantum + " steps per turn");
        System.out.println("Breakdowns  : " + Math.round(config.breakdownChance * 100) + "%");
        for (Car car : state.getCars()) {
            System.out.println(car.name + "       : speed " + car.speed
                    + " units/step, position " + state.positionOf(car.id));
        }
    }

    void showCycle(int cycle) {
        System.out.println("\n--- Cycle " + cycle + " ---");
    }

    void showTurn(Turn t) {
        String name = config.names[t.carId];
        if (t.statusAfter == CarStatus.BLOCKED) {
            System.out.println("Turn: " + name + "  broke down, loses this turn");
        } else {
            System.out.println("Turn: " + name + "  " + t.from + " -> " + t.to);
        }
        if (t.statusAfter == CarStatus.FINISHED && !winnerShown) {
            winnerShown = true;
            System.out.println("*** " + name + " WINS THE RACE! ***");
        }
    }

    void showSkipped(Car car) {
        System.out.println("Skip: " + car.name + "  already finished");
    }

    void showTrack() {
        for (Car car : state.getCars()) {
            int pos = state.positionOf(car.id);
            int filled = Math.min(WIDTH, pos * WIDTH / config.finishLine);
            StringBuilder bar = new StringBuilder();
            for (int i = 0; i < WIDTH; i++) {
                bar.append(i < filled ? '=' : '.');
            }
            System.out.printf("%s |%s| %3d %s%n", car.name, bar, pos, state.statusOf(car.id));
        }
    }
}
