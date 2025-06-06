package com.labpro.plugins;

import com.labpro.plugin.AnalyticsPlugin;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * Performance Metrics Plugin demonstrating system performance analytics.
 */
public class PerformanceMetricsPlugin implements AnalyticsPlugin {

    @Override
    public String getName() {
        return "Performance Metrics Plugin";
    }

    @Override
    public String getVersion() {
        return "1.1.0";
    }

    @Override
    public String getDescription() {
        return "Displays system performance metrics and KPIs";
    }

    @Override
    public void initialize() {
        System.out.println("Performance Metrics Plugin initialized");
    }    @Override
    public void shutdown() {
        System.out.println("Performance Metrics Plugin cleaned up");
    }

    @Override
    public Node createWidget() {
        VBox container = new VBox(10);
        container.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15; -fx-border-color: #28a745; -fx-border-radius: 5; -fx-border-width: 2;");
        
        Label title = new Label("📊 Performance Metrics");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #28a745;");
        
        GridPane metricsGrid = new GridPane();
        metricsGrid.setHgap(15);
        metricsGrid.setVgap(8);
        
        // Add sample metrics
        addMetric(metricsGrid, 0, "On-Time Delivery Rate:", "95.2%", "#28a745");
        addMetric(metricsGrid, 1, "Average Delivery Time:", "2.3 days", "#007bff");
        addMetric(metricsGrid, 2, "Customer Satisfaction:", "4.8/5.0", "#ffc107");
        addMetric(metricsGrid, 3, "Active Couriers:", "12", "#6c757d");
        
        container.getChildren().addAll(title, metricsGrid);
        container.setPrefWidth(250);
        
        return container;
    }
    
    private void addMetric(GridPane grid, int row, String label, String value, String color) {
        Label labelNode = new Label(label);
        labelNode.setStyle("-fx-font-weight: bold;");
        
        Label valueNode = new Label(value);
        valueNode.setStyle("-fx-font-size: 14px; -fx-text-fill: " + color + "; -fx-font-weight: bold;");
        
        grid.add(labelNode, 0, row);
        grid.add(valueNode, 1, row);
    }
}
