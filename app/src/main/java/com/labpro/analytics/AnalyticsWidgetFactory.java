package com.labpro.analytics;

import com.labpro.datastore.DataStoreFactory;
import com.labpro.parsel.Parcel;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.PengirimanRepository;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.concurrent.Task;
import javafx.application.Platform;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Factory class for creating analytics widgets.
 * Provides built-in analytics widgets for the dashboard.
 * Supports async loading and error handling.
 */
public class AnalyticsWidgetFactory {

    /**
     * Creates a comprehensive statistics summary widget
     */
    public static Node createStatisticsSummary() {
        VBox container = new VBox(10);
        container.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-color: #007bff; -fx-border-radius: 5; -fx-border-width: 2;");
        
        Label title = new Label("📊 System Statistics");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #007bff;");
        
        // Create loading indicator
        Label loadingLabel = new Label("Loading statistics...");
        container.getChildren().addAll(title, loadingLabel);
        
        // Load data asynchronously
        Task<VBox> loadTask = new Task<VBox>() {
            @Override
            protected VBox call() throws Exception {                try {
                    ParcelRepository parcelRepo = new ParcelRepository("data/parsel.json", 
                        DataStoreFactory.createAdapter());
                    PengirimanRepository pengirimanRepo = new PengirimanRepository("data/pengiriman.json", 
                        DataStoreFactory.createAdapter());
                    
                    List<Parcel> parcels = parcelRepo.findAll();
                    List<Pengiriman> pengiriman = pengirimanRepo.findAll();
                    
                    VBox statsBox = new VBox(8);
                    statsBox.getChildren().addAll(
                        createStatRow("Total Parcels:", String.valueOf(parcels.size())),
                        createStatRow("Total Deliveries:", String.valueOf(pengiriman.size())),
                        createStatRow("Pending Deliveries:", String.valueOf(
                            pengiriman.stream()
                                .filter(p -> !p.getStatus().name().equals("TERKIRIM"))
                                .count())),
                        createStatRow("Success Rate:", calculateSuccessRate(pengiriman) + "%")
                    );
                    
                    return statsBox;
                } catch (Exception e) {
                    VBox errorBox = new VBox();
                    Label errorLabel = new Label("Error loading statistics: " + e.getMessage());
                    errorLabel.setStyle("-fx-text-fill: red;");
                    errorBox.getChildren().add(errorLabel);
                    return errorBox;
                }
            }
        };
        
        loadTask.setOnSucceeded(e -> {
            Platform.runLater(() -> {
                container.getChildren().remove(loadingLabel);
                container.getChildren().add(loadTask.getValue());
            });
        });
        
        loadTask.setOnFailed(e -> {
            Platform.runLater(() -> {
                container.getChildren().remove(loadingLabel);
                Label errorLabel = new Label("Failed to load statistics");
                errorLabel.setStyle("-fx-text-fill: red;");
                container.getChildren().add(errorLabel);
            });
        });
        
        Thread thread = new Thread(loadTask);
        thread.setDaemon(true);
        thread.start();
        
        container.setPrefWidth(250);
        return container;
    }    /**
     * Creates a pie chart showing parcel registration status distribution
     */
    public static Node createParcelStatusPieChart() {
        VBox container = new VBox(10);
        container.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-color: #28a745; -fx-border-radius: 5; -fx-border-width: 2;");
        
        Label title = new Label("📈 Parcel Registration Status");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #28a745;");
        
        container.getChildren().add(title);
        
        // Load chart asynchronously
        loadChartAsync(container, () -> {
            try {
                ParcelRepository parcelRepo = new ParcelRepository("data/parsel.json", 
                    DataStoreFactory.createAdapter());
                List<Parcel> parcels = parcelRepo.findAll();
                
                if (parcels.isEmpty()) {
                    return createNoDataLabel();
                }
                
                long registeredCount = parcels.stream()
                    .filter(p -> p.isRegistered() != null && p.isRegistered())
                    .count();
                long unregisteredCount = parcels.size() - registeredCount;
                
                PieChart pieChart = new PieChart();
                pieChart.setPrefSize(300, 200);
                
                if (registeredCount > 0) {
                    pieChart.getData().add(new PieChart.Data("Registered", registeredCount));
                }
                if (unregisteredCount > 0) {
                    pieChart.getData().add(new PieChart.Data("Unregistered", unregisteredCount));
                }
                
                return pieChart;
            } catch (Exception e) {
                return createErrorLabel("Error creating parcel chart: " + e.getMessage());
            }
        });
        
        return container;
    }

