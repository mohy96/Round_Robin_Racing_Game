/** A car's race status, separate from Java's Thread.State. */
public enum CarStatus {
    WAITING,   // Ready for the scheduler to grant a turn.
    RUNNING,   // Selected to use the current quantum.
    BLOCKED,   // A breakdown cost this turn. The next cycle can select the car again.
    FINISHED   // Reached or crossed the line. The scheduler skips this car.
}
