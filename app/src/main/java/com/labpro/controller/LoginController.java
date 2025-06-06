package com.labpro.controller;

import com.labpro.auth.Admin;
import com.labpro.auth.*;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.courier.Courier;
import com.labpro.repository.CourierRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class LoginController {

    @FXML
    private TextField nameField;

    @FXML
    private ImageView logoImageView;  // Tambahan untuk ImageView

    private CourierRepository courierRepository;

    public LoginController() {
        // Init repository saat controller dibuat
        this.courierRepository = new CourierRepository("data/courier.json", new JSONDataStoreAdapter());
    }

    @FXML
    public void initialize() {
        try {
            Image logoImage = new Image(getClass().getResourceAsStream("/assets/Perry.png"));
            logoImageView.setImage(logoImage);
        } catch (Exception e) {
            System.out.println("Logo image not found.");
        }
    }

    @FXML
    private void handleLogin() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            showAlert("Name Can't Be Empty.");
            return;
        }

        if (name.equals("Admin")) {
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
