package com.labpro.controller;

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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class ParcelManagementController {

    @FXML private TextField idField;
    @FXML private TextField dimensiPField;
    @FXML private TextField dimensiLField;
    @FXML private TextField dimensiTField;
    @FXML private TextField beratField;
    @FXML private TextField jenisField;
    @FXML private Button saveButton;
    @FXML private Label statusLabel;

    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, String> idColumn;
    @FXML private TableColumn<Parcel, String> dimensiColumn;
    @FXML private TableColumn<Parcel, Integer> beratColumn;
    @FXML private TableColumn<Parcel, String> jenisColumn;
    @FXML private TableColumn<Parcel, String> statusColumn;
    @FXML private TableColumn<Parcel, Void> actionColumn;    private final ParcelRepository parcelRepository;
    private final PengirimanRepository pengirimanRepository;
    private ObservableList<Parcel> parcelList;
    private Parcel currentEditingParcel = null;

    public ParcelManagementController() {
        this.parcelRepository = new ParcelRepository("data/parsel.json", new JSONDataStoreAdapter());
        this.pengirimanRepository = new PengirimanRepository("data/pengiriman.json", new JSONDataStoreAdapter());
    }

    @FXML
    public void initialize() {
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
                    editParcel(parcel);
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
                    Parcel parcel = getTableView().getItems().get(getIndex());                    // Only allow editing if parcel is not registered
                    editButton.setDisable(parcel.isRegistered());
                    
                    javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox(5);
                    hbox.getChildren().addAll(editButton, deleteButton);
                    setGraphic(hbox);
                }
            }
        });
    }

    private void loadParcels() {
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
    private void handleSave() {
        try {
            String id = idField.getText().trim();
            String dimensiPText = dimensiPField.getText().trim();
            String dimensiLText = dimensiLField.getText().trim();
            String dimensiTText = dimensiTField.getText().trim();
            String beratText = beratField.getText().trim();
            String jenis = jenisField.getText().trim();

            // Validation
            if (id.isEmpty() || dimensiPText.isEmpty() || dimensiLText.isEmpty() || 
                dimensiTText.isEmpty() || beratText.isEmpty() || jenis.isEmpty()) {
                showStatus("Semua field harus diisi!", true);
                return;
            }

            int dimensiP = Integer.parseInt(dimensiPText);
            int dimensiL = Integer.parseInt(dimensiLText);
            int dimensiT = Integer.parseInt(dimensiTText);
            int berat = Integer.parseInt(beratText);

            if (dimensiP <= 0 || dimensiL <= 0 || dimensiT <= 0 || berat <= 0) {
                showStatus("Dimensi dan berat harus bernilai positif!", true);
                return;
            }

            List<Parcel> parcels = parcelRepository.findAll();

            if (currentEditingParcel == null) {
                // Adding new parcel
                // Check if ID already exists
                boolean idExists = parcels.stream().anyMatch(p -> p.getId().equalsIgnoreCase(id));
                if (idExists) {
                    showStatus("ID parsel sudah ada!", true);
                    return;
                }

                Parcel newParcel = new Parcel(id, dimensiP, dimensiL, dimensiT, berat, jenis);
                parcels.add(newParcel);
                showStatus("Parsel berhasil ditambahkan!", false);
            } else {
                // Editing existing parcel
                if (currentEditingParcel.isRegistered()) {
                    showStatus("Parsel yang sudah registered tidak dapat diubah!", true);
                    return;
                }

                // Check if new ID conflicts with existing parcels (excluding current)
                boolean idConflict = parcels.stream()
                        .anyMatch(p -> !p.getId().equals(currentEditingParcel.getId()) && 
                                      p.getId().equalsIgnoreCase(id));
                if (idConflict) {
                    showStatus("ID parsel sudah ada!", true);
                    return;
                }

                currentEditingParcel.setId(id);
                currentEditingParcel.setDimensiP(dimensiP);
                currentEditingParcel.setDimensiL(dimensiL);
                currentEditingParcel.setDimensiT(dimensiT);
                currentEditingParcel.setBerat(berat);
                currentEditingParcel.setJenis(jenis);
                showStatus("Parsel berhasil diperbarui!", false);
            }

            parcelRepository.saveAll(parcels);
            clearForm();
            loadParcels();

        } catch (NumberFormatException e) {
            showStatus("Dimensi dan berat harus berupa angka!", true);
        } catch (Exception e) {
            showStatus("Terjadi kesalahan: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleCancel() {
        clearForm();
    }    @FXML
    private void refreshList() {
        updateParcelStatuses();
        loadParcels();
    }    @FXML
    private void goBack() {
        if (SessionManager.isAdmin()) {
            SceneController.switchTo("/view/AdminDashboard.fxml");
        } else if (SessionManager.isCourier()) {
            SceneController.switchTo("/view/CourierDashboard.fxml");
        }
    }

    private void editParcel(Parcel parcel) {
        if (parcel.isRegistered()) {
            showAlert("Parsel yang sudah registered tidak dapat diubah!");
            return;
        }

        currentEditingParcel = parcel;
        idField.setText(parcel.getId());
        dimensiPField.setText(String.valueOf(parcel.getDimensiP()));
        dimensiLField.setText(String.valueOf(parcel.getDimensiL()));
        dimensiTField.setText(String.valueOf(parcel.getDimensiT()));
        beratField.setText(String.valueOf(parcel.getBerat()));
        jenisField.setText(parcel.getJenis());
        
        saveButton.setText("Update");
        showStatus("Mode edit: " + parcel.getId(), false);
    }

    private void deleteParcel(Parcel parcel) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Konfirmasi Hapus");
        confirmation.setHeaderText("Hapus Parsel");
        confirmation.setContentText("Apakah Anda yakin ingin menghapus parsel " + parcel.getId() + "?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<Parcel> parcels = parcelRepository.findAll();
            parcels.removeIf(p -> p.getId().equals(parcel.getId()));
            parcelRepository.saveAll(parcels);
            
            showStatus("Parsel " + parcel.getId() + " berhasil dihapus!", false);
            loadParcels();
        }
    }

    private void clearForm() {
        currentEditingParcel = null;
        idField.clear();
        dimensiPField.clear();
        dimensiLField.clear();
        dimensiTField.clear();
        beratField.clear();
        jenisField.clear();
        saveButton.setText("Simpan");
        statusLabel.setText("");
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setTextFill(isError ? javafx.scene.paint.Color.RED : javafx.scene.paint.Color.GREEN);
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Peringatan");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
