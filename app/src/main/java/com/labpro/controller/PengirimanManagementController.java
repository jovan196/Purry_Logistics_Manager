package com.labpro.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.labpro.auth.SessionManager;
import com.labpro.auth.UserCourier;
import com.labpro.courier.Courier;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.pengiriman.StatusPengiriman;
import com.labpro.pengiriman.TrackingPengiriman;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.PengirimanRepository;
import com.labpro.repository.TrackingPengirimanRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class PengirimanManagementController {
    
    @FXML private TextField idField;
    @FXML private TextField tujuanField;
    @FXML private ComboBox<Pengiriman.TipePengiriman> tipeCombo;
    @FXML private TextField pengirimField;
    @FXML private TextField telpPengirimField;
    @FXML private TextField penerimaField;
    @FXML private TextField telpPenerimaField;
    @FXML private ComboBox<String> courierCombo;
    @FXML private Button saveButton;
    @FXML private Label statusLabel;
    
    @FXML private TableView<Pengiriman> pengirimanTable;
    @FXML private TableColumn<Pengiriman, String> idColumn;
    @FXML private TableColumn<Pengiriman, String> tujuanColumn;
    @FXML private TableColumn<Pengiriman, String> statusColumn;
    @FXML private TableColumn<Pengiriman, String> tipeColumn;
    @FXML private TableColumn<Pengiriman, String> pengirimColumn;
    @FXML private TableColumn<Pengiriman, String> penerimaColumn;
    @FXML private TableColumn<Pengiriman, String> courierColumn;
    @FXML private TableColumn<Pengiriman, Void> actionColumn;
    
    private final PengirimanRepository pengirimanRepository;
    private final CourierRepository courierRepository;
    private final TrackingPengirimanRepository trackingRepository;
    private ObservableList<Pengiriman> pengirimanList;
    private Pengiriman currentEditingPengiriman = null;

    public PengirimanManagementController() {
        this.pengirimanRepository = new PengirimanRepository("data/pengiriman.json", new JSONDataStoreAdapter());
        this.courierRepository = new CourierRepository("data/courier.json", new JSONDataStoreAdapter());
        this.trackingRepository = new TrackingPengirimanRepository("data/tracking.json", new JSONDataStoreAdapter());
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        setupComboBoxes();
        loadPengiriman();
        loadCourierComboBox();
    }
    
    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("idPengiriman"));
        tujuanColumn.setCellValueFactory(new PropertyValueFactory<>("tujuan"));
        statusColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getStatus().name()));
        tipeColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getTipe().name()));
        pengirimColumn.setCellValueFactory(new PropertyValueFactory<>("namaPengirim"));
        penerimaColumn.setCellValueFactory(new PropertyValueFactory<>("namaPenerima"));
        courierColumn.setCellValueFactory(new PropertyValueFactory<>("idCourier"));
        
        setupActionColumn();
    }
    
    private void setupComboBoxes() {
        tipeCombo.setItems(FXCollections.observableArrayList(Pengiriman.TipePengiriman.values()));
    }
    
    private void setupActionColumn() {
        actionColumn.setCellFactory(param -> new TableCell<Pengiriman, Void>() {
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Hapus");
            private final Button updateStatusButton = new Button("Update Status");

            {
                editButton.setOnAction(event -> {
                    Pengiriman pengiriman = getTableView().getItems().get(getIndex());
                    editPengiriman(pengiriman);
                });

                deleteButton.setOnAction(event -> {
                    Pengiriman pengiriman = getTableView().getItems().get(getIndex());
                    deletePengiriman(pengiriman);
                });
                
                updateStatusButton.setOnAction(event -> {
                    Pengiriman pengiriman = getTableView().getItems().get(getIndex());
                    updateStatus(pengiriman);
                });

                editButton.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 10px;");
                deleteButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-size: 10px;");
                updateStatusButton.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-size: 10px;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox(5);
                    if (SessionManager.isAdmin()) {
                        hbox.getChildren().addAll(editButton, deleteButton, updateStatusButton);
                    } else if (SessionManager.isCourier()) {
                        // Courier can only update status of their own shipments
                        Pengiriman pengiriman = getTableView().getItems().get(getIndex());
                        if (SessionManager.getCurrentUser() instanceof UserCourier) {
                            UserCourier userCourier = (UserCourier) SessionManager.getCurrentUser();
                            if (pengiriman.getIdCourier().equals(userCourier.getCourier().getId())) {
                                hbox.getChildren().add(updateStatusButton);
                            }
                        }
                    }
                    setGraphic(hbox);
                }
            }
        });
    }

    private void loadPengiriman() {
        List<Pengiriman> pengirimans = pengirimanRepository.findAll();
        
        // Filter based on user role
        if (SessionManager.isCourier() && SessionManager.getCurrentUser() instanceof UserCourier) {
            UserCourier userCourier = (UserCourier) SessionManager.getCurrentUser();
            String courierId = userCourier.getCourier().getId();
            pengirimans = pengirimans.stream()
                    .filter(p -> p.getIdCourier().equals(courierId))
                    .toList();
        }
        
        pengirimanList = FXCollections.observableArrayList(pengirimans);
        pengirimanTable.setItems(pengirimanList);
    }
    
    private void loadCourierComboBox() {
        List<Courier> couriers = courierRepository.findAll();
        ObservableList<String> courierIds = FXCollections.observableArrayList();
        for (Courier courier : couriers) {
            courierIds.add(courier.getId());
        }
        courierCombo.setItems(courierIds);
    }

    @FXML
    private void handleSave() {
        try {
            String id = idField.getText().trim();
            String tujuan = tujuanField.getText().trim();
            Pengiriman.TipePengiriman tipe = tipeCombo.getValue();
            String pengirim = pengirimField.getText().trim();
            String telpPengirim = telpPengirimField.getText().trim();
            String penerima = penerimaField.getText().trim();
            String telpPenerima = telpPenerimaField.getText().trim();
            String courierId = courierCombo.getValue();

            // Validation
            if (id.isEmpty() || tujuan.isEmpty() || tipe == null || pengirim.isEmpty() || 
                telpPengirim.isEmpty() || penerima.isEmpty() || telpPenerima.isEmpty() || courierId == null) {
                showStatus("Semua field harus diisi!", true);
                return;
            }

            List<Pengiriman> pengirimans = pengirimanRepository.findAll();

            if (currentEditingPengiriman == null) {
                // Adding new pengiriman
                boolean idExists = pengirimans.stream().anyMatch(p -> p.getIdPengiriman().equalsIgnoreCase(id));
                if (idExists) {
                    showStatus("ID pengiriman sudah ada!", true);
                    return;
                }

                Pengiriman newPengiriman = new Pengiriman(id, tujuan, tipe, pengirim, telpPengirim, penerima, telpPenerima, courierId);
                pengirimans.add(newPengiriman);
                showStatus("Pengiriman berhasil ditambahkan!", false);
                
                // Add initial tracking log
                TrackingPengiriman tracking = new TrackingPengiriman(
                    "TRK" + System.currentTimeMillis(),
                    id,
                    LocalDateTime.now(),
                    "Pengiriman dibuat dengan status: " + newPengiriman.getStatus().name(),
                    "System"
                );
                trackingRepository.save(tracking);
                
            } else {
                // Editing existing pengiriman
                currentEditingPengiriman.setTujuan(tujuan);
                currentEditingPengiriman.setTipe(tipe);
                showStatus("Pengiriman berhasil diperbarui!", false);
            }

            pengirimanRepository.saveAll(pengirimans);
            clearForm();
            loadPengiriman();

        } catch (Exception e) {
            showStatus("Terjadi kesalahan: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleCancel() {
        clearForm();
    }
    
    @FXML
    private void refreshList() {
        loadPengiriman();
    }
    
    @FXML
    private void goBack() {
        if (SessionManager.isAdmin()) {
            SceneController.switchTo("/view/AdminDashboard.fxml");
        } else if (SessionManager.isCourier()) {
            SceneController.switchTo("/view/CourierDashboard.fxml");
        }
    }

    private void editPengiriman(Pengiriman pengiriman) {
        currentEditingPengiriman = pengiriman;
        idField.setText(pengiriman.getIdPengiriman());
        idField.setDisable(true); // Don't allow editing ID
        tujuanField.setText(pengiriman.getTujuan());
        tipeCombo.setValue(pengiriman.getTipe());
        pengirimField.setText(pengiriman.getNamaPengirim());
        telpPengirimField.setText(pengiriman.getNoTelpPengirim());
        penerimaField.setText(pengiriman.getNamaPenerima());
        telpPenerimaField.setText(pengiriman.getNoTelpPenerima());
        courierCombo.setValue(pengiriman.getIdCourier());
        
        saveButton.setText("Update");
        showStatus("Mode edit: " + pengiriman.getIdPengiriman(), false);
    }

    private void deletePengiriman(Pengiriman pengiriman) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Konfirmasi Hapus");
        confirmation.setHeaderText("Hapus Pengiriman");
        confirmation.setContentText("Apakah Anda yakin ingin menghapus pengiriman " + pengiriman.getIdPengiriman() + "?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<Pengiriman> pengirimans = pengirimanRepository.findAll();
            pengirimans.removeIf(p -> p.getIdPengiriman().equals(pengiriman.getIdPengiriman()));
            pengirimanRepository.saveAll(pengirimans);
            
            showStatus("Pengiriman " + pengiriman.getIdPengiriman() + " berhasil dihapus!", false);
            loadPengiriman();
        }
    }
    
    private void updateStatus(Pengiriman pengiriman) {
        StatusPengiriman nextStatus = pengiriman.getStatus().getNext();
        if (nextStatus == null) {
            showAlert("Status sudah final, tidak bisa di-update lagi.");
            return;
        }

        pengiriman.setStatus(nextStatus);
        pengiriman.setTanggalDiperbarui(LocalDateTime.now());

        List<Pengiriman> all = pengirimanRepository.findAll();
        for (Pengiriman p : all) {
            if (p.getIdPengiriman().equals(pengiriman.getIdPengiriman())) {
                p.setStatus(nextStatus);
                p.setTanggalDiperbarui(LocalDateTime.now());
            }
        }
        pengirimanRepository.saveAll(all);
        
        // Add tracking log
        TrackingPengiriman tracking = new TrackingPengiriman(
            "TRK" + System.currentTimeMillis(),
            pengiriman.getIdPengiriman(),
            LocalDateTime.now(),
            "Status diperbarui menjadi: " + nextStatus.name(),
            "System"
        );
        trackingRepository.save(tracking);
        
        loadPengiriman();
        showAlert("Status pengiriman berhasil di-update menjadi: " + nextStatus);
    }

    private void clearForm() {
        currentEditingPengiriman = null;
        idField.clear();
        idField.setDisable(false);
        tujuanField.clear();
        tipeCombo.setValue(null);
        pengirimField.clear();
        telpPengirimField.clear();
        penerimaField.clear();
        telpPenerimaField.clear();
        courierCombo.setValue(null);
        saveButton.setText("Simpan");
        statusLabel.setText("");
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setTextFill(isError ? javafx.scene.paint.Color.RED : javafx.scene.paint.Color.GREEN);
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
