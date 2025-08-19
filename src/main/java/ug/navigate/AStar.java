package ug.navigate;

import java.util.*;
import java.util.function.Function;

/**
 * A* search optimizing for FASTEST ETA.
 * g(n) = time-so-far (minutes, using TrafficModel on each edge)
 * h(n) = heuristic time-to-go = straight-line distance / nominal speed (minutes)
 *
 * Notes:
 * - Heuristic should not overestimate true remaining time (admissible).
 * - We use rough (x,y) from Node for straight-line and a nominal 5 km/h.
 */
public class AStar {

    public static Route fastestByETA(Graph g, int src, int dst, TrafficModel traffic) {
        // gTime[n] = best known ETA from src to n (minutes)
        Map<Integer, Double> gTime = new HashMap<>();
        Map<Integer, Integer> prev = new HashMap<>();

        for (int id : g.nodes.keySet()) {
            gTime.put(id, Double.POSITIVE_INFINITY);
        }
        gTime.put(src, 0.0);

        Node goal = g.nodes.get(dst);

        // Heuristic: straight-line time (minutes) using nominal walking speed
        Function<Integer, Double> h = (Integer u) -> {
            Node a = g.nodes.get(u);
            double dx = a.x - goal.x;
            double dy = a.y - goal.y;
            double straightM = Math.hypot(dx, dy);           // "as the crow flies" distance
            double nominalSpeedKmh = 5.0;                     // walking
            double minutes = (straightM / 1000.0) / nominalSpeedKmh * 60.0;
            return minutes; // <= true time if straightM <= true path distance
        };

        // Priority by f(n) = g(n) + h(n)
        PriorityQueue<Integer> open =
                new PriorityQueue<>(Comparator.comparingDouble(n -> gTime.get(n) + h.apply(n)));
        open.add(src);

        while (!open.isEmpty()) {
            int u = open.poll();
            if (u == dst) break;

            for (Edge e : g.adj.getOrDefault(u, List.of())) {
                double edgeMinutes = traffic.edgeMinutes(e);  // time cost on this edge
                double cand = gTime.get(u) + edgeMinutes;     // candidate g(n) for neighbor

                if (cand < gTime.get(e.v)) {
                    gTime.put(e.v, cand);
                    prev.put(e.v, u);
                    open.remove(e.v); // update key (O(n) but fine for small graphs)
                    open.add(e.v);
                }
            }
        }

        if (!prev.containsKey(dst) && src != dst) {
            if (src == dst) return new Route(List.of(src), 0.0, 0.0);
            return null;
        }

        // Reconstruct path
        List<Integer> path = new ArrayList<>();
        int curr = dst;
        path.add(curr);
        while (curr != src) {
            curr = prev.get(curr);
            path.add(curr);
        }
        Collections.reverse(path);

        // Compute total distance for display (ETA is gTime[dst])
        double totalM = 0.0;
        for (int i = 0; i < path.size() - 1; i++) {
            int u = path.get(i), v = path.get(i + 1);
            for (Edge e : g.adj.get(u)) {
                if (e.v == v) { totalM += e.distanceM; break; }
            }
        }

        return new Route(path, totalM, gTime.get(dst));
    }
}