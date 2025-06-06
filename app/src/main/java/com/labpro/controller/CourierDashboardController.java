package com.labpro.controller;

import com.labpro.auth.SessionManager;
import com.labpro.auth.UserCourier;
import com.labpro.courier.Courier;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.pengiriman.StatusPengiriman;
import com.labpro.repository.PengirimanRepository;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.labpro.clock.Clock;

import java.time.LocalDateTime;
import java.util.List;

public class CourierDashboardController {
    @FXML private TableView<Pengiriman> pengirimanTable;
    @FXML private TableColumn<Pengiriman, String> idColumn;
    @FXML private TableColumn<Pengiriman, String> penerimaColumn;
    @FXML private TableColumn<Pengiriman, String> telpColumn;
    @FXML private TableColumn<Pengiriman, String> tujuanColumn;
    @FXML private TableColumn<Pengiriman, StatusPengiriman> statusColumn;
    @FXML private Label clockLabel;

    private PengirimanRepository pengirimanRepository;
    // private Clock clock;

    @FXML
    public void initialize() {
        pengirimanRepository = new PengirimanRepository("data/pengiriman.json", new JSONDataStoreAdapter());
        pengirimanTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        idColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getIdPengiriman())
        );
        penerimaColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getNamaPenerima())
        );
        telpColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getNoTelpPenerima())
        );
        tujuanColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTujuan())
        );
        statusColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getStatus())
        );
        statusColumn.setCellFactory(column -> new TableCell<>() {
            private final ComboBox<StatusPengiriman> statusComboBox = new ComboBox<>();

            {
                statusComboBox.getItems().addAll(
                        StatusPengiriman.MENUNGGU_KURIR,
                        StatusPengiriman.DIKIRIM,
                        StatusPengiriman.TIBA_DI_TUJUAN,
                        StatusPengiriman.GAGAL
                );

                statusComboBox.setOnAction(event -> {
                    Pengiriman pengiriman = getTableView().getItems().get(getIndex());
                    StatusPengiriman selectedStatus = statusComboBox.getValue();
                    pengiriman.setStatus(selectedStatus);
                    pengiriman.setTanggalDiperbarui(LocalDateTime.now());

                    List<Pengiriman> all = pengirimanRepository.findAll();
                    for (Pengiriman p : all) {
                        if (p.getIdPengiriman().equals(pengiriman.getIdPengiriman())) {
                            p.setStatus(selectedStatus);
                            p.setTanggalDiperbarui(LocalDateTime.now());
                        }
                    }
                    pengirimanRepository.saveAll(all);
                    showAlert("Status pengiriman berhasil diperbarui ke: " + selectedStatus);
                });
            }

            @Override
            protected void updateItem(StatusPengiriman item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    statusComboBox.setValue(item);
                    setGraphic(statusComboBox);
                }
            }
        });
        loadPengirimanForCourier();

        Clock.getInstance().addListener(() -> Platform.runLater(() -> clockLabel.setText(Clock.getInstance().getCurrentTime())));
        clockLabel.setText(Clock.getInstance().getCurrentTime());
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

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}