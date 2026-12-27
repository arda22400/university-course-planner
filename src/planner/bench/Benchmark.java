package planner.bench;

import edu.princeton.cs.algs4.Digraph;
import planner.algorithm.DfsSorter;
import planner.algorithm.GraphChecks;
import planner.algorithm.KahnSorter;
import planner.algorithm.TopologicalSorter;
import planner.tools.CurriculumGenerator;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

/** Times both sorters on the same random DAGs with E = 4V and reports the median run. */
public final class Benchmark {
    private static final int[] SIZES = {1_000, 2_000, 4_000, 8_000, 16_000, 32_000, 64_000, 128_000};
    private static final int RUNS = 15;

    private Benchmark() { }

    public static void main(String[] args) throws Exception {
        // algs4's DFS is recursive: on long prerequisite chains it can overflow the default thread
        // stack. The benchmark therefore runs in a thread with a 512 MB stack.
        Exception[] failure = new Exception[1];
        Thread t = new Thread(null, () -> {
            try { run(); } catch (Exception e) { failure[0] = e; }
        }, "benchmark", 512L * 1024 * 1024);
        t.start();
        t.join();
        if (failure[0] != null) throw failure[0];
    }

    private static void run() throws IOException {
        TopologicalSorter dfs = new DfsSorter(), kahn = new KahnSorter();
        try {
            kahn.sort(new Digraph(1));
        } catch (UnsupportedOperationException e) {
            System.out.println(e.getMessage() + " Write it first, then run the benchmark.");
            return;
        }
        Digraph warmUp = CurriculumGenerator.randomDag(5_000, 20_000, 1);
        for (int i = 0; i < 200; i++) { dfs.sort(warmUp); kahn.sort(warmUp); }

        Files.createDirectories(Path.of("results"));
        try (PrintWriter csv = new PrintWriter("results/benchmark.csv", "UTF-8")) {
            csv.println("V,E,dfs_ms,kahn_ms");
            System.out.printf("%10s %10s %12s %12s%n", "V", "E", "DFS (ms)", "Kahn (ms)");
            for (int v : SIZES) {
                Digraph g = CurriculumGenerator.randomDag(v, 4 * v, 42);
                double d = medianMillis(dfs, g), k = medianMillis(kahn, g);
                System.out.printf(Locale.ROOT, "%10d %10d %12.3f %12.3f%n", g.V(), g.E(), d, k);
                csv.printf(Locale.ROOT, "%d,%d,%.3f,%.3f%n", g.V(), g.E(), d, k);
            }
        }
        System.out.println("Saved to results/benchmark.csv");
    }

    private static double medianMillis(TopologicalSorter sorter, Digraph g) {
        double[] times = new double[RUNS];
        for (int i = 0; i < RUNS; i++) {
            long start = System.nanoTime();
            int[] order = sorter.sort(g);
            times[i] = (System.nanoTime() - start) / 1e6;
            if (!GraphChecks.isValidOrder(g, order)) throw new IllegalStateException(sorter.name() + " returned an invalid order");
        }
        Arrays.sort(times);
        return times[RUNS / 2];
    }
}
