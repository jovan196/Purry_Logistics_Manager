//package com.labpro.controller;
//
//import com.labpro.auth.*;
//import com.labpro.courier.Courier;
//import com.labpro.repository.CourierRepository;
//import javafx.fxml.FXML;
//import javafx.scene.control.*;
//
//public class LoginController {
//
//    @FXML private TextField nameField;
//    @FXML private Label errorLabel;
//
//    private CourierRepository courierRepo;
//
//    public LoginController() {
//        // wajib kosong supaya FXML Loader tidak error
//    }
//
//    // Setter injection
//    public void setCourierRepo(CourierRepository courierRepo) {
//        this.courierRepo = courierRepo;
//    }
//
//    @FXML
//    private void handleLogin() {
//        String name = nameField.getText().trim();
//
//        if (name.isEmpty()) {
//            errorLabel.setText("Please enter your name.");
//            return;
//        }
//
//        if (name.equalsIgnoreCase("Admin")) {
//            SessionManager.login(new Admin());
//            SceneController.switchTo("/view/AdminDashboard.fxml");
//        } else {
//            Courier courier = courierRepo.findByName(name);
//            if (courier != null) {
//                SessionManager.login((User) courier);
//                SceneController.switchTo("/view/CourierDashboard.fxml");
//            } else {
//                errorLabel.setText("System can't find that name!");
//            }
//        }
//    }
//}