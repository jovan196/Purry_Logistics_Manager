package com.labpro.controller;

import java.util.List;

import com.labpro.analytics.AnalyticsWidgetFactory;
import com.labpro.auth.SessionManager;
import com.labpro.clock.Clock;
import com.labpro.plugin.AnalyticsPlugin;
import com.labpro.plugin.PluginManager;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;

public class AdminDashboardController {
    @FXML private Label clockLabel;
    @FXML private FlowPane analyticsPane;

    private Runnable clockListener;

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        SceneController.switchTo("/view/LoginView.fxml");
    }

    @FXML
    private void goToProfile() {
        SceneController.switchTo("/view/ProfileView.fxml");
    }

    @FXML
    private void goToParcelManagement() {
        SceneController.switchTo("/view/ParcelManagement.fxml");
    }

    @FXML
    private void goToShipmentManagement() {
        SceneController.switchTo("/view/ShipmentDashboard.fxml");
    }

    @FXML
    private void goToManCourierController() {
        SceneController.switchTo("/view/ManCourierView.fxml");
    }

    @FXML
    private void goToSettings() {
        SceneController.switchTo("/view/SettingsView.fxml");
    }

    @FXML
    public void initialize() {
        // Clock initialization
        clockListener = () -> Platform.runLater(() -> clockLabel.setText(Clock.getInstance().getCurrentTime()));
        Clock.getInstance().addListener(clockListener);
        clockLabel.setText(Clock.getInstance().getCurrentTime());

        // Load analytics widgets
        loadAnalyticsWidgets();
        
        // Listen for plugin changes
        PluginManager.getInstance().addPluginLoadListener(new PluginManager.PluginLoadListener() {
            @Override
            public void onPluginLoaded(com.labpro.plugin.Plugin plugin) {
                Platform.runLater(() -> loadAnalyticsWidgets());
            }

            @Override
            public void onPluginUnloaded(com.labpro.plugin.Plugin plugin) {
                Platform.runLater(() -> loadAnalyticsWidgets());
            }
        });
    }

    /**
     * Load analytics widgets from factory and plugins
     */
    private void loadAnalyticsWidgets() {
        if (analyticsPane == null) return;
        
        analyticsPane.getChildren().clear();
        
        // Load built-in analytics widgets
        try {
            analyticsPane.getChildren().add(AnalyticsWidgetFactory.createStatisticsSummary());
            analyticsPane.getChildren().add(AnalyticsWidgetFactory.createParcelStatusPieChart());
            analyticsPane.getChildren().add(AnalyticsWidgetFactory.createDeliveryStatusBarChart());
        } catch (Exception e) {
            System.err.println("Error loading built-in analytics widgets: " + e.getMessage());
        }
        
        // Load analytics widgets from plugins
        List<AnalyticsPlugin> analyticsPlugins = PluginManager.getInstance().getPluginsOfType(AnalyticsPlugin.class);
        for (AnalyticsPlugin plugin : analyticsPlugins) {
            try {
                Node widget = plugin.createWidget();
                if (widget != null) {
                    analyticsPane.getChildren().add(widget);
                }
            } catch (Exception e) {
                System.err.println("Error loading analytics widget from plugin " + plugin.getName() + ": " + e.getMessage());
            }
        }
    }

    // Optional: panggil ini saat scene di-unload atau logout
    public void cleanup() {
        if (clockListener != null) {
            Clock.getInstance().removeListener(clockListener);
        }
    }
}