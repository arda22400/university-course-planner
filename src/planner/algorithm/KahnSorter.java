package planner.algorithm;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Queue;

/**
 * Kahn's algorithm (queue-based topological sort), written from scratch.
 * Only the Digraph and Queue data structures come from algs4. Time O(V + E), extra space O(V).
 */
public class KahnSorter implements TopologicalSorter {
    @Override public String name() { return "Kahn (own)"; }

    @Override public int[] sort(Digraph g) {
        // Step 1: count the unfinished prerequisites of every course.
        int[] remaining = new int[g.V()];
        for (int v = 0; v < g.V(); v++) {
            for (int w : g.adj(v)) {
                remaining[w]++;
            }
        }

        // Step 2: courses without prerequisites can be taken immediately.
        Queue<Integer> ready = new Queue<>();
        for (int v = 0; v < g.V(); v++) {
            if (remaining[v] == 0) {
                ready.enqueue(v);
            }
        }

        // Step 3: take a ready course, then update the courses that depend on it.
        int[] order = new int[g.V()];
        int taken = 0;
        while (!ready.isEmpty()) {
            int v = ready.dequeue();
            order[taken] = v;
            taken++;
            for (int w : g.adj(v)) {
                remaining[w]--;
                if (remaining[w] == 0) {
                    ready.enqueue(w);
                }
            }
        }

        // Step 4: if some courses were never ready, the graph has a cycle.
        if (taken < g.V()) {
            return null;
        }
        return order;
    }
}
