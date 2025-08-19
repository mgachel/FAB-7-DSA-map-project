package ug.navigate;

import java.util.*;

/**
 * Graph stores:
 *  - nodes: id -> Node
 *  - adj: adjacency list (node id -> outgoing edges)
 * 
 * I want to keep it minimal, only what we need for the algorithms later (Dijkstra, A*).
 */
public class Graph {
    public final Map<Integer, Node> nodes = new HashMap<>();
    public final Map<Integer, List<Edge>> adj = new HashMap<>();

    public void addNode(Node n) {
        nodes.put(n.id, n);
        adj.computeIfAbsent(n.id, k -> new ArrayList<>());
    }

    public void addUndirectedEdge(Edge e) {
        adj.computeIfAbsent(e.u, k -> new ArrayList<>()).add(e);
        // mirror edge for the reverse direction
        adj.computeIfAbsent(e.v, k -> new ArrayList<>())
                .add(new Edge(e.v, e.u, e.distanceM, e.baseSpeedKmh));
    }
    
    public int findByName(String name) {
        String key = name.trim().toLowerCase();
        for (Node n : nodes.values()) {
            if (n.name.toLowerCase().equals(key)) return n.id;
        }
        return -1;
    }
}