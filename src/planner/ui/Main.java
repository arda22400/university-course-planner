package planner.ui;

import edu.princeton.cs.algs4.Digraph;
import planner.algorithm.*;
import planner.bench.Benchmark;
import planner.io.CurriculumFile;
import planner.model.*;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Console menu. Contains no algorithms: it only reads input, calls the other classes and prints. */
public class Main {
    private static final String DEFAULT_FILE = "data/curriculum.txt";
    private static final String MENU = String.join(System.lineSeparator(),
        "", "=== University Course Planner ===",
        " 1 List courses            7 Generate valid course order (DFS and Kahn)",
        " 2 Add course              8 Check for circular prerequisites",
        " 3 Remove course           9 Show courses I am eligible to take",
        " 4 Add prerequisite       10 Show all dependencies",
        " 5 Remove prerequisite    11 Load file",
        " 6 Show prerequisites     12 Save file",
        "                          13 Run benchmark",
        " 0 Exit");

    private final Scanner in = new Scanner(System.in);
    private Curriculum curriculum = new Curriculum();

    public static void main(String[] args) { new Main().run(args.length > 0 ? args[0] : DEFAULT_FILE); }

    private void run(String file) {
        try { load(file); }
        catch (Exception e) { System.out.println("Starting empty. " + describe(e)); }
        while (true) {
            System.out.println(MENU);
            try {
                String choice = ask("Choice");
                if (choice.equals("0")) return;
                execute(choice);
            } catch (NoSuchElementException e) {
                return; // end of input
            } catch (Exception e) {
                System.out.println("Error: " + describe(e));
            }
        }
    }

    private void execute(String choice) throws Exception {
        switch (choice) {
            case "1": for (Course c : curriculum.allCourses()) System.out.println("  " + c); break;
            case "2": addCourse(); break;
            case "3": curriculum.removeCourse(ask("Course code")); System.out.println("Removed."); break;
            case "4": addPrerequisite(); break;
            case "5": curriculum.removePrerequisite(ask("Prerequisite (taken first)"), ask("Course (taken after)"));
                      System.out.println("Removed."); break;
            case "6": showPrerequisites(); break;
            case "7": showOrders(); break;
            case "8": showCycle(); break;
            case "9": showEligible(); break;
            case "10": showDependencies(); break;
            case "11": load(ask("File")); break;
            case "12": CurriculumFile.save(curriculum, Path.of(ask("File"))); System.out.println("Saved."); break;
            case "13": Benchmark.main(new String[0]); break;
            default: System.out.println("Please enter a number from the menu.");
        }
    }

    private void load(String file) throws IOException {
        curriculum = CurriculumFile.load(Path.of(file));
        System.out.println("Loaded " + curriculum.courseCount() + " courses and "
            + curriculum.prerequisiteCount() + " prerequisites from " + file);
    }

    private void addCourse() {
        String code = ask("Code"), name = ask("Name"), credits = ask("Credits");
        try {
            curriculum.addCourse(new Course(code, name, Integer.parseInt(credits)));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Credits must be a whole number.");
        }
        System.out.println("Added.");
    }

    private void addPrerequisite() {
        curriculum.addPrerequisite(ask("Prerequisite (taken first)"), ask("Course (taken after)"));
        System.out.println("Added.");
        if (!GraphChecks.findCycle(curriculum.toDigraph()).isEmpty()) {
            System.out.print("Warning: ");
            showCycle();
        }
    }

    private void showPrerequisites() {
        Course c = curriculum.course(ask("Course code"));
        List<String> list = curriculum.prerequisitesOf(c.code());
        System.out.println(c);
        if (list.isEmpty()) System.out.println("  no prerequisites");
        for (String p : list) System.out.println("  requires " + curriculum.course(p));
    }

    private void showOrders() {
        Digraph g = curriculum.toDigraph();
        if (!GraphChecks.findCycle(g).isEmpty()) { showCycle(); System.out.println("No valid order exists."); return; }
        for (TopologicalSorter s : new TopologicalSorter[] {new DfsSorter(), new KahnSorter()}) {
            System.out.println(System.lineSeparator() + s.name() + ":");
            try {
                int[] order = s.sort(g);
                if (!GraphChecks.isValidOrder(g, order)) { System.out.println("  INVALID ORDER - algorithm has a bug"); continue; }
                for (int i = 0; i < order.length; i++)
                    System.out.printf("  %3d. %s%n", i + 1, curriculum.course(curriculum.codeOf(order[i])));
            } catch (UnsupportedOperationException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    private void showCycle() {
        List<Integer> cycle = GraphChecks.findCycle(curriculum.toDigraph());
        if (cycle.isEmpty()) { System.out.println("No circular prerequisites."); return; }
        List<String> names = new ArrayList<>();
        for (int v : cycle) names.add(curriculum.codeOf(v));
        System.out.println("Circular prerequisites: " + String.join(" -> ", names));
    }

    private void showEligible() {
        String line = ask("Completed course codes, separated by spaces (empty = none)");
        List<String> completed = line.isEmpty() ? new ArrayList<>() : List.of(line.split("[,\\s]+"));
        List<Course> eligible = curriculum.eligibleCourses(completed);
        if (eligible.isEmpty()) System.out.println("  No eligible courses.");
        for (Course c : eligible) System.out.println("  " + c);
    }

    private void showDependencies() {
        Digraph g = curriculum.toDigraph();
        for (int v = 0; v < g.V(); v++) {
            List<String> next = new ArrayList<>();
            for (int w : g.adj(v)) next.add(curriculum.codeOf(w));
            System.out.printf("  %-8s -> %s%n", curriculum.codeOf(v), next.isEmpty() ? "(none)" : String.join(", ", next));
        }
    }

    private String ask(String label) {
        System.out.print(label + ": ");
        return in.nextLine().trim();
    }

    private static String describe(Exception e) {
        if (e instanceof NoSuchFileException) return "File not found: " + e.getMessage();
        if (e instanceof InvalidPathException) return "Invalid file name.";
        return e.getMessage();
    }
}
