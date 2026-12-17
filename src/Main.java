import java.util.Scanner;

public class Main {
    private static final int DELAY_MS = 300;

    public static void main(String[] args) throws InterruptedException {
        RaceConfig config = RaceConfig.askUser(new Scanner(System.in));
        RaceState state = new RaceState(config);
        RaceDisplay display = new RaceDisplay(config, state);
        display.showConfig();

        Thread[] threads = startCars(state);
        new Scheduler(state, display, DELAY_MS).run();
        joinAll(threads);

        RaceResults.show(state);
        System.out.println("All " + threads.length + " car threads have ended.");
    }

    static Thread[] startCars(RaceState state) {
        Car[] cars = state.getCars();
        Thread[] threads = new Thread[cars.length];
        for (int i = 0; i < cars.length; i++) {
            threads[i] = new Thread(cars[i], cars[i].name);
            threads[i].start();
        }
        return threads;
    }
    static void joinAll(Thread[] threads) throws InterruptedException {
        for (Thread t : threads) {
            t.join();
        }
    }
}
