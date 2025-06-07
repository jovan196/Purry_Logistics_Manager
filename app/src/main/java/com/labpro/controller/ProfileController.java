package com.labpro.controller;

import java.time.LocalDate;
import java.util.List;

import com.labpro.auth.SessionManager;
import com.labpro.auth.UserCourier;
import com.labpro.courier.Courier;
import com.labpro.courier.Gender;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.repository.CourierRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class ProfileController {

    @FXML private Label nameLabel;
    @FXML private Label genderLabel;
    @FXML private Label birthDateLabel;
    @FXML private VBox adminSection;
    @FXML private TextField newCourierNameField;
    @FXML private TextField loginCourierField;    @FXML private Label errorLabel;
    
    private CourierRepository courierRepository;
    
    @FXML
    public void initialize() {
        courierRepository = new CourierRepository("data/courier.json", new JSONDataStoreAdapter());
        
        if (SessionManager.getCurrentUser() instanceof UserCourier) {
            UserCourier userCourier = (UserCourier) SessionManager.getCurrentUser();
            Courier courier = userCourier.getCourier();
            nameLabel.setText(courier.getName());
            if (genderLabel != null) genderLabel.setText(courier.getGender().name());
            if (birthDateLabel != null) birthDateLabel.setText(courier.getBirthDate().toString());
        } else if (SessionManager.isAdmin()) {
            nameLabel.setText("ADMIN");
            if (genderLabel != null) genderLabel.setText("-");
            if (birthDateLabel != null) birthDateLabel.setText("-");
        }
        
        // Show admin section only for admins
        if (adminSection != null) {
            adminSection.setVisible(SessionManager.isAdmin());
            adminSection.setManaged(SessionManager.isAdmin());
        }
        
        // Clear any error messages
        if (errorLabel != null) {
            errorLabel.setText("");
        }
    }

    @FXML
    private void handleGoToDashboard() {
        if (SessionManager.isAdmin()) {
            SceneController.switchTo("/view/AdminDashboard.fxml");        } else {
            SceneController.switchTo("/view/CourierDashboard.fxml");
        }
    }
    
    @FXML
    private void handleLogout() {
        SessionManager.logout();        SceneController.switchTo("/view/LoginView.fxml");
    }
    
    @FXML
    private void handleCreateCourier() {
        if (!SessionManager.isAdmin()) {
            if (errorLabel != null) {
                errorLabel.setTextFill(javafx.scene.paint.Color.RED);
                errorLabel.setText("Hanya admin yang dapat membuat kurir baru!");
            }
            return;
        }
        
        String courierName = newCourierNameField.getText().trim();
        if (courierName.isEmpty()) {
            if (errorLabel != null) {
                errorLabel.setTextFill(javafx.scene.paint.Color.RED);
                errorLabel.setText("Nama kurir tidak boleh kosong!");
            }
            return;
        }
        
        try {
            // Check if courier with this name already exists
            if (courierRepository.findByName(courierName) != null) {
                if (errorLabel != null) {
                    errorLabel.setTextFill(javafx.scene.paint.Color.RED);
                    errorLabel.setText("Kurir dengan nama '" + courierName + "' sudah ada!");
                }
                return;
            }
            
            // Generate unique ID for new courier
            String courierId = generateCourierId();
            
            // Create new courier with default values
            Courier newCourier = new Courier(
                courierName, 
                Gender.MALE, // Default gender
                LocalDate.now().minusYears(25), // Default age 25
                courierId
            );
            
            // Add to repository
            List<Courier> couriers = courierRepository.findAll();
            couriers.add(newCourier);
            courierRepository.saveAll(couriers);
            
            // Success message
            if (errorLabel != null) {
                errorLabel.setTextFill(javafx.scene.paint.Color.GREEN);
                errorLabel.setText("Kurir '" + courierName + "' berhasil dibuat dengan ID: " + courierId);
            }
            
            // Clear the input field
            newCourierNameField.clear();
            
        } catch (Exception e) {
            if (errorLabel != null) {
                errorLabel.setTextFill(javafx.scene.paint.Color.RED);
                errorLabel.setText("Terjadi kesalahan: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleLoginAsCourier() {
        if (!SessionManager.isAdmin()) {
            if (errorLabel != null) {
                errorLabel.setText("Hanya admin yang dapat login sebagai kurir!");
            }
            return;
        }
        
        String courierName = loginCourierField.getText().trim();
        if (courierName.isEmpty()) {
            if (errorLabel != null) {
                errorLabel.setText("Nama kurir tidak boleh kosong!");
            }
            return;
        }
        
        try {
            Courier courier = courierRepository.findByName(courierName);
            if (courier == null) {
                if (errorLabel != null) {
                    errorLabel.setTextFill(javafx.scene.paint.Color.RED);
                    errorLabel.setText("Kurir dengan nama '" + courierName + "' tidak ditemukan!");
                }
                return;
            }
            
            // Login as the courier
            UserCourier courierUser = new UserCourier(courier);
            SessionManager.login(courierUser);
            
            // Redirect to courier dashboard
            SceneController.switchTo("/view/CourierDashboard.fxml");
            
        } catch (Exception e) {
            if (errorLabel != null) {
                errorLabel.setTextFill(javafx.scene.paint.Color.RED);
                errorLabel.setText("Terjadi kesalahan: " + e.getMessage());
            }
        }
    }
    
    private String generateCourierId() {
        // Generate a unique courier ID based on existing couriers
        List<Courier> existingCouriers = courierRepository.findAll();
        int maxId = 0;
        
        for (Courier courier : existingCouriers) {
            if (courier.getId() != null && courier.getId().startsWith("C")) {
                try {
                    int id = Integer.parseInt(courier.getId().substring(1));
                    maxId = Math.max(maxId, id);
                } catch (NumberFormatException e) {
                    // Ignore invalid IDs
                }
            }
        }
        
        return String.format("C%02d", maxId + 1);
    }

}