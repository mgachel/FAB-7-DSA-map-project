package ug.navigate;

import java.util.Set;

/**
 * DemoGraph builds a small, illustrative campus graph.
 * Distances and coordinates are *approximate* for a quick MVP demo.
 * You can refine later by editing this one file.
 */

public class DemoGraph {
    public static Graph build() {
        Graph g = new Graph();

        // ---- Nodes (id, name, x, y, tags...) ----
        g.addNode(new Node(1,  "main gate",          0,    0,   Set.of("gate")));
        g.addNode(new Node(2,  "balme library",      700,  200, Set.of("library")));
        g.addNode(new Node(3,  "cs department",      1200, 240, Set.of("department", "lab")));
        g.addNode(new Node(4,  "ugcs",               1000, 50,  Set.of("lab")));
        g.addNode(new Node(5,  "legon hall",         600,  500, Set.of("hall", "dorm")));
        g.addNode(new Node(6,  "commonwealth hall",  900,  650, Set.of("hall", "dorm")));
        g.addNode(new Node(7,  "banking square",     500,  300, Set.of("bank")));
        g.addNode(new Node(8,  "jqb",                800,  300, Set.of("lecture")));
        g.addNode(new Node(9,  "night market",       1100, 700, Set.of("market", "food")));
        g.addNode(new Node(10, "athletic oval",      400,  600, Set.of("sport")));
        g.addNode(new Node(11, "n block",            1300, 360, Set.of("lecture")));
        g.addNode(new Node(12, "central cafeteria",  750,  520, Set.of("food")));

        // ---- Edges (undirected) distance meters, base speed km/h ----
        add(g,1,7,  520,5);  add(g,7,2, 240,5);  add(g,2,8, 180,5);
        add(g,8,3,  420,5);  add(g,3,11,160,5);  add(g,8,12,230,5);
        add(g,12,6, 180,5);  add(g,6,9, 260,5);  add(g,5,12,210,5);
        add(g,5,2,  340,5);  add(g,10,5,260,5);  add(g,1,10,620,5);
        add(g,4,3,  260,5);  add(g,4,2, 340,5);  add(g,4,1, 780,5);
        add(g,9,3,  500,5);

        // Extra edges to improve alternative routes:
        add(g, 10, 7, 300, 5);  // athletic oval <-> banking square (new connector)
        add(g, 2, 12, 260, 5);  // balme library <-> central cafeteria (shortcut)

        return g;
    }
    
    private static void add(Graph g, int u, int v, double meters, double speedKmh) {
        g.addUndirectedEdge(new Edge(u, v, meters, speedKmh));
    }
}