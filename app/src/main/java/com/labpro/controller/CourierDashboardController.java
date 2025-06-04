package com.labpro.controller;

import com.labpro.auth.SessionManager;
import com.labpro.auth.UserCourier;
import com.labpro.courier.Courier;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.pengiriman.StatusPengiriman;
import com.labpro.repository.PengirimanRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDateTime;
import java.util.List;

public class CourierDashboardController {
    @FXML private TableView<Pengiriman> pengirimanTable;
    @FXML private TableColumn<Pengiriman, String> idColumn;
    @FXML private TableColumn<Pengiriman, String> tujuanColumn;
    @FXML private TableColumn<Pengiriman, String> statusColumn;

    private PengirimanRepository pengirimanRepository;

    @FXML
    public void initialize() {
        pengirimanRepository = new PengirimanRepository("data/pengiriman.json", new JSONDataStoreAdapter());
        idColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getIdPengiriman())
        );
        tujuanColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTujuan())
        );
        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus().name())
        );
        loadPengirimanForCourier();
    }

    private void loadPengirimanForCourier() {
        ObservableList<Pengiriman> observablePengiriman = FXCollections.observableArrayList();

        if (SessionManager.getCurrentUser() instanceof UserCourier) {
            UserCourier userCourier = (UserCourier) SessionManager.getCurrentUser();
            Courier courier = userCourier.getCourier();
            List<Pengiriman> semuaPengiriman = pengirimanRepository.findAll();

            for (Pengiriman pengiriman : semuaPengiriman) {
                if (pengiriman.getIdCourier() != null &&
                        pengiriman.getIdCourier().equals(courier.getId()) &&
                        !pengiriman.getStatus().isFinal()) {
                    observablePengiriman.add(pengiriman);
                }
            }
        }

        pengirimanTable.setItems(observablePengiriman);
    }

    @FXML
    private void handleUpdateStatus() {
        Pengiriman selected = pengirimanTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Pilih pengiriman terlebih dahulu");
            return;
        }

        StatusPengiriman nextStatus = selected.getStatus().getNext();
        if (nextStatus == null) {
            showAlert("Status sudah final, tidak bisa di-update lagi.");
            return;
        }

        selected.setStatus(nextStatus);
        selected.setTanggalDiperbarui(LocalDateTime.now());

        List<Pengiriman> all = pengirimanRepository.findAll();
        for (Pengiriman p : all) {
            if (p.getIdPengiriman().equals(selected.getIdPengiriman())) {
                p.setStatus(nextStatus);
                p.setTanggalDiperbarui(LocalDateTime.now());
            }
        }
        pengirimanRepository.saveAll(all);
        loadPengirimanForCourier();

        showAlert("Status pengiriman berhasil di-update menjadi: " + nextStatus);
    }

    @FXML
    private void goToProfile() {
        SceneController.switchTo("/view/ProfileView.fxml");
    }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        SceneController.switchTo("/view/LoginView.fxml");
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
