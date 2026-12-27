package planner.algorithm;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.DirectedCycle;

import java.util.ArrayList;
import java.util.List;

public final class GraphChecks {
    private GraphChecks() { }

    /** A valid order contains every vertex once, and every edge v -> w has v before w. O(V + E). */
    public static boolean isValidOrder(Digraph g, int[] order) {
        if (order == null || order.length != g.V()) return false;
        int[] position = new int[g.V()];
        java.util.Arrays.fill(position, -1);
        for (int i = 0; i < order.length; i++) {
            int v = order[i];
            if (v < 0 || v >= g.V() || position[v] != -1) return false;
            position[v] = i;
        }
        for (int v = 0; v < g.V(); v++)
            for (int w : g.adj(v))
                if (position[v] >= position[w]) return false;
        return true;
    }

    /** One directed cycle (first vertex repeated at the end), or an empty list. Uses algs4 DirectedCycle. */
    public static List<Integer> findCycle(Digraph g) {
        List<Integer> result = new ArrayList<>();
        DirectedCycle finder = new DirectedCycle(g);
        if (finder.hasCycle()) for (int v : finder.cycle()) result.add(v);
        return result;
    }
}
