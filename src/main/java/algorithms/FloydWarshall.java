package algorithms;

import model.Edge;
import model.Graph;

import java.util.*;

public class FloydWarshall {

    public static PathResult shortestPath(Graph graph, String start, String end) {
        List<String> nodes = new ArrayList<>(graph.getNodes());

        if (!graph.containsNode(start) || !graph.containsNode(end)) {
            return new PathResult(Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        Map<String, Map<String, Double>> dist = new HashMap<>();
        Map<String, Map<String, String>> next = new HashMap<>();

        // Initialize matrices
        for (String i : nodes) {
            dist.put(i, new HashMap<>());
            next.put(i, new HashMap<>());

            for (String j : nodes) {
                if (i.equals(j)) {
                    dist.get(i).put(j, 0.0);
                } else {
                    dist.get(i).put(j, Double.POSITIVE_INFINITY);
                }
                next.get(i).put(j, null);
            }
        }

        // Fill with direct edge weights
        for (String u : nodes) {
            for (Edge edge : graph.getNeighbors(u)) {
                String v = edge.getTo();
                double weight = edge.getWeight();

                if (weight < dist.get(u).get(v)) {
                    dist.get(u).put(v, weight);
                    next.get(u).put(v, v);
                }
            }
        }

        // Floyd-Warshall main loop
        for (String k : nodes) {
            for (String i : nodes) {
                for (String j : nodes) {
                    double ik = dist.get(i).get(k);
                    double kj = dist.get(k).get(j);
                    double ij = dist.get(i).get(j);

                    if (ik != Double.POSITIVE_INFINITY &&
                            kj != Double.POSITIVE_INFINITY &&
                            ik + kj < ij) {

                        dist.get(i).put(j, ik + kj);
                        next.get(i).put(j, next.get(i).get(k));
                    }
                }
            }
        }

        // Check for negative cycles
        for (String node : nodes) {
            if (dist.get(node).get(node) < 0) {
                throw new IllegalStateException("Graph contains a negative-weight cycle.");
            }
        }

        List<String> path = reconstructPath(next, start, end);
        double totalDistance = dist.get(start).get(end);

        if (path.isEmpty() || totalDistance == Double.POSITIVE_INFINITY) {
            return new PathResult(Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        return new PathResult(path, totalDistance);
    }

    private static List<String> reconstructPath(
            Map<String, Map<String, String>> next,
            String start,
            String end
    ) {
        if (next.get(start).get(end) == null) {
            return Collections.emptyList();
        }

        List<String> path = new ArrayList<>();
        String current = start;
        path.add(current);

        while (!current.equals(end)) {
            current = next.get(current).get(end);

            if (current == null) {
                return Collections.emptyList();
            }

            path.add(current);
        }

        return path;
    }
}