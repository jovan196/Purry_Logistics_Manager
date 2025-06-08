package com.labpro.controller;

import com.labpro.auth.*;
import com.labpro.courier.Courier;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import javafx.scene.shape.Circle;
import javafx.scene.layout.VBox;
import com.labpro.repository.CourierRepository;
import com.labpro.datastore.JSONDataStoreAdapter;
import java.io.File;

public class ProfileController {

    @FXML private Label nameLabel;
    @FXML private Label genderLabel;
    @FXML private Label birthDateLabel;
    @FXML private ImageView profileImageView;
    @FXML private Button changePhotoButton;
    @FXML private Button deletePhotoButton;
    @FXML private VBox photoBox;
    private CourierRepository courierRepository;
    private static final String DEFAULT_PHOTO_PATH = "/assets/DefaultProfile.png";

    @FXML
    public void initialize() {
        boolean isCourier = SessionManager.getCurrentUser() instanceof UserCourier;
        boolean isAdmin = SessionManager.isAdmin();
        if (isCourier) {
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
            // Tampilkan/hide tombol hapus foto sesuai status foto
            if (deletePhotoButton != null) {
                boolean isDefault = courier.getFotoProfilPath().equals(DEFAULT_PHOTO_PATH);
                deletePhotoButton.setVisible(!isDefault);
                deletePhotoButton.setManaged(!isDefault);
            }
            if (changePhotoButton != null) {
                changePhotoButton.setDisable(false);
                changePhotoButton.setVisible(true);
                changePhotoButton.setManaged(true);
            }
        } else if (isAdmin) {
            nameLabel.setText("ADMIN");
            genderLabel.setText("-");
            birthDateLabel.setText("-");
            // Sembunyikan box foto dan tombol untuk admin
            if (photoBox != null) {
                photoBox.setVisible(false);
                photoBox.setManaged(false);
            }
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
    private void handleDeletePhoto() {
        if (!(SessionManager.getCurrentUser() instanceof UserCourier)) return;
        UserCourier userCourier = (UserCourier) SessionManager.getCurrentUser();
        Courier courier = userCourier.getCourier();
        courier.setFotoProfilPath(DEFAULT_PHOTO_PATH);
        profileImageView.setImage(courier.getFotoProfil());
        // Sembunyikan tombol hapus
        if (deletePhotoButton != null) {
            deletePhotoButton.setVisible(false);
            deletePhotoButton.setManaged(false);
        }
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
            // Tampilkan tombol hapus foto
            if (deletePhotoButton != null) {
                deletePhotoButton.setVisible(true);
                deletePhotoButton.setManaged(true);
            }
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
