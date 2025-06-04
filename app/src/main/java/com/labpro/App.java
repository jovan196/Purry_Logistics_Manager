package com.labpro;

import com.labpro.controller.SceneController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        SceneController.setStage(stage);
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/LoginView.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setScene(scene);
        stage.setTitle("OWLMS");
        stage.setMaximized(true); // Supaya layar 100% di desktop
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
