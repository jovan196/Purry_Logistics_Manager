package com.labpro.controller;

import com.labpro.auth.*;
import com.labpro.courier.Courier;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import javafx.scene.shape.Circle;
import com.labpro.repository.CourierRepository;
import com.labpro.datastore.JSONDataStoreAdapter;
import java.io.File;

public class ProfileController {

    @FXML private Label nameLabel;
    @FXML private Label genderLabel;
    @FXML private Label birthDateLabel;
    @FXML private ImageView profileImageView;
    @FXML private Button changePhotoButton;
    private CourierRepository courierRepository;

    @FXML
    public void initialize() {
        if (SessionManager.getCurrentUser() instanceof UserCourier) {
            UserCourier userCourier = (UserCourier) SessionManager.getCurrentUser();
            Courier courier = userCourier.getCourier();
            nameLabel.setText(courier.getName());
            genderLabel.setText(courier.getGender().name());
            birthDateLabel.setText(courier.getBirthDate().toString());
            // Tampilkan foto profil lingkaran
            if (profileImageView != null) {
                Image img = courier.getFotoProfil();
                profileImageView.setImage(img);
                double radius = 60;
                profileImageView.setFitWidth(radius * 2);
                profileImageView.setFitHeight(radius * 2);
                profileImageView.setPreserveRatio(false);
                Circle clip = new Circle(radius, radius, radius);
                profileImageView.setClip(clip);
            }
            // Enable tombol ganti foto hanya untuk courier
            if (changePhotoButton != null) {
                changePhotoButton.setDisable(false);
            }
        } else if (SessionManager.isAdmin()) {
            nameLabel.setText("ADMIN");
            genderLabel.setText("-");
            birthDateLabel.setText("-");
            if (changePhotoButton != null) changePhotoButton.setDisable(true);
        }
        courierRepository = new CourierRepository("data/courier.json", new JSONDataStoreAdapter());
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

    @FXML
    private void handleChangePhoto() {
        if (!(SessionManager.getCurrentUser() instanceof UserCourier)) return;
        UserCourier userCourier = (UserCourier) SessionManager.getCurrentUser();
        Courier courier = userCourier.getCourier();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Foto Profil");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        File selectedFile = fileChooser.showOpenDialog(profileImageView.getScene().getWindow());
        if (selectedFile != null) {
            String absolutePath = selectedFile.getAbsolutePath();
            courier.setFotoProfilPath(absolutePath);
            profileImageView.setImage(new Image("file:" + absolutePath));
            // Simpan ke repository
            var allCouriers = courierRepository.findAll();
            for (int i = 0; i < allCouriers.size(); i++) {
                if (allCouriers.get(i).getId().equals(courier.getId())) {
                    allCouriers.set(i, courier);
                    break;
                }
            }
            courierRepository.saveAll(allCouriers);
        }
    }

}
