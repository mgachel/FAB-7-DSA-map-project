package ug.navigate;

import java.util.*;

/**
 * Inverted index: keyword -> set of node IDs that carry that tag.
 * Tags are stored lowercase at Node creation; we search lowercase too.
 */
public class LandmarkIndex {
    private final Map<String, Set<Integer>> index = new HashMap<>();

    public LandmarkIndex(Graph g) {
        for (Node n : g.nodes.values()) {
            for (String t : n.tags) {
                index.computeIfAbsent(t, k -> new HashSet<>()).add(n.id);
            }
        }
    }

    /** Return the node IDs tagged with the given keyword (lowercased). */
    public Set<Integer> nodesFor(String keyword) {
        if (keyword == null || keyword.isBlank()) return java.util.Set.of();
        return index.getOrDefault(keyword.toLowerCase(), java.util.Set.of());
    }
}