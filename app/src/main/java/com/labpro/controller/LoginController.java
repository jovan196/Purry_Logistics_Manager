package com.labpro.controller;

import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.courier.Courier;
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
            showAlert("Nama tidak boleh kosong.");
            return;
        }

        if (name.equals("Admin")) {
            showAlert("Login berhasil. Selamat datang, Admin!");
            SceneController.switchTo("/view/AdminDashboard.fxml");
        } else {
            Courier courier = courierRepository.findByName(name);
            if (courier != null) {
                showAlert("Login berhasil. Selamat datang, " + courier.getName() + "!");
                SceneController.switchTo("/view/CourierDashboard.fxml");
            } else {
                showAlert("Kurir tidak ditemukan.");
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
