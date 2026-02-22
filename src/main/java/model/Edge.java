package model;

public class Edge {

    private final String from;
    private final String to;
    private final double weight;

    public Edge(String from, String to, double weight) {
        if (weight < 0)
            throw new IllegalArgumentException("Weight must be non-negative.");
        this.from = from;
        this.to = to;
        this.weight = weight;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public double getWeight() {
        return weight;
    }
}