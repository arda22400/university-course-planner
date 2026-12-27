package planner.algorithm;

import edu.princeton.cs.algs4.Digraph;

/** Common interface, so both algorithms can be run, tested and timed by the same code. */
public interface TopologicalSorter {
    String name();

    /**
     * @return all vertices of g in topological order, or null if g has a directed cycle.
     *         The empty graph gives an empty array, not null.
     */
    int[] sort(Digraph g);
}
