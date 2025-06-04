package com.labpro.controller;

import javafx.scene.control.Alert;
import com.labpro.auth.SessionManager;
import javafx.fxml.FXML;

public class AdminDashboardController {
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
    private void goToShipment(){
        SceneController.switchTo("/view/ShipmentDashboard.fxml");
    }

    @FXML
    private void goToShipmentTracker(){
        SceneController.switchTo("/view/TrackingDashboard.fxml");
    }
}
