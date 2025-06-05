package com.labpro.controller;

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
    private void goToParcelManagement() {
        SceneController.switchTo("/view/ParcelManagement.fxml");
    }

    @FXML
    private void goToManCourierController() {
        SceneController.switchTo("/view/ManCourierView.fxml");
    }
}