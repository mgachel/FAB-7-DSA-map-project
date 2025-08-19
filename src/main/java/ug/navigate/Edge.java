package ug.navigate;


/**
 * Edge represents a path between two nodes (u -> v).
 * We’ll treat the campus as undirected by adding an Edge for u->v and another for v->u.
 * distanceM: physical length in meters (rough, illustrative)
 * baseSpeedKmh: nominal moving speed (e.g., walking 5 km/h)
 */

public class Edge {
    public final int u;
    public final int v;
    public final double distanceM;
    public final double baseSpeedKmh;


    public Edge(int u, int v, double distanceM, double baseSpeedKmh) {
        this.u = u;
        this.v = v;
        this.distanceM = distanceM;
        this.baseSpeedKmh = baseSpeedKmh;
    }
}
