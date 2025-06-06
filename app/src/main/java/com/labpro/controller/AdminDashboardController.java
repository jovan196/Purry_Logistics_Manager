package com.labpro.controller;

import com.labpro.auth.SessionManager;
import com.labpro.clock.Clock;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class AdminDashboardController {
    @FXML
    private Label clockLabel;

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
    private void goToManCourierController() {
        SceneController.switchTo("/view/ManCourierView.fxml");
    }

    @FXML
    public void initialize() {
        clockListener = () -> Platform.runLater(() -> clockLabel.setText(Clock.getInstance().getCurrentTime()));
        Clock.getInstance().addListener(clockListener);
        clockLabel.setText(Clock.getInstance().getCurrentTime());
    }

    // Optional: panggil ini saat scene di-unload atau logout
    public void cleanup() {
        if (clockListener != null) {
            Clock.getInstance().removeListener(clockListener);
        }
    }
}