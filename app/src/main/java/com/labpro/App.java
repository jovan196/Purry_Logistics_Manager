package com.labpro;

import com.labpro.controller.SceneController;
import com.labpro.settings.SettingsManager;
import com.labpro.plugin.PluginManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Set primary stage for scene controller
        SceneController.setPrimaryStage(stage);
        
        // Initialize settings and plugin system
        initializeApplicationSystems();
        
        // Load main login scene
        Parent root = FXMLLoader.load(getClass().getResource("/view/LoginView.fxml"));
        Scene scene = new Scene(root);
        
        stage.setTitle("OWCA Logistics Management System");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.setMaximized(true);
        stage.centerOnScreen();
        stage.show();
    }
    
    private void initializeApplicationSystems() {
        try {
            // Initialize settings manager (will auto-load saved settings)
            SettingsManager settingsManager = SettingsManager.getInstance();
            System.out.println("Settings loaded: " + settingsManager.getSettings().getDataStoreFormat());
            
            // Initialize plugin manager
            PluginManager pluginManager = PluginManager.getInstance();
            
            // Load enabled plugins from settings
            for (String pluginPath : settingsManager.getSettings().getEnabledPlugins()) {
                if (pluginManager.loadPlugin(pluginPath)) {
                    System.out.println("Loaded plugin: " + pluginPath);
                } else {
                    System.err.println("Failed to load plugin: " + pluginPath);
                }
            }
            
            System.out.println("Application systems initialized successfully");
            
        } catch (Exception e) {
            System.err.println("Error initializing application systems: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
