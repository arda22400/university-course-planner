package planner.tools;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.SET;
import planner.io.CurriculumFile;
import planner.model.Course;
import planner.model.Curriculum;

import java.nio.file.Path;
import java.util.Random;

/** Generates simulated acyclic curricula. The same seed always gives the same data. */
public final class CurriculumGenerator {
    private CurriculumGenerator() { }

    /**
     * Random DAG with v vertices and e distinct edges. Vertices are placed in a random hidden order
     * and every edge points forward in it, so no cycle is possible.
     */
    public static Digraph randomDag(int v, int e, long seed) {
        if (v < 0 || e < 0 || e > (long) v * (v - 1) / 2) throw new IllegalArgumentException("Too many edges for " + v + " vertices.");
        Random random = new Random(seed);
        int[] hidden = new int[v];
        for (int i = 0; i < v; i++) hidden[i] = i;
        for (int i = v - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = hidden[i]; hidden[i] = hidden[j]; hidden[j] = t;
        }
        Digraph g = new Digraph(v);
        SET<Long> used = new SET<>();
        while (g.E() < e) {
            int a = random.nextInt(v), b = random.nextInt(v);
            if (a == b) continue;
            int from = Math.min(a, b), to = Math.max(a, b);
            long key = (long) from * v + to;
            if (used.contains(key)) continue;
            used.add(key);
            g.addEdge(hidden[from], hidden[to]);
        }
        return g;
    }

    public static Curriculum randomCurriculum(int v, int e, long seed) {
        Digraph g = randomDag(v, e, seed);
        Random random = new Random(seed + 1);
        Curriculum c = new Curriculum();
        for (int i = 0; i < v; i++)
            c.addCourse(new Course(code(i), "Simulated Course " + (i + 1), 3 + random.nextInt(6)));
        for (int i = 0; i < v; i++) for (int w : g.adj(i)) c.addPrerequisite(code(i), code(w));
        return c;
    }

    private static String code(int i) { return String.format("SIM%03d", i + 1); }

    /** Arguments: courses prerequisites seed outputFile */
    public static void main(String[] args) throws Exception {
        if (args.length != 4) {
            System.out.println("Usage: CurriculumGenerator <courses> <prerequisites> <seed> <outputFile>");
            return;
        }
        Curriculum c = randomCurriculum(Integer.parseInt(args[0]), Integer.parseInt(args[1]), Long.parseLong(args[2]));
        CurriculumFile.save(c, Path.of(args[3]));
        System.out.println("Wrote " + c.courseCount() + " courses and " + c.prerequisiteCount() + " prerequisites to " + args[3]);
    }
}
