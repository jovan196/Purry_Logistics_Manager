package com.labpro.controller;

import com.labpro.auth.Admin;
import com.labpro.auth.SessionManager;
import com.labpro.auth.UserCourier;
import com.labpro.courier.Courier;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.repository.CourierRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField nameField;

    private CourierRepository courierRepository;

    public LoginController() {
        // Init repository saat controller dibuat
        this.courierRepository = new CourierRepository("data/courier.json", new JSONDataStoreAdapter());
    }

    @FXML
    private void handleLogin() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            showAlert("Name Can't Be Empty.");
            return;
        }

        if ("Admin".equalsIgnoreCase(name)) {
            Admin admin = new Admin();
            SessionManager.login(admin);
            showAlert("Successfully Logged In. Hello there, Admin!");
            SceneController.switchTo("/view/AdminDashboard.fxml");
        } else {
            Courier courier = courierRepository.findByName(name);
            if (courier != null) {
                UserCourier courierUser = new UserCourier(courier);
                SessionManager.login(courierUser);
                showAlert("Successfully Logged In. Hello there, " + courier.getName() + "!");
                SceneController.switchTo("/view/CourierDashboard.fxml");
            } else {
                showAlert("Sorry, We Couldn't Find That Name.");
            }
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Login");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
