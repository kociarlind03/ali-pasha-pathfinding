package io;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import model.Graph;

import java.io.InputStream;
import java.util.List;

public class EdgeLoader {

    public static Graph loadGraph(String resourcePath) {
        try (InputStream inputStream = EdgeLoader.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("Resource not found: " + resourcePath);
            }

            ObjectMapper mapper = new ObjectMapper();
            List<EdgeData> edges = mapper.readValue(inputStream, new TypeReference<List<EdgeData>>() {});

            Graph graph = new Graph();
            for (EdgeData edge : edges) {
                graph.addUndirectedEdge(edge.getFrom(), edge.getTo(), edge.getWeight());
            }

            return graph;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load graph from " + resourcePath, e);
        }
    }

    public static class EdgeData {
        private String from;
        private String to;
        private double weight;

        public EdgeData() {
        }

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }

        public String getTo() {
            return to;
        }

        public void setTo(String to) {
            this.to = to;
        }

        public double getWeight() {
            return weight;
        }

        public void setWeight(double weight) {
            this.weight = weight;
        }
    }
}