package com.labpro.controller;

import com.labpro.auth.Admin;
import com.labpro.auth.Courier;
import com.labpro.auth.SessionManager;
import com.labpro.repository.CourierRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {

    @FXML private TextField nameField;
    @FXML private Label errorLabel;

    private CourierRepository courierRepo = new CourierRepository(); // dummy dulu

    @FXML
    private void handleLogin() {
        String name = nameField.getText().trim();
        if (name.equals("Admin")) {
            SessionManager.login(new Admin());
            SceneController.switchTo("/view/AdminDashboard.fxml");
        } else {
            Courier courier = courierRepo.findByName(name);
            if (courier != null) {
                SessionManager.login(courier);
                SceneController.switchTo("/view/CourierDashboard.fxml");
            } else {
                errorLabel.setText("System can't find that name!");
            }
        }
    }

}
