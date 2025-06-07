package com.labpro.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import com.labpro.auth.SessionManager;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.parsel.Parcel;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.PengirimanRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ParcelManagementController {

    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, String> idColumn;
    @FXML private TableColumn<Parcel, String> dimensiColumn;
    @FXML private TableColumn<Parcel, Integer> beratColumn;
    @FXML private TableColumn<Parcel, String> jenisColumn;
    @FXML private TableColumn<Parcel, String> statusColumn;
    @FXML private TableColumn<Parcel, Void> actionColumn;

    private final ParcelRepository parcelRepository;
    private final PengirimanRepository pengirimanRepository;
    private ObservableList<Parcel> parcelList;    public ParcelManagementController() {
        this.parcelRepository = new ParcelRepository("data/parsel.json", new JSONDataStoreAdapter());
        this.pengirimanRepository = new PengirimanRepository("data/pengiriman.json", new JSONDataStoreAdapter());
    }

    @FXML
    public void initialize() {
        parcelTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        setupTableColumns();
        loadParcels();
        updateParcelStatuses();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        beratColumn.setCellValueFactory(new PropertyValueFactory<>("berat"));
        jenisColumn.setCellValueFactory(new PropertyValueFactory<>("jenis"));
        
        // Custom cell value factory for dimensions
        dimensiColumn.setCellValueFactory(cellData -> {
            Parcel parcel = cellData.getValue();
            String dimensi = parcel.getDimensiP() + "×" + parcel.getDimensiL() + "×" + parcel.getDimensiT();
            return new SimpleStringProperty(dimensi);
        });

        // Custom cell value factory for status
        statusColumn.setCellValueFactory(cellData -> {
            Parcel parcel = cellData.getValue();
            String status = parcel.isRegistered() ? "Registered" : "Unregistered";
            return new SimpleStringProperty(status);
        });

        // Action column with edit/delete buttons
        actionColumn.setCellFactory(param -> new TableCell<Parcel, Void>() {
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Hapus");

            {
                editButton.setOnAction(event -> {
                    Parcel parcel = getTableView().getItems().get(getIndex());
                    openParcelDialog(parcel);
                });

                deleteButton.setOnAction(event -> {
                    Parcel parcel = getTableView().getItems().get(getIndex());
                    deleteParcel(parcel);
                });

                editButton.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 10px;");
                deleteButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-size: 10px;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Parcel parcel = getTableView().getItems().get(getIndex());
                    // Only allow editing if parcel is not registered
                    editButton.setDisable(parcel.isRegistered());
                    
                    javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox(5);
                    hbox.getChildren().addAll(editButton, deleteButton);
                    setGraphic(hbox);
                }
            }
        });
    }    private void loadParcels() {
        List<Parcel> parcels = parcelRepository.findAll();
        parcelList = FXCollections.observableArrayList(parcels);
        parcelTable.setItems(parcelList);
    }

    private void updateParcelStatuses() {
        // Check which parcels are assigned to shipments
        List<Pengiriman> shipments = pengirimanRepository.findAll();
        List<Parcel> parcels = parcelRepository.findAll();

        for (Parcel parcel : parcels) {
            boolean isAssigned = shipments.stream()
                    .flatMap(s -> s.getDaftarParsel().stream())
                    .anyMatch(p -> p.getId().equals(parcel.getId()));
            parcel.setRegistered(isAssigned);
        }

        parcelRepository.saveAll(parcels);
        loadParcels();
    }

    @FXML
    private void handleAddParcel() {
        openParcelDialog(null);
    }

    @FXML
    private void refreshList() {
        updateParcelStatuses();
        loadParcels();
    }

    @FXML
    private void goBack() {
        if (SessionManager.isAdmin()) {
            SceneController.switchTo("/view/AdminDashboard.fxml");
        } else if (SessionManager.isCourier()) {
            SceneController.switchTo("/view/CourierDashboard.fxml");
        }
    }

    private void openParcelDialog(Parcel parcel) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ParcelFormDialog.fxml"));
            Scene scene = new Scene(loader.load());
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle(parcel == null ? "Tambah Parsel Baru" : "Edit Parsel");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(parcelTable.getScene().getWindow());
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);
            
            ParcelFormDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setParcelRepository(parcelRepository);
            controller.setParcel(parcel);
            controller.setOnSaveCallback(() -> {
                updateParcelStatuses();
                loadParcels();
            });
            
            dialogStage.showAndWait();
            
        } catch (IOException e) {
            showAlert("Error", "Tidak dapat membuka dialog parsel: " + e.getMessage());
        }
    }    private void deleteParcel(Parcel parcel) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Konfirmasi Hapus");
        confirmation.setHeaderText("Hapus Parsel");
        confirmation.setContentText("Apakah Anda yakin ingin menghapus parsel " + parcel.getId() + "?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<Parcel> parcels = parcelRepository.findAll();
            parcels.removeIf(p -> p.getId().equals(parcel.getId()));
            parcelRepository.saveAll(parcels);
            
            loadParcels();
            showAlert("Sukses", "Parsel " + parcel.getId() + " berhasil dihapus!");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
