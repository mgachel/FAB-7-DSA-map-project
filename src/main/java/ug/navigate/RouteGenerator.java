package ug.navigate;

import java.util.*;
import java.util.function.Function;

/**
 * Generates multiple alternative routes by running A* once,
 * then re-running with penalties on previously-used edges.
 */
public class RouteGenerator {

    /** Return up to 3 alternatives (at least 1 if a route exists). */
    public static java.util.List<Route> threeAlternatives(Graph g, int src, int dst, TrafficModel traffic) {
        List<Route> out = new ArrayList<>();
        Route first = AStar.fastestByETA(g, src, dst, traffic);
        if (first == null) return out;
        out.add(first);

        // Mark edges used in first path
        Set<Long> usedEdges = new HashSet<>();
        addEdges(first, usedEdges);

        // Try two more with increasing penalties
        Route r2 = fastestWithPenalty(g, src, dst, traffic, usedEdges, 0.35);
        if (r2 != null) out.add(r2);

        Route r3 = fastestWithPenalty(g, src, dst, traffic, usedEdges, 0.70);
        if (r3 != null) out.add(r3);

        // Deduplicate by path signature (sequence of node IDs)
        List<Route> dedup = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Route r : out) {
            String sig = r.path.toString();
            if (seen.add(sig)) dedup.add(r);
        }
        return dedup;
    }

    // NEW: generate up to k alternatives (k>=1)
    public static java.util.List<Route> kAlternatives(Graph g, int src, int dst, TrafficModel traffic, int k) {
        if (k < 1) k = 1;
        List<Route> out = new ArrayList<>();

        Route first = AStar.fastestByETA(g, src, dst, traffic);
        if (first == null) return out;
        out.add(first);

        // Mark edges from first path for penalties
        Set<Long> usedEdges = new HashSet<>();
        addEdges(first, usedEdges);

        // Re-run with growing penalties to diversify
        double basePen = 0.35;
        for (int i = 2; i <= k; i++) {
            double factor = basePen * (i - 1); // 0.35, 0.70, 1.05, ...
            Route next = fastestWithPenalty(g, src, dst, traffic, usedEdges, factor);
            if (next != null) out.add(next);
        }

        // Deduplicate by exact path signature
        List<Route> dedup = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Route r : out) {
            String sig = r.path.toString();
            if (seen.add(sig)) dedup.add(r);
        }
        return dedup;
    }

    private static void addEdges(Route r, Set<Long> mark) {
        for (int i = 0; i < r.path.size() - 1; i++) {
            int u = r.path.get(i), v = r.path.get(i + 1);
            long key = (((long) u) << 32) | (v & 0xffffffffL);
            mark.add(key);
        }
    }

    /** Run A* but add a time penalty if the edge (u->v) was used before. */
    private static Route fastestWithPenalty(Graph g, int src, int dst, TrafficModel traffic,
                                            Set<Long> penalized, double penaltyFactor) {
        Map<Integer, Double> gTime = new HashMap<>();
        Map<Integer, Integer> prev = new HashMap<>();
        for (int id : g.nodes.keySet()) gTime.put(id, Double.POSITIVE_INFINITY);
        gTime.put(src, 0.0);

        Node goal = g.nodes.get(dst);
        Function<Integer, Double> h = (Integer u) -> {
            Node a = g.nodes.get(u);
            double straightM = Math.hypot(a.x - goal.x, a.y - goal.y);
            return (straightM / 1000.0) / 5.0 * 60.0; // minutes @ 5 km/h
        };

        PriorityQueue<Integer> open =
                new PriorityQueue<>(java.util.Comparator.comparingDouble(n -> gTime.get(n) + h.apply(n)));
        open.add(src);

        while (!open.isEmpty()) {
            int u = open.poll();
            if (u == dst) break;

            for (Edge e : g.adj.getOrDefault(u, java.util.List.of())) {
                long key = (((long) u) << 32) | (e.v & 0xffffffffL);
                double base = traffic.edgeMinutes(e);
                double extra = penalized.contains(key) ? base * penaltyFactor : 0.0;
                double cand = gTime.get(u) + base + extra;
                if (cand < gTime.get(e.v)) {
                    gTime.put(e.v, cand);
                    prev.put(e.v, u);
                    open.remove(e.v);
                    open.add(e.v);
                }
            }
        }

        if (!prev.containsKey(dst) && src != dst) {
            if (src == dst) return new Route(java.util.List.of(src), 0.0, 0.0);
            return null;
        }

        // Build path + distance
        java.util.List<Integer> path = new java.util.ArrayList<>();
        for (int v = dst;;) {
            path.add(v);
            if (v == src) break;
            v = prev.get(v);
        }
        java.util.Collections.reverse(path);

        // Compute true (unpenalized) distance and ETA for display
        double totalM = 0.0;
        double minutes = 0.0;
        for (int i = 0; i < path.size() - 1; i++) {
            int u2 = path.get(i), v2 = path.get(i + 1);
            for (Edge e2 : g.adj.get(u2)) {
                if (e2.v == v2) {
                    totalM += e2.distanceM;
                    minutes += traffic.edgeMinutes(e2); // <-- NO penalty here
                    break;
                }
            }
        }
        return new Route(path, totalM, minutes);
    }
}