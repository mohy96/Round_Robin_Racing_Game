# Round-Robin Racing Game

CSE233 Operating Systems project, Alamein International University.

Each car is a thread. The main thread is a Round-Robin scheduler that gives each car one time quantum at a time.

## Requirements

- Java JDK 8 or newer
- No other libraries

Check your version with `javac -version`.

## Compile

Run from the project folder (the one with this README).

Windows (Command Prompt), macOS and Linux:

```
javac -d out src/Car.java src/CarStatus.java src/Main.java src/RaceConfig.java src/RaceDisplay.java src/RaceResults.java src/RaceState.java src/RaceTests.java src/Scheduler.java src/Turn.java
```

## Run the race

```
java -cp out Main
```

## Run the tests

```
java -cp out RaceTests
```

## Input

Press Enter at any question to keep the default.

| Question | Allowed | Default |
|---|---|---|
| Number of cars | 3 to 10 | 3 |
| Finish line (units) | 10 to 1000 | 100 |
| Time quantum (steps per turn) | 1 to 100 | 2 |
| Speed of each car (units per step) | 1 to 50 | 5, 7, 4, ... |
| Breakdown chance in % (bonus) | 0 to 50 | 0 (off) |

The quantum is measured in **simulation steps**. A car moves `speed x quantum` units per turn and stops early if it reaches the finish line.

The race continues until every car has finished.

## Files

| File | Purpose | Member |
|---|---|---|
| `RaceState.java` | Shared data, lock and conditions | Mohy Moustafa |
| `Scheduler.java` | Round-Robin loop | Yamen Ahmed Fathy |
| `Car.java`, `CarStatus.java` | Car thread, movement and status | Mohamed Hossam Eldin |
| `Main.java`, `RaceConfig.java` | Input, starting and joining threads | Habiba Ahmed Radwan |
| `RaceDisplay.java` | Configuration, turns and track | Sagda Mahmoud Mohamed |
| `RaceResults.java`, `Turn.java` | Final results and turn log | Saja Ayman Ossman |
| `RaceTests.java` | Required tests, one per member | All |

The `evidence` folder holds saved output from real runs.
