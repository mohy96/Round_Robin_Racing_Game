import java.util.Scanner;

public class RaceConfig {
    static final int MIN_CARS = 3;
    static final int MAX_CARS = 10;
    static final int[] DEFAULT_SPEEDS = {5, 7, 4, 6, 3, 8, 5, 4, 6, 7};

    final int finishLine;
    final int quantum;
    final int[] speeds;
    final String[] names;
    final double breakdownChance;

    RaceConfig(int finishLine, int quantum, int[] speeds, double breakdownChance) {
        this.finishLine = finishLine;
        this.quantum = quantum;
        this.speeds = speeds;
        this.breakdownChance = breakdownChance;
        names = new String[speeds.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = "Car " + (char) ('A' + i);
        }
    }

    static RaceConfig askUser(Scanner in) {
        int n = askInt(in, "Number of cars", MIN_CARS, MAX_CARS, 3);
        int finish = askInt(in, "Finish line (units)", 10, 1000, 100);
        int quantum = askInt(in, "Time quantum (steps per turn)", 1, 100, 2);
        int[] speeds = new int[n];
        for (int i = 0; i < n; i++) {
            speeds[i] = askInt(in, "Speed of Car " + (char) ('A' + i) + " (units per step)",
                    1, 50, DEFAULT_SPEEDS[i]);
        }
        int chance = askInt(in, "Breakdown chance in % (0 = off)", 0, 50, 0);
        return new RaceConfig(finish, quantum, speeds, chance / 100.0);
    }

    private static int askInt(Scanner in, String question, int min, int max, int def) {
        while (true) {
            System.out.print(question + " [" + min + "-" + max + ", default " + def + "]: ");
            String line = in.hasNextLine() ? in.nextLine().trim() : "";
            if (line.isEmpty()) return def;
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException e) {

            }
            System.out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }
}
