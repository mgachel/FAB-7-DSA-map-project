package ug.navigate;

import java.util.List;
/**
 * Route is a simple container for a computed path:
 *  - path: sequence of node ids in order
 *  - totalDistanceM: total length in meters
 *  - totalMinutes: ETA in minutes (computed using TrafficModel)
 */

public class Route {
    public final List <Integer> path;
    public final double totalDistanceM;
    public final double totalMinutes;

    public Route(List<Integer> path, double totalDistanceM, double totalMinutes) {
        this.path = path;
        this.totalDistanceM = totalDistanceM;
        this.totalMinutes = totalMinutes;
    }
}
