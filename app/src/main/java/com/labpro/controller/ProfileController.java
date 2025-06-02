//package com.labpro.controller;
//
//import com.labpro.auth.*;
//import com.labpro.courier.Courier;
//import com.labpro.datastore.*;
//import com.labpro.repository.CourierRepository;
//import javafx.fxml.FXML;
//import javafx.scene.control.*;
//import javafx.scene.layout.VBox;
//
//public class ProfileController {
//
//    @FXML private Label nameLabel;
//    @FXML private VBox adminSection;
//    @FXML private TextField newCourierNameField;
//    @FXML private TextField loginCourierField;
//    @FXML private Label errorLabel;
//
//    private final CourierRepository courierRepo;
//
//    public ProfileController(CourierRepository courierRepo) {
//        DataStoreAdapter dataStore = new JSONDataStoreAdapter();
//        this.courierRepo = new CourierRepository(
//                dataStore,
//                "data/courier.json",
//                Courier[].class
//        );
//    }
//
//    @FXML
//    public void initialize() {
//        User currentUser = SessionManager.getCurrentUser();
//        nameLabel.setText("Nama: " + currentUser.getUsername());
//
//        // Hanya tampilkan admin section jika role-nya ADMIN
//        adminSection.setVisible(SessionManager.isAdmin());
//    }
//
//    @FXML
//    private void handleLogout() {
//        SessionManager.logout();
//        SceneController.switchTo("/view/LoginView.fxml");
//    }
//
////    @FXML
////    private void handleCreateCourier() {
////        String name = newCourierNameField.getText().trim();
////        if (name.length() < 3) {
////            errorLabel.setText("Nama kurir harus minimal 3 karakter");
////            return;
////        }
////        if (courierRepo.findByName(name) != null) {
////            errorLabel.setText("Kurir dengan nama ini sudah ada");
////            return;
////        }
////        courierRepo.addCourier(new Courier(name));
////        errorLabel.setText("Kurir berhasil dibuat");
////    }
//
//    @FXML
//    private void handleLoginAsCourier() {
//        String name = loginCourierField.getText().trim();
//        Courier courier = courierRepo.findByName(name);
//        if (courier != null) {
//            SessionManager.login((User) courier);
//            SceneController.switchTo("/view/CourierDashboard.fxml");
//        } else {
//            errorLabel.setText("Kurir tidak ditemukan");
//        }
//    }
//
//    @FXML
//    private void handleGoToDashboard() {
//        if (SessionManager.isAdmin()) {
//            SceneController.switchTo("/view/AdminDashboard.fxml");
//        } else {
//            SceneController.switchTo("/view/CourierDashboard.fxml");
//        }
//
//    }
//}
