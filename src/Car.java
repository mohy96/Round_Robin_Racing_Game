/** A racing car. Main starts one thread for each Car object. */
public class Car implements Runnable {
    final int id;
    final String name;
    final int speed;  // Distance covered in one simulation step.
    private final RaceState state;

    // RaceState holds its lock when reading or updating these fields.
    int position = 0;
    CarStatus status = CarStatus.WAITING;

    Car(int id, String name, int speed, RaceState state) {
        this.id = id;
        this.name = name;
        this.speed = speed;
        this.state = state;
    }

    @Override
    public void run() {
        boolean interrupted = false;
        try {
            while (true) {
                try {
                    // takeTurn blocks until the scheduler selects this car or stops the race.
                    if (!state.takeTurn(this)) {
                        return;
                    }
                } catch (InterruptedException e) {
                    // A car cannot leave on its own. The scheduler still expects its turn.
                    // Retry the wait and restore the interrupt when the race releases us.
                    interrupted = true;
                }
            }
        } finally {
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** RaceState calls this with the lock held, once per granted turn without a breakdown. */
    void move(int quantum, int finishLine) {
        // Count whole steps so the last step may cross the line, just like a normal step.
        int remaining = finishLine - position;
        if (remaining > 0) {
            int stepsToFinish = (remaining + speed - 1) / speed;
            int stepsTaken = Math.min(quantum, stepsToFinish);
            position += stepsTaken * speed;
        }
        status = position >= finishLine ? CarStatus.FINISHED : CarStatus.WAITING;
    }
}
