package model;

import java.util.*;

public class Graph {
    private final Map<String, List<Edge>> adjacencyList = new HashMap<>();

    public void addNode(String id) {
        adjacencyList.putIfAbsent(id, new ArrayList<>());
    }

    public void addUndirectedEdge(String from, String to, double weight) {
        addNode(from);
        addNode(to);
        adjacencyList.get(from).add(new Edge(to, weight));
        adjacencyList.get(to).add(new Edge(from, weight));
    }

    public List<Edge> getNeighbors(String nodeId) {
        return adjacencyList.getOrDefault(nodeId, Collections.emptyList());
    }

    public Set<String> getNodes() {
        return adjacencyList.keySet();
    }

    public boolean containsNode(String nodeId) {
        return adjacencyList.containsKey(nodeId);
    }
}