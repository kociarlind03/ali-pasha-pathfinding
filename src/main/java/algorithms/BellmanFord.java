package algorithms;

import model.Edge;
import model.Graph;

import java.util.*;

public class BellmanFord {

    public static PathResult shortestPath(Graph graph, String start, String end) {
        Map<String, Double> distance = new HashMap<>();
        Map<String, String> predecessor = new HashMap<>();
        Queue<String> queue = new LinkedList<>();
        Set<String> inQueue = new HashSet<>();
        Map<String, Integer> enqueueCount = new HashMap<>();

        for (String node : graph.getNodes()) {
            distance.put(node, Double.POSITIVE_INFINITY);
            predecessor.put(node, null);
            enqueueCount.put(node, 0);
        }

        if (!graph.containsNode(start) || !graph.containsNode(end)) {
            return new PathResult(Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        distance.put(start, 0.0);
        queue.offer(start);
        inQueue.add(start);
        enqueueCount.put(start, 1);

        int maxAllowedInsertions = graph.getNodes().size();

        while (!queue.isEmpty()) {
            String current = queue.poll();
            inQueue.remove(current);

            double currentDistance = distance.get(current);

            if (currentDistance == Double.POSITIVE_INFINITY) {
                continue;
            }

            for (Edge edge : graph.getNeighbors(current)) {
                String neighbor = edge.getTo();
                double newDistance = currentDistance + edge.getWeight();

                if (newDistance < distance.get(neighbor)) {
                    distance.put(neighbor, newDistance);
                    predecessor.put(neighbor, current);

                    if (!inQueue.contains(neighbor)) {
                        queue.offer(neighbor);
                        inQueue.add(neighbor);

                        int count = enqueueCount.get(neighbor) + 1;
                        enqueueCount.put(neighbor, count);

                        if (count > maxAllowedInsertions) {
                            throw new IllegalStateException("Graph contains a negative-weight cycle.");
                        }
                    }
                }
            }
        }

        List<String> path = reconstructPath(predecessor, start, end);
        double totalDistance = distance.get(end);

        if (path.isEmpty()) {
            return new PathResult(Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        return new PathResult(path, totalDistance);
    }

    private static List<String> reconstructPath(Map<String, String> predecessor, String start, String end) {
        LinkedList<String> path = new LinkedList<>();

        if (start.equals(end)) {
            path.add(start);
            return path;
        }

        if (predecessor.get(end) == null) {
            return Collections.emptyList();
        }

        String current = end;
        while (current != null) {
            path.addFirst(current);

            if (current.equals(start)) {
                return path;
            }

            current = predecessor.get(current);
        }

        return Collections.emptyList();
    }
}