package com.labpro.controller;

import com.labpro.auth.SessionManager;

import javafx.fxml.FXML;

public class CourierDashboardController {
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
}