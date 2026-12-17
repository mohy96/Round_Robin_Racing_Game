import java.util.List;

/** Prints the final results. */
public class RaceResults {
    static void show(RaceState state) {
        List<Integer> order = state.getFinishOrder();
        Car[] cars = state.getCars();
        System.out.println("\n===== FINAL RESULTS =====");
        System.out.println("Winner: " + cars[order.get(0)].name);
        for (int i = 0; i < order.size(); i++) {
            int id = order.get(i);
            System.out.println((i + 1) + ". " + cars[id].name
                    + "  final position " + state.positionOf(id)
                    + ", turns used " + countTurns(state, id));
        }
    }

    static int countTurns(RaceState state, int id) {
        int count = 0;
        for (Turn t : state.getLog()) {
            if (t.carId == id) count++;
        }
        return count;
    }
}
