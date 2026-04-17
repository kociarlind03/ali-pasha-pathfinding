package ui;

public class MapProjection {

    private final double minLat;
    private final double maxLat;
    private final double minLon;
    private final double maxLon;

    public MapProjection(double minLat, double maxLat, double minLon, double maxLon) {
        this.minLat = minLat;
        this.maxLat = maxLat;
        this.minLon = minLon;
        this.maxLon = maxLon;
    }

    public double toX(double lon, double mapWidth) {
        return (lon - minLon) / (maxLon - minLon) * mapWidth;
    }

    public double toY(double lat, double mapHeight) {
        return (maxLat - lat) / (maxLat - minLat) * mapHeight;
    }
}