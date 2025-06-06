package com.labpro.plugins;

import com.labpro.plugin.AnalyticsPlugin;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Sample Analytics Plugin demonstrating the plugin system.
 * This is an example of how to create analytics plugins for the system.
 */
public class SampleAnalyticsPlugin implements AnalyticsPlugin {

    @Override
    public String getName() {
        return "Sample Analytics Plugin";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public String getDescription() {
        return "A sample analytics plugin showing delivery trends";
    }

    @Override
    public void initialize() {
        System.out.println("Sample Analytics Plugin initialized");
    }    @Override
    public void shutdown() {
        System.out.println("Sample Analytics Plugin cleaned up");
    }

    @Override
    public Node createWidget() {
        VBox container = new VBox(10);
        container.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-color: #ddd; -fx-border-radius: 5;");
        
        Label title = new Label("Weekly Delivery Trends");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Create sample bar chart
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Deliveries per Day");
        barChart.setPrefSize(300, 200);
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Deliveries");
        series.getData().add(new XYChart.Data<>("Mon", 25));
        series.getData().add(new XYChart.Data<>("Tue", 30));
        series.getData().add(new XYChart.Data<>("Wed", 28));
        series.getData().add(new XYChart.Data<>("Thu", 35));
        series.getData().add(new XYChart.Data<>("Fri", 40));
        series.getData().add(new XYChart.Data<>("Sat", 15));
        series.getData().add(new XYChart.Data<>("Sun", 10));
        
        barChart.getData().add(series);
        
        container.getChildren().addAll(title, barChart);
        
        return container;
    }
}