    /**
     * Creates a bar chart showing delivery status trends
     */
    public static Node createDeliveryStatusBarChart() {
        VBox container = new VBox(10);
        container.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-color: #ffc107; -fx-border-radius: 5; -fx-border-width: 2;");
        
        Label title = new Label("📊 Delivery Status Overview");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #ffc107;");
        
        container.getChildren().add(title);
        
        // Load chart asynchronously
        loadChartAsync(container, () -> {            try {
                PengirimanRepository pengirimanRepo = new PengirimanRepository("data/pengiriman.json", 
                    DataStoreFactory.createAdapter());
                List<Pengiriman> pengiriman = pengirimanRepo.findAll();
                
                if (pengiriman.isEmpty()) {
                    return createNoDataLabel();
                }
                
                Map<String, Long> statusCounts = pengiriman.stream()
                    .collect(Collectors.groupingBy(
                        p -> p.getStatus() != null ? p.getStatus().toString() : "Unknown", 
                        Collectors.counting()));
                
                CategoryAxis xAxis = new CategoryAxis();
                NumberAxis yAxis = new NumberAxis();
                BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
                barChart.setTitle("Delivery Status");
                barChart.setPrefSize(350, 200);
                barChart.setLegendVisible(false);
                
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                statusCounts.forEach((status, count) -> 
                    series.getData().add(new XYChart.Data<>(status, count)));
                
                barChart.getData().add(series);
                return barChart;
            } catch (Exception e) {
                return createErrorLabel("Error creating delivery chart: " + e.getMessage());
            }
        });
        
        return container;
    }

    // Helper methods

    private static Label createStatRow(String label, String value) {
        Label row = new Label(label + " " + value);
        row.setStyle("-fx-font-size: 14px;");
        return row;
    }

    private static String calculateSuccessRate(List<Pengiriman> pengiriman) {
        if (pengiriman.isEmpty()) return "0";
        
        long successful = pengiriman.stream()
            .filter(p -> p.getStatus() != null && p.getStatus().name().equals("TERKIRIM"))
            .count();
        
        return String.format("%.1f", (successful * 100.0) / pengiriman.size());
    }

    private static void loadChartAsync(VBox container, ChartLoader loader) {
        Label loadingLabel = new Label("Loading chart...");
        loadingLabel.setStyle("-fx-text-fill: #6c757d;");
        container.getChildren().add(loadingLabel);
        
        Task<Node> loadTask = new Task<Node>() {
            @Override
            protected Node call() throws Exception {
                return loader.load();
            }
        };
        
        loadTask.setOnSucceeded(e -> {
            Platform.runLater(() -> {
                container.getChildren().remove(loadingLabel);
                container.getChildren().add(loadTask.getValue());
            });
        });
        
        loadTask.setOnFailed(e -> {
            Platform.runLater(() -> {
                container.getChildren().remove(loadingLabel);
                container.getChildren().add(createErrorLabel("Failed to load chart"));
            });
        });
        
        Thread thread = new Thread(loadTask);
        thread.setDaemon(true);
        thread.start();
    }

    private static Label createNoDataLabel() {
        Label noDataLabel = new Label("No data available");
        noDataLabel.setStyle("-fx-text-fill: #6c757d; -fx-font-style: italic;");
        return noDataLabel;
    }

    private static Label createErrorLabel(String message) {
        Label errorLabel = new Label(message);
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");
        return errorLabel;
    }

    @FunctionalInterface
    private interface ChartLoader {
        Node load() throws Exception;
    }
}
