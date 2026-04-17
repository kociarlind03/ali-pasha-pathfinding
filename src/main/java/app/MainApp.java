package app;

import algorithms.AStar;
import algorithms.BellmanFord;
import algorithms.Dijkstra;
import algorithms.FloydWarshall;
import algorithms.PathResult;
import io.EdgeLoader;
import io.LocationLoader;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import model.Graph;
import model.LocationNode;
import ui.MapView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        List<LocationNode> locations = LocationLoader.loadLocations("/data/nodes.json");
        Graph graph = EdgeLoader.loadGraph("/data/edges.json");

        Map<String, LocationNode> locationsById = new HashMap<>();
        for (LocationNode loc : locations) {
            locationsById.put(loc.getId(), loc);
        }

        ComboBox<LocationNode> startBox = new ComboBox<>();
        ComboBox<LocationNode> endBox = new ComboBox<>();

        setupAutoCompleteComboBox(startBox, locations);
        setupAutoCompleteComboBox(endBox, locations);

        MapView mapView = new MapView(locations);

        Button dijkstraButton = new Button("Run Dijkstra");
        Button aStarButton = new Button("Run A*");
        Button bellmanFordButton = new Button("Run Bellman-Ford");
        Button floydWarshallButton = new Button("Run Floyd-Warshall");

        TextArea outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setWrapText(true);
        outputArea.setPrefRowCount(18);
        outputArea.setPrefWidth(320);
        outputArea.setText("Choose a start node and an end node.\n\nThe selected locations will be highlighted on the map.");

        startBox.valueProperty().addListener((obs, oldVal, newVal) ->
                updateSelectionDisplay(startBox, endBox, locations, mapView, outputArea));

        endBox.valueProperty().addListener((obs, oldVal, newVal) ->
                updateSelectionDisplay(startBox, endBox, locations, mapView, outputArea));

        dijkstraButton.setOnAction(event -> {
            LocationNode startNode = resolveLocation(startBox, locations);
            LocationNode endNode = resolveLocation(endBox, locations);

            if (!validateInput(startNode, endNode, outputArea, mapView)) {
                return;
            }

            long startTime = System.nanoTime();
            PathResult result = Dijkstra.shortestPath(graph, startNode.getId(), endNode.getId());
            long endTime = System.nanoTime();

            mapView.setSelectedNodes(startNode, endNode);
            mapView.setPath(result.getPath());

            showResult("Dijkstra", result, startNode, endNode, locationsById, outputArea, startTime, endTime);
        });

        aStarButton.setOnAction(event -> {
            LocationNode startNode = resolveLocation(startBox, locations);
            LocationNode endNode = resolveLocation(endBox, locations);

            if (!validateInput(startNode, endNode, outputArea, mapView)) {
                return;
            }

            long startTime = System.nanoTime();
            PathResult result = AStar.shortestPath(graph, locationsById, startNode.getId(), endNode.getId());
            long endTime = System.nanoTime();

            mapView.setSelectedNodes(startNode, endNode);
            mapView.setPath(result.getPath());

            showResult("A*", result, startNode, endNode, locationsById, outputArea, startTime, endTime);
        });

        bellmanFordButton.setOnAction(event -> {
            LocationNode startNode = resolveLocation(startBox, locations);
            LocationNode endNode = resolveLocation(endBox, locations);

            if (!validateInput(startNode, endNode, outputArea, mapView)) {
                return;
            }

            try {
                long startTime = System.nanoTime();
                PathResult result = BellmanFord.shortestPath(graph, startNode.getId(), endNode.getId());
                long endTime = System.nanoTime();

                mapView.setSelectedNodes(startNode, endNode);
                mapView.setPath(result.getPath());

                showResult("Bellman-Ford", result, startNode, endNode, locationsById, outputArea, startTime, endTime);
            } catch (IllegalStateException e) {
                outputArea.setText("Error: " + e.getMessage());
            }
        });

        floydWarshallButton.setOnAction(event -> {
            LocationNode startNode = resolveLocation(startBox, locations);
            LocationNode endNode = resolveLocation(endBox, locations);

            if (!validateInput(startNode, endNode, outputArea, mapView)) {
                return;
            }

            try {
                long startTime = System.nanoTime();
                PathResult result = FloydWarshall.shortestPath(graph, startNode.getId(), endNode.getId());
                long endTime = System.nanoTime();

                mapView.setSelectedNodes(startNode, endNode);
                mapView.setPath(result.getPath());

                showResult("Floyd-Warshall", result, startNode, endNode, locationsById, outputArea, startTime, endTime);
            } catch (IllegalStateException e) {
                outputArea.setText("Error: " + e.getMessage());
            }
        });

        VBox controls = new VBox(
                10,
                new Label("Start Node:"), startBox,
                new Label("End Node:"), endBox,
                dijkstraButton,
                aStarButton,
                bellmanFordButton,
                floydWarshallButton
        );
        controls.setPadding(new Insets(15));
        controls.setPrefWidth(240);

        VBox detailsPane = new VBox(10, new Label("Route Details:"), outputArea);
        detailsPane.setPadding(new Insets(15));
        detailsPane.setPrefWidth(340);

        BorderPane root = new BorderPane();
        root.setLeft(controls);
        root.setCenter(mapView);
        root.setRight(detailsPane);

        Scene scene = new Scene(root, 1550, 850);

        stage.setTitle("Ali Pasha Pathfinding Demo");
        stage.setScene(scene);
        stage.show();
    }

    private void updateSelectionDisplay(
            ComboBox<LocationNode> startBox,
            ComboBox<LocationNode> endBox,
            List<LocationNode> allLocations,
            MapView mapView,
            TextArea outputArea
    ) {
        LocationNode startNode = resolveLocation(startBox, allLocations);
        LocationNode endNode = resolveLocation(endBox, allLocations);

        mapView.setSelectedNodes(startNode, endNode);
        mapView.clearPath();

        StringBuilder sb = new StringBuilder();

        if (startNode != null) {
            sb.append("Start Node: ").append(startNode.getName()).append("\n");
            sb.append("Description: ").append(startNode.getDescription()).append("\n\n");
        }

        if (endNode != null) {
            sb.append("End Node: ").append(endNode.getName()).append("\n");
            sb.append("Description: ").append(endNode.getDescription()).append("\n\n");
        }

        if (sb.isEmpty()) {
            sb.append("Choose a start node and an end node.\n\n");
            sb.append("The selected locations will be highlighted on the map.");
        } else {
            sb.append("Now choose an algorithm to display the route.");
        }

        outputArea.setText(sb.toString());
    }

    private void setupAutoCompleteComboBox(ComboBox<LocationNode> comboBox, List<LocationNode> allLocations) {
        ObservableList<LocationNode> originalItems = FXCollections.observableArrayList(allLocations);
        comboBox.setItems(FXCollections.observableArrayList(originalItems));
        comboBox.setEditable(true);

        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocationNode node) {
                return node == null ? "" : node.getName();
            }

            @Override
            public LocationNode fromString(String string) {
                if (string == null || string.isBlank()) {
                    return null;
                }

                return allLocations.stream()
                        .filter(loc -> loc.getName().equalsIgnoreCase(string.trim()))
                        .findFirst()
                        .orElse(null);
            }
        });

        comboBox.getEditor().textProperty().addListener((obs, oldText, newText) -> {
            if (!comboBox.isFocused()) {
                return;
            }

            String typed = newText == null ? "" : newText.trim().toLowerCase();

            if (typed.isEmpty()) {
                comboBox.setItems(FXCollections.observableArrayList(originalItems));
                comboBox.hide();
                return;
            }

            List<LocationNode> filtered = originalItems.stream()
                    .filter(loc -> loc.getName().toLowerCase().startsWith(typed))
                    .collect(Collectors.toList());

            comboBox.setItems(FXCollections.observableArrayList(filtered));
            comboBox.show();
        });

        comboBox.setOnAction(event -> {
            LocationNode selected = comboBox.getSelectionModel().getSelectedItem();
            if (selected != null) {
                comboBox.getEditor().setText(selected.getName());
                comboBox.setValue(selected);
            }
        });

        comboBox.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused) {
                String text = comboBox.getEditor().getText();
                LocationNode match = comboBox.getConverter().fromString(text);
                comboBox.setValue(match);
                comboBox.setItems(FXCollections.observableArrayList(originalItems));
            }
        });
    }

    private LocationNode resolveLocation(ComboBox<LocationNode> comboBox, List<LocationNode> allLocations) {
        LocationNode selected = comboBox.getValue();
        if (selected != null) {
            return selected;
        }

        String typedText = comboBox.getEditor().getText();
        if (typedText == null || typedText.isBlank()) {
            return null;
        }

        return allLocations.stream()
                .filter(loc -> loc.getName().equalsIgnoreCase(typedText.trim()))
                .findFirst()
                .orElse(null);
    }

    private boolean validateInput(LocationNode startNode, LocationNode endNode, TextArea outputArea, MapView mapView) {
        mapView.setSelectedNodes(startNode, endNode);
        mapView.clearPath();

        if (startNode == null || endNode == null) {
            outputArea.setText("Please choose or type valid start and end locations.");
            return false;
        }

        if (startNode.getId().equals(endNode.getId())) {
            outputArea.setText("Start node and end node cannot be the same.");
            return false;
        }

        return true;
    }

    private void showResult(
            String algorithmName,
            PathResult result,
            LocationNode startNode,
            LocationNode endNode,
            Map<String, LocationNode> locationsById,
            TextArea outputArea,
            long startTime,
            long endTime
    ) {
        if (result.getPath().isEmpty()) {
            outputArea.setText(
                    "Algorithm: " + algorithmName + "\n\n" +
                            "No path found between " + startNode.getName() + " and " + endNode.getName() + ".\n\n" +
                            "Start description: " + startNode.getDescription() + "\n" +
                            "End description: " + endNode.getDescription()
            );
            return;
        }

        String readablePath = result.getPath().stream()
                .map(id -> locationsById.containsKey(id) ? locationsById.get(id).getName() : id)
                .collect(Collectors.joining(" -> "));

        double executionTimeMs = (endTime - startTime) / 1_000_000.0;

        outputArea.setText(
                "Algorithm: " + algorithmName + "\n\n" +
                        "Start: " + startNode.getName() + "\n" +
                        "Start description: " + startNode.getDescription() + "\n\n" +
                        "End: " + endNode.getName() + "\n" +
                        "End description: " + endNode.getDescription() + "\n\n" +
                        "Shortest path:\n" + readablePath + "\n\n" +
                        "Total distance: " + result.getTotalDistance() + "\n" +
                        "Execution time: " + executionTimeMs + " ms"
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}