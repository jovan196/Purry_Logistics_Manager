package com.labpro.controller;

import com.labpro.auth.SessionManager;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.courier.Courier;
import com.labpro.repository.CourierRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class ProfileController {

    @FXML
    private Label nameLabel;

    @FXML
    private Label genderLabel;

    @FXML
    private Label birthDateLabel;

    private CourierRepository courierRepository;

    public ProfileController() {
        this.courierRepository = new CourierRepository("data/courier.json", new JSONDataStoreAdapter());
    }

    public void loadProfile(String name) {
        Courier courier = courierRepository.findByName(name);
        if (courier != null) {
            nameLabel.setText(courier.getName());
            genderLabel.setText(courier.getGender().name());
            birthDateLabel.setText(courier.getBirthDate().toString());
        } else {
            showAlert("Kurir tidak ditemukan.");
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Profile");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleGoToDashboard() {
        if (SessionManager.isAdmin()) {
            SceneController.switchTo("/view/AdminDashboard.fxml");
        } else {
            SceneController.switchTo("/view/CourierDashboard.fxml");
        }

    }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        SceneController.switchTo("/view/LoginView.fxml");
    }
}
