package com.labpro.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.labpro.auth.SessionManager;
import com.labpro.auth.UserCourier;
import com.labpro.clock.Clock;
import com.labpro.courier.Courier;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.pengiriman.StatusPengiriman;
import com.labpro.repository.PengirimanRepository;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class CourierDashboardController {
    @FXML private TableView<Pengiriman> pengirimanTable;
    @FXML private TableColumn<Pengiriman, String> idColumn;
    @FXML private TableColumn<Pengiriman, String> penerimaColumn;
    @FXML private TableColumn<Pengiriman, String> telpColumn;
    @FXML private TableColumn<Pengiriman, String> tujuanColumn;
    @FXML private TableColumn<Pengiriman, StatusPengiriman> statusColumn;

    @FXML private TableView<Pengiriman> availableTable;
    @FXML private TableColumn<Pengiriman, String> idAvailableColumn;
    @FXML private TableColumn<Pengiriman, String> penerimaAvailableColumn;
    @FXML private TableColumn<Pengiriman, String> telpAvailableColumn;
    @FXML private TableColumn<Pengiriman, String> tujuanAvailableColumn;
    @FXML private TableColumn<Pengiriman, Void> actionAvailableColumn;

    @FXML private Label clockLabel;

    private PengirimanRepository pengirimanRepository;
    // private Clock clock;

    private Courier currentCourier;    @FXML
    public void initialize() {
        pengirimanRepository = PengirimanRepository.getInstance();
        pengirimanTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        availableTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        if (SessionManager.getCurrentUser() instanceof UserCourier) {
            UserCourier userCourier = (UserCourier) SessionManager.getCurrentUser();
            currentCourier = userCourier.getCourier();
        }

        setupMainTable();
        setupAvailableTable();

        loadPengirimanForCourier();
        loadAvailablePengiriman();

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

                        getTableView().refresh();

                    } else {
                        statusComboBox.setValue(currentStatus);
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
                    statusComboBox.getItems().clear();
                    statusComboBox.getItems().addAll(availableStatuses);
                    statusComboBox.setValue(item);
                    setGraphic(statusComboBox);
                }
            }
        });
    }

    private void setupAvailableTable() {
        idAvailableColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getIdPengiriman()));
        penerimaAvailableColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNamaPenerima()));
        telpAvailableColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNoTelpPenerima()));
        tujuanAvailableColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTujuan()));

        actionAvailableColumn.setCellFactory(column -> new TableCell<>() {
            private final Button ambilButton = new Button("Ambil");

            {
                ambilButton.setOnAction(event -> {
                    Pengiriman pengiriman = getTableView().getItems().get(getIndex());

                    // Assign kurir + update status
                    pengiriman.setIdCourier(currentCourier.getId());
                    pengiriman.setStatus(StatusPengiriman.DIKIRIM);
                    pengiriman.setTanggalDiperbarui(LocalDateTime.now());

                    // Update repository
                    List<Pengiriman> all = pengirimanRepository.findAll();
                    for (Pengiriman p : all) {
                        if (p.getIdPengiriman().equals(pengiriman.getIdPengiriman())) {
                            p.setIdCourier(currentCourier.getId());
                            p.setStatus(StatusPengiriman.DIKIRIM);
                            p.setTanggalDiperbarui(LocalDateTime.now());
                        }
                    }
                    pengirimanRepository.saveAll(all);

                    loadPengirimanForCourier();
                    loadAvailablePengiriman();
                    showAlert("Pengiriman berhasil diambil!");
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : ambilButton);
            }
        });
    }

    private void loadPengirimanForCourier() {
        ObservableList<Pengiriman> ongoingPengiriman = FXCollections.observableArrayList();
        ObservableList<Pengiriman> availablePengiriman = FXCollections.observableArrayList();

        List<Pengiriman> semuaPengiriman = pengirimanRepository.findAll();

        if (SessionManager.getCurrentUser() instanceof UserCourier) {
            UserCourier userCourier = (UserCourier) SessionManager.getCurrentUser();
            Courier courier = userCourier.getCourier();

            for (Pengiriman pengiriman : semuaPengiriman) {
                if (pengiriman.getIdCourier() != null &&
                        pengiriman.getIdCourier().equals(courier.getId()) &&
                        pengiriman.getStatus() == StatusPengiriman.DIKIRIM)
                {
                    ongoingPengiriman.add(pengiriman);
                }
            }
        }

        for (Pengiriman pengiriman : semuaPengiriman) {
            if (pengiriman.getIdCourier() == null && pengiriman.getStatus() == StatusPengiriman.MENUNGGU_KURIR) {
                availablePengiriman.add(pengiriman);
            }
        }

        pengirimanTable.setItems(ongoingPengiriman);
        availableTable.setItems(availablePengiriman);
    }


    private void loadAvailablePengiriman() {
        ObservableList<Pengiriman> observablePengiriman = FXCollections.observableArrayList();

        List<Pengiriman> semuaPengiriman = pengirimanRepository.findAll();
        for (Pengiriman pengiriman : semuaPengiriman) {
            if (pengiriman.getStatus() == StatusPengiriman.MENUNGGU_KURIR && pengiriman.getIdCourier() == null) {
                observablePengiriman.add(pengiriman);
            }
        }
        availableTable.setItems(observablePengiriman);
    }

    private boolean isValidStatusTransition(StatusPengiriman current, StatusPengiriman next) {
        if (current == next) return true;
        if (current == StatusPengiriman.DIKIRIM) {
            return next == StatusPengiriman.TIBA_DI_TUJUAN || next == StatusPengiriman.GAGAL;
        } else {
            return false;
        }
    }

    private List<StatusPengiriman> getAvailableStatuses(StatusPengiriman currentStatus) {
        List<StatusPengiriman> availableStatuses = new ArrayList<>();
        availableStatuses.add(currentStatus);
        if (currentStatus == StatusPengiriman.MENUNGGU_KURIR) {
            availableStatuses.add(StatusPengiriman.DIKIRIM);
        } else if (currentStatus == StatusPengiriman.DIKIRIM) {
            availableStatuses.add(StatusPengiriman.TIBA_DI_TUJUAN);
            availableStatuses.add(StatusPengiriman.GAGAL);
        }
        return availableStatuses;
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