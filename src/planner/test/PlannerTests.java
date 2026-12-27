package planner.test;

import edu.princeton.cs.algs4.Digraph;
import planner.algorithm.*;
import planner.io.CurriculumFile;
import planner.model.*;
import planner.tools.CurriculumGenerator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Plain Java test runner, so no extra library is needed. Exit code 1 if anything is not passing. */
public final class PlannerTests {
    private interface Body { void run() throws Exception; }
    private static int passed, failed, todo;

    public static void main(String[] args) {
        for (TopologicalSorter s : new TopologicalSorter[] {new DfsSorter(), new KahnSorter()}) {
            test(s.name() + ": valid order on a diamond graph", () -> {
                Digraph g = graph(4, 0,1, 0,2, 1,3, 2,3);
                check(GraphChecks.isValidOrder(g, s.sort(g)));
            });
            test(s.name() + ": empty graph gives empty order", () -> {
                int[] order = s.sort(new Digraph(0));
                check(order != null && order.length == 0);
            });
            test(s.name() + ": disconnected courses are all included", () -> {
                Digraph g = graph(5, 3,1);
                check(GraphChecks.isValidOrder(g, s.sort(g)));
            });
            test(s.name() + ": two-course cycle has no order", () -> check(s.sort(graph(2, 0,1, 1,0)) == null));
            test(s.name() + ": cycle behind a valid start has no order", () ->
                check(s.sort(graph(5, 0,1, 1,2, 2,3, 3,1, 3,4)) == null));
            test(s.name() + ": 200 random DAGs of different sizes", () -> {
                for (int i = 0; i < 200; i++) {
                    int v = 2 + i;
                    Digraph g = CurriculumGenerator.randomDag(v, Math.min(3 * v, v * (v - 1) / 2), i);
                    check(GraphChecks.isValidOrder(g, s.sort(g)));
                }
            });
            test(s.name() + ": input graph is not modified", () -> {
                Digraph g = graph(4, 0,1, 0,2, 1,3, 2,3);
                String before = g.toString();
                s.sort(g);
                check(before.equals(g.toString()));
            });
        }
        test("Order checker rejects a wrong order", () -> check(!GraphChecks.isValidOrder(graph(2, 0,1), new int[] {1, 0})));
        test("Cycle finder reports the courses in the cycle", () -> {
            List<Integer> cycle = GraphChecks.findCycle(graph(4, 0,1, 1,2, 2,1, 2,3));
            check(cycle.size() == 3 && cycle.contains(1) && cycle.contains(2));
        });
        test("Removing a course removes its relationships", () -> {
            Curriculum c = abc();
            c.removeCourse("B");
            check(c.courseCount() == 2 && c.prerequisiteCount() == 0 && c.prerequisitesOf("C").isEmpty());
            check(c.vertexOf("C") == 1 && c.toDigraph().E() == 0);
        });
        test("Eligible courses", () -> {
            Curriculum c = abc();
            check(codes(c.eligibleCourses(Collections.emptyList())).equals(List.of("A")));
            check(codes(c.eligibleCourses(List.of("a"))).equals(List.of("B")));
            check(c.eligibleCourses(List.of("A", "B", "C")).isEmpty());
        });
        test("Duplicate course is rejected", () -> rejects(() -> abc().addCourse(new Course("a", "Again", 5))));
        test("Duplicate prerequisite is rejected", () -> rejects(() -> abc().addPrerequisite("A", "B")));
        test("Self-prerequisite is rejected", () -> rejects(() -> abc().addPrerequisite("A", "A")));
        test("Unknown course is rejected", () -> rejects(() -> abc().addPrerequisite("A", "NOPE")));
        test("Bad file reports its line number", () -> {
            Path f = Files.createTempFile("bad", ".txt");
            try {
                Files.write(f, Arrays.asList("COURSE;A;Alpha;5", "PREREQ;A;MISSING"));
                try { CurriculumFile.load(f); check(false); }
                catch (IOException e) { check(e.getMessage().contains("line 2")); }
            } finally { Files.delete(f); }
        });
        test("Save and load give the same curriculum", () -> {
            Path f = Files.createTempFile("round", ".txt");
            try {
                Curriculum c = CurriculumGenerator.randomCurriculum(30, 50, 7);
                CurriculumFile.save(c, f);
                Curriculum d = CurriculumFile.load(f);
                check(d.courseCount() == 30 && d.prerequisiteCount() == 50);
                for (Course k : c.allCourses())
                    check(c.prerequisitesOf(k.code()).equals(d.prerequisitesOf(k.code())));
            } finally { Files.delete(f); }
        });
        System.out.printf("%n%d passed, %d failed, %d waiting for KahnSorter%n", passed, failed, todo);
        if (failed + todo > 0) System.exit(1);
    }

    private static Curriculum abc() {
        Curriculum c = new Curriculum();
        for (String s : new String[] {"A", "B", "C"}) c.addCourse(new Course(s, "Course " + s, 5));
        c.addPrerequisite("A", "B");
        c.addPrerequisite("B", "C");
        return c;
    }

    private static List<String> codes(List<Course> list) {
        List<String> result = new ArrayList<>();
        for (Course c : list) result.add(c.code());
        return result;
    }

    private static Digraph graph(int v, int... edges) {
        Digraph g = new Digraph(v);
        for (int i = 0; i < edges.length; i += 2) g.addEdge(edges[i], edges[i + 1]);
        return g;
    }

    private static void check(boolean ok) { if (!ok) throw new AssertionError("check failed"); }

    private static void rejects(Body body) throws Exception {
        try { body.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("expected IllegalArgumentException");
    }

    private static void test(String name, Body body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (UnsupportedOperationException e) {
            todo++;
            System.out.println("TODO  " + name);
        } catch (Throwable e) {
            failed++;
            System.out.println("FAIL  " + name + "  (" + e + ")");
        }
    }
}
