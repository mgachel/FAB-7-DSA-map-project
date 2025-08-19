package ug.navigate;

import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

/**
 * CLI:
 *  - Optimize by DISTANCE (Dijkstra baseline via alternatives engine) or ETA (A*).
 *  - Time-of-day choice.
 *  - Optional landmark keyword (e.g., "bank").
 *  - Choose number of alternatives (k).
 *  - Prints a neat table.
 */
public class App {
    public static void main(String[] args) {
        Graph g = DemoGraph.build();
        RouteService svc = new RouteService(g);

        // Show places so the user knows valid inputs
        System.out.println("UG Navigate — Known Places:");
        g.nodes.values().stream()
                .sorted(Comparator.comparing(n -> n.name))
                .forEach(n -> System.out.print(n.name + " | "));
        System.out.println("\n");

        Scanner sc = new Scanner(System.in);

        System.out.print("Start: ");
        String start = sc.nextLine().trim();

        System.out.print("Destination: ");
        String end = sc.nextLine().trim();

        System.out.print("Optimize by [DISTANCE/ETA]: ");
        String optRaw = sc.nextLine().trim().toUpperCase();
        RouteService.SortBy sortBy = optRaw.equals("DISTANCE") ? RouteService.SortBy.DISTANCE : RouteService.SortBy.ETA;

        System.out.print("Time-of-day [OFF_PEAK/MORNING/MIDDAY/EVENING]: ");
        TrafficModel.Period period = TrafficModel.Period.OFF_PEAK;
        try {
            period = TrafficModel.Period.valueOf(sc.nextLine().trim().toUpperCase());
        } catch (Exception e) {
            System.out.println("Using OFF_PEAK");
        }

        System.out.print("Landmark keyword (optional, e.g., bank, library): ");
        String kw = sc.nextLine().trim();
        if (kw.isBlank()) kw = null;

        System.out.print("How many route options? [1-5] (default 3): ");
        String kRaw = sc.nextLine().trim();
        int k = 3;
        try {
            int val = Integer.parseInt(kRaw);
            if (val >= 1 && val <= 5) k = val;
        } catch (Exception ignored) {}

        try {
            List<Route> routes = svc.findRoutes(start, end, kw, period, sortBy, k);
            if (routes.isEmpty()) {
                System.out.println("No route found.");
                return;
            }

            printTableHeader(period, sortBy);
            int i = 1;
            for (Route r : routes) {
                printTableRow(i++, r, g);
            }
            printTableFooter();

        } catch (IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    // ---- Pretty table helpers ----
    private static void printTableHeader(TrafficModel.Period period, RouteService.SortBy sortBy) {
        String title = String.format("Results (sorted by %s, period %s)", sortBy, period);
        System.out.println(title);
        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("%-4s | %-10s | %-10s | %s%n", "#", "Distance", "ETA (min)", "Path");
        System.out.println("--------------------------------------------------------------------------");
    }

    private static void printTableRow(int idx, Route r, Graph g) {
        String dist = String.format("%,.0f m", r.totalDistanceM);
        String eta  = String.format("%,.1f", r.totalMinutes);
        StringBuilder pathStr = new StringBuilder();
        for (int i = 0; i < r.path.size(); i++) {
            int v = r.path.get(i);
            pathStr.append(g.nodes.get(v).name);
            if (i < r.path.size() - 1) pathStr.append(" -> ");
        }
        System.out.printf("%-4d | %-10s | %-10s | %s%n", idx, dist, eta, pathStr);
    }

    private static void printTableFooter() {
        System.out.println("--------------------------------------------------------------------------");
    }
}