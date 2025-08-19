UG Navigate – Optimal Routing Solution for the University of Ghana Campus
Introduction

This project is a Java-based application developed as part of the DCIT 204 – Data Structures and Algorithms I course at the University of Ghana.

The goal of UG Navigate is simple:

Help a user find the best route between two places on the University of Ghana campus.

“Best” can mean the shortest distance or the fastest estimated arrival time (ETA), depending on what the user cares about.

The application also allows users to:

Search using landmarks (e.g., ask for a path that goes through a bank or a hall).

Choose multiple route options (not just one route, but several alternatives).

See results sorted clearly by distance or by ETA.

Think of it like a mini Google Maps, but simplified and adapted to UG’s campus.

Why this project matters

It demonstrates how to use data structures (graphs) to model real-world problems.

It shows how algorithms such as Dijkstra’s Algorithm and A Search* can solve shortest-path problems.

It includes sorting algorithms (QuickSort) to organize results efficiently.

It uses a searching method to handle landmarks.

It applies core algorithm design paradigms: Greedy, Divide and Conquer, and Dynamic Programming concepts.

In short, it connects the theory of algorithms with a practical problem students face daily: finding the best way to move around campus.

How the Campus is Modeled
Graph Representation

We represent the University of Ghana campus as a graph. A graph is simply a set of:

Nodes (vertices): Each important place (Balme Library, CS Department, UGCS, Banking Square, etc.) is a node.

Edges (connections): Each path between two places is an edge, with a distance in meters and a base speed (e.g., walking speed of 5 km/h).

For example:

Node 7 = “Banking Square” (tags: bank).

Node 1 = “Main Gate”.

Edge = path between Banking Square and Main Gate, distance 520 meters, average speed 5 km/h.

Tags

Each node has tags so we can do landmark searches:

“bank” for Banking Square.

“library” for Balme Library.

“hall”, “dorm” for Legon Hall and Commonwealth Hall.

“food” for Central Cafeteria, Night Market.

This makes it possible to say: “I want a route that goes through a bank.”

Algorithms Implemented
1. Dijkstra’s Algorithm

Purpose: Find the shortest distance route from a starting point to a destination.

Approach:

Always pick the current node with the shortest known distance from the start.

Update its neighbors with new distances.

Continue until the destination is reached.

Type: Greedy algorithm (makes the locally best choice at each step).

Example: From Banking Square to Main Gate → Direct edge is shortest.

2. A* Search Algorithm

Purpose: Find the fastest ETA route (not just shortest distance).

Key idea: Combines actual cost so far (g(n)) with a guess of cost to reach the goal (h(n)).

g(n) = time so far (calculated using distance ÷ speed, adjusted by traffic factor).

h(n) = straight-line distance between current node and destination ÷ walking speed.

Benefit: Faster and smarter than Dijkstra when only one destination is needed.

3. Traffic Model

Different times of day affect travel time.

Factors applied:

Off-peak: ×1.0 (no delay).

Morning: ×1.25 (25% slower).

Midday: ×1.10 (10% slower).

Evening: ×1.30 (30% slower).

Example: A path that normally takes 10 minutes will take 12.5 minutes in the morning.

4. Alternative Route Generation

A single “best path” is not enough.

The system generates k alternatives by:

Running A* once for the best path.

Re-running with penalties on previously used edges (to encourage detours).

Optionally banning the most dominant edge to force a different route.

Routes are deduplicated so identical paths are not repeated.

Result: The user sees several meaningful options.

5. QuickSort (Sorting Algorithm)

Routes are sorted either by:

ETA (fastest first).

Distance (shortest first).

QuickSort is used because it is an efficient divide-and-conquer algorithm.

Implementation detail: We wrote our own QuickSort code (not using Java’s built-in sort), to demonstrate understanding.

6. Landmark Search

Users can enter a keyword such as “bank” or “library”.

The system finds nodes with that tag.

Routes passing through those nodes are prioritized.

Example: If “bank” is chosen, a route via Banking Square is ranked higher than one that bypasses it.

CLI Application

The application currently runs in the command line interface (CLI).

When run, it:

Displays all known places.

Asks for:

Start location.

Destination.

Optimization choice (DISTANCE or ETA).

Time-of-day (OFF_PEAK, MORNING, MIDDAY, EVENING).

Landmark keyword (optional).

Number of route options (1–5).

Runs the algorithms.

Displays results in a table format with:

Distance in meters.

ETA in minutes.

Full path (e.g., Balme Library → UGCS → CS Department).

Example output:

Results (sorted by ETA, period EVENING)
--------------------------------------------------------------------------
#    | Distance   | ETA (min)  | Path
--------------------------------------------------------------------------
1    | 910 m      | 24.1       | athletic oval -> legon hall -> cafeteria -> night market
2    | 1360 m     | 32.5       | athletic oval -> banking square -> balme library -> night market
--------------------------------------------------------------------------

How the Project Meets Requirements
Met in Code

Dijkstra’s Algorithm → shortest distance.

A* Algorithm → fastest ETA.

Traffic Model → real-world time adjustment.

Alternative Routes → up to k results.

QuickSort → sorting by ETA or distance.

Landmark Search → searching/filtering routes.

CLI Application → interactive, presentable.

Met Conceptually (explained in presentation/report)

Vogel Approximation Method (VAM): transport optimization for distributing flows.

Northwest Corner Method (NWC): transport optimization baseline.

Critical Path Method (CPM): scheduling tasks with dependencies (e.g., Hostel → Cafeteria → Exam Hall).

Floyd–Warshall Algorithm: all-pairs shortest paths (example of Dynamic Programming).

Algorithmic Paradigms Demonstrated

Greedy: Dijkstra, A* choose best next step.

Divide and Conquer: QuickSort recursively divides the list.

Dynamic Programming concepts:

A* maintains best-known costs g(n).

Floyd–Warshall (to be mentioned) is a pure DP algorithm.

Searching: Landmark keyword index.

Deliverables Achieved

Presentation of Algorithms: You have clear algorithms implemented and explained in comments and documentation.

Java Application: You have a working CLI application that demonstrates everything required.

What is Left (Optional Improvements)

Implement Floyd–Warshall for all-pairs shortest path (for completeness).

Implement small demos of VAM, NWC, CPM (even if just toy examples).

Add a simple JavaFX GUI (graphical user interface) for extra polish.

Conclusion

UG Navigate successfully models the University of Ghana campus as a graph and applies multiple algorithms to compute efficient routes. It integrates shortest-path algorithms, sorting, searching, landmark-based filtering, and traffic simulation into one coherent system.

While some of the classical Operations Research algorithms (VAM, NWC, CPM) are not directly coded, they can be explained as part of the project’s theoretical analysis.

This project demonstrates not only how data structures and algorithms work in theory but also how they can solve real-world problems in a practical context.