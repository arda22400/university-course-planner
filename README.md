# University Course Planner

Data Structures individual term project, Project 4. A console application that stores courses and
prerequisites as a directed graph, finds a valid course order, detects circular prerequisites and
lists the courses a student can take next.

- Student: ibrahim arda akyel 
- Repository: https://github.com/arda22400/university-course-planner

## Install and run

Requires JDK 11 or newer. `algs4.jar` is in the project root.

IntelliJ: open the folder and run one of these classes (working directory = project root):

| Class | Purpose |
|---|---|
| `planner.ui.Main` | application |
| `planner.test.PlannerTests` | tests |
| `planner.bench.Benchmark` | timing, writes `results/benchmark.csv` |

Terminal on macOS / Linux (on Windows use `;` instead of `:`):

    javac -encoding UTF-8 -cp algs4.jar -d build $(find src/planner -name "*.java")
    java -cp build:algs4.jar planner.ui.Main
    java -cp build:algs4.jar planner.test.PlannerTests
    java -cp build:algs4.jar planner.bench.Benchmark

Generate a dataset:

    java -cp build:algs4.jar planner.tools.CurriculumGenerator 30 50 7 data/simulated_30_50.txt

## Structure

| Package | Content |
|---|---|
| `planner.model` | `Course`, `Curriculum` |
| `planner.algorithm` | `KahnSorter`, `DfsSorter`, order and cycle checks |
| `planner.io` | reading and writing data files |
| `planner.tools` | generator for simulated data |
| `planner.bench` | timing of both algorithms |
| `planner.test` | tests |
| `planner.ui` | console menu |

## Data

- `data/curriculum.txt`: 28 courses, 45 prerequisites, invented for illustration
- `data/simulated_30_50.txt`: 30 courses, 50 prerequisites, made by the generator with seed 7
- `data/curriculum_with_cycle.txt`: small file with a circular prerequisite

## Library code and own code

- algs4 library (Sedgewick and Wayne, https://algs4.cs.princeton.edu/code/): `Digraph`, `Topological`,
  `DirectedCycle`, `DepthFirstOrder` (through `Topological`), `SeparateChainingHashST` (the "HashST"
  of the brief), `SET`, `Queue`.
- Core algorithm written from scratch, not called from algs4: Kahn's algorithm in `KahnSorter`.
- AI support: Claude was used for support in developing the code, including `KahnSorter`.
