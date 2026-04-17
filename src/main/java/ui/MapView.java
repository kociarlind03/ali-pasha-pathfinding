package ui;

import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import model.LocationNode;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

public class MapView extends Pane {

    private final List<LocationNode> locations;
    private final Map<String, LocationNode> locationsById;

    private final List<String> currentPath = new ArrayList<>();
    private String startId;
    private String endId;

    private final Image backgroundImage;

    // Adjust these bounds if your map image needs better alignment.
    private static final double MIN_LAT = 38.20;
    private static final double MAX_LAT = 41.30;
    private static final double MIN_LON = 19.20;
    private static final double MAX_LON = 23.80;

    public MapView(List<LocationNode> locations) {
        this.locations = new ArrayList<>(locations);
        this.locationsById = locations.stream()
                .collect(Collectors.toMap(LocationNode::getId, loc -> loc));

        Image loadedImage = null;
        try (InputStream is = getClass().getResourceAsStream("/maps/ali-pasha-map.png")) {
            if (is != null) {
                loadedImage = new Image(is);
            }
        } catch (Exception ignored) {
        }
        this.backgroundImage = loadedImage;

        setPrefSize(900, 700);

        widthProperty().addListener((obs, oldVal, newVal) -> render());
        heightProperty().addListener((obs, oldVal, newVal) -> render());

        render();
    }

    public void setSelectedNodes(LocationNode startNode, LocationNode endNode) {
        this.startId = startNode != null ? startNode.getId() : null;
        this.endId = endNode != null ? endNode.getId() : null;
        render();
    }

    public void setPath(List<String> path) {
        currentPath.clear();
        if (path != null) {
            currentPath.addAll(path);
        }
        render();
    }

    public void clearPath() {
        currentPath.clear();
        render();
    }

    private void render() {
        getChildren().clear();

        double width = getWidth() > 0 ? getWidth() : getPrefWidth();
        double height = getHeight() > 0 ? getHeight() : getPrefHeight();

        if (backgroundImage != null) {
            ImageView imageView = new ImageView(backgroundImage);
            imageView.setFitWidth(width);
            imageView.setFitHeight(height);
            imageView.setPreserveRatio(false);
            getChildren().add(imageView);
        } else {
            Rectangle fallback = new Rectangle(width, height);
            fallback.setFill(Color.web("#f4f1e8"));
            getChildren().add(fallback);
        }

        Group routeGroup = new Group();
        Set<String> pathSet = new HashSet<>(currentPath);

        for (int i = 0; i < currentPath.size() - 1; i++) {
            LocationNode from = locationsById.get(currentPath.get(i));
            LocationNode to = locationsById.get(currentPath.get(i + 1));

            if (from == null || to == null) {
                continue;
            }

            Point2D p1 = project(from, width, height);
            Point2D p2 = project(to, width, height);

            Line line = new Line(p1.getX(), p1.getY(), p2.getX(), p2.getY());
            line.setStroke(Color.CRIMSON);
            line.setStrokeWidth(3.0);
            routeGroup.getChildren().add(line);
        }

        getChildren().add(routeGroup);

        for (LocationNode location : locations) {
            Point2D point = project(location, width, height);

            boolean isStart = location.getId().equals(startId);
            boolean isEnd = location.getId().equals(endId);
            boolean isOnPath = pathSet.contains(location.getId());

            Circle marker = new Circle(point.getX(), point.getY(), isStart || isEnd ? 7 : 4);

            if (isStart) {
                marker.setFill(Color.LIMEGREEN);
            } else if (isEnd) {
                marker.setFill(Color.DODGERBLUE);
            } else if (isOnPath) {
                marker.setFill(Color.ORANGE);
            } else {
                marker.setFill(Color.DARKRED);
            }

            marker.setStroke(Color.BLACK);
            marker.setStrokeWidth(0.8);

            Text label = new Text(location.getName());
            label.setX(point.getX() + 7);
            label.setY(point.getY() - 6);
            label.setFont(Font.font("System", isStart || isEnd ? FontWeight.BOLD : FontWeight.NORMAL, 11));
            label.setFill(Color.BLACK);

            getChildren().addAll(marker, label);
        }
    }

    private Point2D project(LocationNode node, double width, double height) {
        double padding = 40.0;

        double usableWidth = width - (2 * padding);
        double usableHeight = height - (2 * padding);

        double xRatio = (node.getLon() - MIN_LON) / (MAX_LON - MIN_LON);
        double yRatio = (MAX_LAT - node.getLat()) / (MAX_LAT - MIN_LAT);

        double x = padding + (xRatio * usableWidth);
        double y = padding + (yRatio * usableHeight);

        return new Point2D(x, y);
    }
}