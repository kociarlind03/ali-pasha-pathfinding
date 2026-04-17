package algorithms;

import model.Edge;
import model.Graph;
import model.LocationNode;

import java.util.*;

public class AStar {

    public static PathResult shortestPath(
            Graph graph,
            Map<String, LocationNode> locationsById,
            String start,
            String end
    ) {
        Map<String, Double> gScore = new HashMap<>();
        Map<String, Double> fScore = new HashMap<>();
        Map<String, String> previous = new HashMap<>();

        PriorityQueue<NodeRecord> openSet =
                new PriorityQueue<>(Comparator.comparingDouble(NodeRecord::fScore));

        for (String node : graph.getNodes()) {
            gScore.put(node, Double.POSITIVE_INFINITY);
            fScore.put(node, Double.POSITIVE_INFINITY);
        }

        gScore.put(start, 0.0);
        fScore.put(start, heuristic(locationsById, start, end));
        openSet.add(new NodeRecord(start, fScore.get(start)));

        while (!openSet.isEmpty()) {
            NodeRecord currentRecord = openSet.poll();
            String current = currentRecord.nodeId();

            if (current.equals(end)) {
                break;
            }

            if (currentRecord.fScore() > fScore.get(current)) {
                continue;
            }

            for (Edge edge : graph.getNeighbors(current)) {
                String neighbor = edge.getTo();
                double tentativeG = gScore.get(current) + edge.getWeight();

                if (tentativeG < gScore.get(neighbor)) {
                    previous.put(neighbor, current);
                    gScore.put(neighbor, tentativeG);

                    double estimatedF = tentativeG + heuristic(locationsById, neighbor, end);
                    fScore.put(neighbor, estimatedF);

                    openSet.add(new NodeRecord(neighbor, estimatedF));
                }
            }
        }

        if (!gScore.containsKey(end) || gScore.get(end) == Double.POSITIVE_INFINITY) {
            return new PathResult(Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        List<String> path = reconstructPath(previous, end);
        return new PathResult(path, gScore.get(end));
    }

    private static List<String> reconstructPath(Map<String, String> previous, String end) {
        List<String> path = new ArrayList<>();
        String current = end;

        while (current != null) {
            path.add(current);
            current = previous.get(current);
        }

        Collections.reverse(path);
        return path;
    }

    private static double heuristic(Map<String, LocationNode> locationsById, String fromId, String toId) {
        LocationNode from = locationsById.get(fromId);
        LocationNode to = locationsById.get(toId);

        if (from == null || to == null) {
            return 0.0;
        }

        double dx = from.getLat() - to.getLat();
        double dy = from.getLon() - to.getLon();

        return Math.sqrt(dx * dx + dy * dy);
    }

    private record NodeRecord(String nodeId, double fScore) {
    }
}