package com.labpro.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.labpro.auth.SessionManager;
import com.labpro.auth.UserCourier;
import com.labpro.clock.Clock;
import com.labpro.courier.Courier;
import com.labpro.pengiriman.LogStatus;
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

public class CourierDashboardController {

    @FXML private TableView<Pengiriman> pengirimanTable;
    @FXML private TableColumn<Pengiriman, String> idColumn;
    @FXML private TableColumn<Pengiriman, String> penerimaColumn;
    @FXML private TableColumn<Pengiriman, String> telpColumn;
    @FXML private TableColumn<Pengiriman, String> tujuanColumn;
    @FXML private TableColumn<Pengiriman, StatusPengiriman> statusColumn;
    @FXML private Label clockLabel;

    private PengirimanRepository pengirimanRepository;
    private Courier currentCourier;

    @FXML
    public void initialize() {
        pengirimanRepository = PengirimanRepository.getInstance();
        pengirimanTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        if (SessionManager.getCurrentUser() instanceof UserCourier) {
            UserCourier userCourier = (UserCourier) SessionManager.getCurrentUser();
            currentCourier = userCourier.getCourier();
        }

        setupMainTable();
        loadPengirimanForCourier();

        Clock.getInstance().addListener(() -> Platform.runLater(() -> clockLabel.setText(Clock.getInstance().getCurrentTime())));
        clockLabel.setText(Clock.getInstance().getCurrentTime());
    }

    private void setupMainTable() {
        idColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getIdPengiriman()));
        penerimaColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNamaPenerima()));
        telpColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNoTelpPenerima()));
        tujuanColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTujuan()));
        statusColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().getStatus()));

        statusColumn.setCellFactory(column -> new TableCell<>() {
            private final ComboBox<StatusPengiriman> statusComboBox = new ComboBox<>();

            {
                statusComboBox.setOnAction(event -> {
                    Pengiriman pengiriman = getTableView().getItems().get(getIndex());
                    StatusPengiriman currentStatus = pengiriman.getStatus();
                    StatusPengiriman selectedStatus = statusComboBox.getValue();

                    if (isValidStatusTransition(currentStatus, selectedStatus)) {
                        updatePengirimanStatus(pengiriman, selectedStatus);
                        pengirimanTable.refresh();
                    } else {
                        statusComboBox.setValue(currentStatus);
                        showAlert("Transisi status tidak valid.");
                    }
                });
            }

            @Override
            protected void updateItem(StatusPengiriman item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    List<StatusPengiriman> availableStatuses = getAvailableStatuses(item);
                    statusComboBox.getItems().setAll(availableStatuses);
                    statusComboBox.setValue(item);
                    setGraphic(statusComboBox);
                }
            }
        });
    }

    private void updatePengirimanStatus(Pengiriman pengiriman, StatusPengiriman newStatus) {
        pengiriman.setStatus(newStatus);
        pengiriman.setTanggalDiperbarui(LocalDateTime.now());

        if (pengiriman.getLogStatus() == null) {
            pengiriman.setLogStatus(new ArrayList<>());
        }
        LogStatus log = createLog(newStatus);
        pengiriman.getLogStatus().add(log);

        // Simpan cukup sekali: seluruh item table sudah merepresentasikan data aktual
        pengirimanRepository.saveAll(pengirimanTable.getItems());
    }

    private LogStatus createLog(StatusPengiriman status) {
        String message = switch (status) {
            case MENUNGGU_KONFIRMASI -> "Pengiriman berhasil dibuat dan menunggu konfirmasi dari admin.";
            case DIPROSES -> "Pengiriman sedang diproses oleh sistem.";
            case MENUNGGU_KURIR -> "Pengiriman menunggu diambil oleh kurir.";
            case DIKIRIM -> "Pengiriman sedang dikirim oleh kurir.";
            case TIBA_DI_TUJUAN -> "Pengiriman telah sampai di tujuan.";
            case GAGAL -> "Pengiriman gagal terkirim.";
        };
        return new LogStatus(LocalDateTime.now(), status, message);
    }

    private void loadPengirimanForCourier() {
        ObservableList<Pengiriman> pengirimanList = FXCollections.observableArrayList();
        List<Pengiriman> semuaPengiriman = pengirimanRepository.findAll();

        for (Pengiriman pengiriman : semuaPengiriman) {
            if (pengiriman.getIdCourier() != null && pengiriman.getIdCourier().equals(currentCourier.getId())) {
                pengirimanList.add(pengiriman);
            }
        }
        pengirimanTable.setItems(pengirimanList);
    }

    private boolean isValidStatusTransition(StatusPengiriman current, StatusPengiriman next) {
        if (current == next) return true;
        return switch (current) {
            case MENUNGGU_KONFIRMASI -> next == StatusPengiriman.DIPROSES;
            case DIPROSES -> next == StatusPengiriman.MENUNGGU_KURIR;
            case MENUNGGU_KURIR -> next == StatusPengiriman.DIKIRIM;
            case DIKIRIM -> next == StatusPengiriman.TIBA_DI_TUJUAN || next == StatusPengiriman.GAGAL;
            default -> false;
        };
    }

    private List<StatusPengiriman> getAvailableStatuses(StatusPengiriman currentStatus) {
        List<StatusPengiriman> availableStatuses = new ArrayList<>();
        availableStatuses.add(currentStatus);
        switch (currentStatus) {
            case MENUNGGU_KONFIRMASI -> availableStatuses.add(StatusPengiriman.DIPROSES);
            case DIPROSES -> availableStatuses.add(StatusPengiriman.MENUNGGU_KURIR);
            case MENUNGGU_KURIR -> availableStatuses.add(StatusPengiriman.DIKIRIM);
            case DIKIRIM -> {
                availableStatuses.add(StatusPengiriman.TIBA_DI_TUJUAN);
                availableStatuses.add(StatusPengiriman.GAGAL);
            }
            default -> {}
        }
        return availableStatuses;
    }

    @FXML
    private void goToProfile() {
        SceneController.switchTo("/view/ProfileView.fxml");
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}