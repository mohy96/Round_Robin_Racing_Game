import java.util.List;

/** The six required tests, plus one for the bonus. Run with: java -cp out RaceTests */
public class RaceTests {
    private static final int[] SPEEDS = {5, 7, 4};
    private static int failed = 0;

    public static void main(String[] args) throws InterruptedException {
        normalRace();
        differentQuantum();
        carFinishesEarly();
        simultaneousAccess();
        raceTermination();
        threadCleanup();
        breakdowns();
        System.out.println(failed == 0 ? "\nALL TESTS PASSED" : "\n" + failed + " CHECK(S) FAILED");
        if (failed > 0) System.exit(1);
    }

    // 1. Turns follow the order A, B, C, A, B, C, ...
    static void normalRace() throws InterruptedException {
        System.out.println("\n1. Normal race");
        RaceState s = race(new RaceConfig(100, 2, SPEEDS, 0));
        StringBuilder order = new StringBuilder();
        for (Turn t : s.getLog().subList(0, 9)) order.append((char) ('A' + t.carId));
        System.out.println("   First 9 turns: " + order);
        check("turns follow the cyclic order", order.toString().equals("ABCABCABC"));
        check("finishing order is B, A, C", s.getFinishOrder().toString().equals("[1, 0, 2]"));
    }

    // 2. Progress per turn = speed x quantum
    static void differentQuantum() throws InterruptedException {
        System.out.println("\n2. Different time quantum");
        for (int q : new int[] {1, 2, 5}) {
            List<Turn> log = race(new RaceConfig(100, q, SPEEDS, 0)).getLog();
            int moved = log.get(0).to - log.get(0).from;
            System.out.println("   Quantum " + q + ": Car A moves " + moved
                    + " units per turn, " + log.size() + " turns in the race");
            check("progress is 5 x " + q, moved == 5 * q);
        }
    }

    // 3. No car has a turn after it finishes
    static void carFinishesEarly() throws InterruptedException {
        System.out.println("\n3. Car finishes early");
        RaceState s = race(new RaceConfig(100, 2, SPEEDS, 0));
        boolean[] done = new boolean[3];
        boolean ok = true;
        for (Turn t : s.getLog()) {
            if (done[t.carId]) ok = false;
            if (t.statusAfter == CarStatus.FINISHED) {
                done[t.carId] = true;
                System.out.println("   Car " + (char) ('A' + t.carId) + " finished in cycle " + t.cycle);
            }
        }
        check("finished cars get no more turns", ok);
    }

    // 4. Positions stay correct, and a car cannot move without a turn
    static void simultaneousAccess() throws InterruptedException {
        System.out.println("\n4. Simultaneous access");
        boolean ok = true;
        for (int r = 0; r < 200; r++) {
            RaceConfig c = new RaceConfig(500, 2, RaceConfig.DEFAULT_SPEEDS, 0);
            RaceState s = race(c);
            int[] pos = new int[10];
            for (Turn t : s.getLog()) {
                if (t.from != pos[t.carId]) ok = false;     // a lost or extra update
                pos[t.carId] = t.to;
            }
            for (int i = 0; i < 10; i++) {
                if (pos[i] != s.positionOf(i)) ok = false;
            }
            if (s.getFinishOrder().size() != 10) ok = false;
        }
        check("no lost updates in 200 races with 10 cars", ok);

        RaceState s = new RaceState(new RaceConfig(100, 2, SPEEDS, 0));
        Thread[] threads = Main.startCars(s);
        Thread.sleep(200);
        boolean still = true;
        boolean asleep = true;
        for (int i = 0; i < 3; i++) {
            if (s.positionOf(i) != 0) still = false;
            if (threads[i].getState() != Thread.State.WAITING) asleep = false;
        }
        check("no car moves before it gets a turn", still);
        check("waiting cars are asleep (no busy waiting)", asleep);
        s.stopRace();
        Main.joinAll(threads);
    }

    // 5. Scheduling stops when all cars finish, or when the race is stopped
    static void raceTermination() throws InterruptedException {
        System.out.println("\n5. Race termination");
        RaceState s = race(new RaceConfig(100, 2, SPEEDS, 0));
        List<Turn> log = s.getLog();
        System.out.println("   Last turn: cycle " + log.get(log.size() - 1).cycle
                + ", total turns " + log.size());
        check("race is over and all cars finished", s.isRaceOver() && s.getFinishOrder().size() == 3);
        check("total turns are 10 + 8 + 13 = 31", log.size() == 31);

        RaceState s2 = new RaceState(new RaceConfig(1000, 1, SPEEDS, 0));
        Thread[] threads = Main.startCars(s2);
        Thread scheduler = new Thread(() -> {
            try {
                new Scheduler(s2, null, 10).run();
            } catch (InterruptedException e) {
                // expected: the race was stopped
            }
        });
        scheduler.start();
        Thread.sleep(200);
        scheduler.interrupt();                              // stop in the middle
        scheduler.join(2000);
        for (Thread t : threads) t.join(2000);
        check("stopping mid-race ends every thread",
                !scheduler.isAlive() && allEnded(threads) && s2.getFinishOrder().isEmpty());
    }

    // 6. Every thread has ended after join
    static void threadCleanup() throws InterruptedException {
        System.out.println("\n6. Thread cleanup");
        RaceState s = new RaceState(new RaceConfig(100, 2, SPEEDS, 0));
        Thread[] threads = Main.startCars(s);
        new Scheduler(s, null, 0).run();
        Main.joinAll(threads);
        for (Thread t : threads) System.out.println("   " + t.getName() + ": " + t.getState());
        check("all car threads are terminated", allEnded(threads));
    }

    // Bonus: a blocked car does not move, and the race still ends
    static void breakdowns() throws InterruptedException {
        System.out.println("\nBonus. Random breakdowns");
        RaceState s = race(new RaceConfig(1000, 1, SPEEDS, 0.5));
        int blocked = 0;
        boolean ok = true;
        for (Turn t : s.getLog()) {
            if (t.statusAfter == CarStatus.BLOCKED) {
                blocked++;
                if (t.from != t.to) ok = false;
            }
        }
        System.out.println("   Breakdowns: " + blocked);
        check("blocked cars do not move", ok && blocked > 0);
        check("all cars still finish", s.getFinishOrder().size() == 3);
    }

    // ----- helpers -----

    static RaceState race(RaceConfig config) throws InterruptedException {
        RaceState s = new RaceState(config);
        Thread[] threads = Main.startCars(s);
        new Scheduler(s, null, 0).run();
        Main.joinAll(threads);
        return s;
    }

    static boolean allEnded(Thread[] threads) {
        for (Thread t : threads) if (t.isAlive()) return false;
        return true;
    }

    static void check(String what, boolean ok) {
        System.out.println("   [" + (ok ? "PASS" : "FAIL") + "] " + what);
        if (!ok) failed++;
    }
}
