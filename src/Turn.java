/** A record of one turn, used for the turn log. */
public class Turn {
    final int cycle;
    final int carId;
    final int from;
    final int to;
    final CarStatus statusAfter;

    Turn(int cycle, int carId, int from, int to, CarStatus statusAfter) {
        this.cycle = cycle;
        this.carId = carId;
        this.from = from;
        this.to = to;
        this.statusAfter = statusAfter;
    }
}
