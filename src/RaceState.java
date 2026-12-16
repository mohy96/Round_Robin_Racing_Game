import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class RaceState {
    private static final int NONE = -1;

    private final RaceConfig config;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition[] myTurn;
    private final Condition turnDone = lock.newCondition();
    private final Car[] cars;
    private int turn = NONE;
    private int cycle = 0;
    private boolean raceOver = false;
    private final List<Integer> finishOrder = new ArrayList<>();
    private final List<Turn> log = new ArrayList<>();
    private final Random random = new Random();

    RaceState(RaceConfig config) {
        this.config = config;
        int n = config.speeds.length;
        cars = new Car[n];
        myTurn = new Condition[n];
        for (int i = 0; i < n; i++) {
            cars[i] = new Car(i, config.names[i], config.speeds[i], this);
            myTurn[i] = lock.newCondition();
        }
    }

    Turn grantTurn(int id, int cycleNumber) throws InterruptedException {
        lock.lock();
        try {
            cycle = cycleNumber;
            turn = id;
            cars[id].status = CarStatus.RUNNING;
            myTurn[id].signal();
            while (turn != NONE) {
                turnDone.await();
            }
            return log.get(log.size() - 1);
        } finally {
            lock.unlock();
        }
    }

    boolean takeTurn(Car car) throws InterruptedException {
        lock.lock();
        try {
            while (turn != car.id && !raceOver) {
                myTurn[car.id].await();
            }
            if (raceOver) {
                return false;
            }

            int from = car.position;
            if (random.nextDouble() < config.breakdownChance) {
                car.status = CarStatus.BLOCKED;
            } else {
                car.move(config.quantum, config.finishLine);
            }
            log.add(new Turn(cycle, car.id, from, car.position, car.status));

            boolean finished = (car.status == CarStatus.FINISHED);
            if (finished) {
                finishOrder.add(car.id);
                raceOver = (finishOrder.size() == cars.length);
            }

            turn = NONE;
            turnDone.signal();
            return !finished;
        } finally {
            lock.unlock();
        }
    }

    void stopRace() {
        lock.lock();
        try {
            raceOver = true;
            for (Condition c : myTurn) {
                c.signal();
            }
        } finally {
            lock.unlock();
        }
    }

    boolean isRaceOver() {
        lock.lock();
        try { return raceOver; } finally { lock.unlock(); }
    }

    int positionOf(int id) {
        lock.lock();
        try { return cars[id].position; } finally { lock.unlock(); }
    }

    CarStatus statusOf(int id) {
        lock.lock();
        try { return cars[id].status; } finally { lock.unlock(); }
    }

    List<Integer> getFinishOrder() {
        lock.lock();
        try { return new ArrayList<>(finishOrder); } finally { lock.unlock(); }
    }

    List<Turn> getLog() {
        lock.lock();
        try { return new ArrayList<>(log); } finally { lock.unlock(); }
    }

    Car[] getCars() {
        return cars;
    }
}
