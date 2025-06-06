package com.labpro.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneController {
    private static Stage mainStage;

    public static void setStage(Stage stage) {
        mainStage = stage;
    }
    
    public static void setPrimaryStage(Stage stage) {
        mainStage = stage;
    }

    public static void switchTo(String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(SceneController.class.getResource(fxmlPath));

            // Buat tiap scene baru dengan ukuran mengikuti stage saat ini
            Scene scene = new Scene(root, mainStage.getWidth(), mainStage.getHeight());

            mainStage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static Stage getPrimaryStage() {
        return mainStage;
    }
}
