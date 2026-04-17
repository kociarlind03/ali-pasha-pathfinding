package algorithms;

import java.util.List;

public class PathResult {
    private final List<String> path;
    private final double totalDistance;

    public PathResult(List<String> path, double totalDistance) {
        this.path = path;
        this.totalDistance = totalDistance;
    }

    public List<String> getPath() {
        return path;
    }

    public double getTotalDistance() {
        return totalDistance;
    }
}