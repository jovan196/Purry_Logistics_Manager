package com.labpro.controller;

import com.labpro.auth.*;
import com.labpro.courier.Courier;
import com.labpro.courier.Gender;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.repository.CourierRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;

public class ProfileController {

    @FXML private Label nameLabel;
    @FXML private Label genderLabel;
    @FXML private Label birthDateLabel;

    @FXML private VBox adminSection;
    @FXML private TextField newCourierNameField;
    @FXML private ComboBox<String> newCourierGenderBox;
    @FXML private DatePicker newCourierBirthDate;

    @FXML
    public void initialize() {
        if (SessionManager.getCurrentUser() instanceof UserCourier) {
            UserCourier userCourier = (UserCourier) SessionManager.getCurrentUser();
            Courier courier = userCourier.getCourier();
            nameLabel.setText(courier.getName());
            genderLabel.setText(courier.getGender().name());
            birthDateLabel.setText(courier.getBirthDate().toString());
        } else if (SessionManager.isAdmin()) {
            nameLabel.setText("ADMIN");
            genderLabel.setText("-");
            birthDateLabel.setText("-");
        }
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
