package planner.algorithm;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Topological;

/**
 * LIBRARY-BASED version: calls algs4 Topological, which first looks for a cycle with DirectedCycle
 * and then returns the reverse postorder computed by DepthFirstOrder.
 */
public class DfsSorter implements TopologicalSorter {
    @Override public String name() { return "DFS (algs4)"; }

    @Override public int[] sort(Digraph g) {
        Topological topological = new Topological(g);
        if (!topological.hasOrder()) return null;
        int[] order = new int[g.V()];
        int i = 0;
        for (int v : topological.order()) order[i++] = v;
        return order;
    }
}
