package ug.navigate;

import java.util.*;

/**
 * High-level API used by the CLI (and later UI):
 * - builds up to 3 alternatives
 * - boosts routes that pass through the requested landmark tag
 * - sorts by ETA or DISTANCE using our QuickSort
 */
public class RouteService {
    public enum SortBy { ETA, DISTANCE }

    private final Graph g;
    private final LandmarkIndex index;

    public RouteService(Graph g) {
        this.g = g;
        this.index = new LandmarkIndex(g);
    }

    public List<Route> findRoutes(String startName, String endName, String landmarkKeyword, TrafficModel.Period period,SortBy sortBy, int k) {
        int src = g.findByName(startName);
        int dst = g.findByName(endName);
        if (src == -1 || dst == -1) {
            throw new IllegalArgumentException("Unknown start or destination.");
        }

        TrafficModel t = new TrafficModel(period);
        List<Route> routes = RouteGenerator.kAlternatives(g, src, dst, t, k);
        if (routes.isEmpty()) return routes;

        // Primary sort
        Comparator<Route> primary = (sortBy == SortBy.ETA)
                ? java.util.Comparator.comparingDouble(r -> r.totalMinutes)
                : java.util.Comparator.comparingDouble(r -> r.totalDistanceM);
        QuickSort.sort(routes, primary);

        // Landmark preference (stable reorder by score, highest first)
        if (landmarkKeyword != null && !landmarkKeyword.isBlank()) {
            Set<Integer> targets = index.nodesFor(landmarkKeyword);
            routes.sort(java.util.Comparator.comparingInt((Route r) -> scoreLandmark(r, targets)).reversed());
        }
        return routes;
    }

    /** Count how many nodes in the path match the landmark set. */
    private int scoreLandmark(Route r, Set<Integer> important) {
        int score = 0;
        for (int v : r.path) if (important.contains(v)) score++;
        return score;
    }
}