package ug.navigate;

import java.util.*;

/**
 * Dijkstra: shortest path by DISTANCE only (not ETA).
 * We still compute ETA at the end to display a fair comparison later.
 */
public class Dijkstra {

    /**
     * Compute the shortest route by distance.
     * @return Route or null if no path exists.
     */
    public static Route shortestByDistance(Graph g, int src, int dst, TrafficModel traffic) {
        // Distance to reach each node (meters)
        Map<Integer, Double> dist = new HashMap<>();
        // Previous node in optimal path
        Map<Integer, Integer> prev = new HashMap<>();

        for (int id : g.nodes.keySet()) {
            dist.put(id, Double.POSITIVE_INFINITY);
        }
        dist.put(src, 0.0);

        // Min-heap by current distance
        PriorityQueue<Integer> pq = new PriorityQueue<>(Comparator.comparingDouble(dist::get));
        pq.add(src);

        while (!pq.isEmpty()) {
            int u = pq.poll();
            if (u == dst) break;

            for (Edge e : g.adj.getOrDefault(u, List.of())) {
                double nd = dist.get(u) + e.distanceM; // candidate new distance
                if (nd < dist.get(e.v)) {
                    dist.put(e.v, nd);
                    prev.put(e.v, u);
                    pq.remove(e.v); // update key (safe but O(n); small graph so fine)
                    pq.add(e.v);
                }
            }
        }

        if (!prev.containsKey(dst) && src != dst) {
            // No path found (or src==dst with no edges)
            if (src == dst) {
                return new Route(List.of(src), 0.0, 0.0);
            }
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

        // Sum ETA using traffic model
        double minutes = 0.0;
        double totalM = 0.0;
        for (int i = 0; i < path.size() - 1; i++) {
            int u = path.get(i), v = path.get(i + 1);
            // find the edge u->v
            for (Edge e : g.adj.get(u)) {
                if (e.v == v) {
                    minutes += traffic.edgeMinutes(e);
                    totalM += e.distanceM;
                    break;
                }
            }
        }

        return new Route(path, totalM, minutes);
    }
}
