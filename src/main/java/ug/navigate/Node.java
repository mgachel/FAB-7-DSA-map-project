package ug.navigate;

import java.util.HashSet;
import java.util.Set;

/**
 * The Node represents a place (vertex) on campus.
 * Each node has:
 *  - id: stable numeric identifier
 *  - name: human-readable name like "balme library"
 *  - x,y: rough coordinates (only used later for A* heuristic / visuals)
 *  - tags: keywords for landmark searching (e.g., "bank", "library")
 */

public class Node{
    public final int id;
    public final String name;
    public final double x;
    public final double y;
    public final Set<String> tags;

    public Node(int id, String name, double x, double y, Set<String> tags) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y =y;
        this.tags = new HashSet<>(tags); // I use a HashSet to avoid duplicates
        for (String t : tags) this.tags.add(t.toLowerCase()); // normalizing the tags to lowercase
    }
}