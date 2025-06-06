package com.labpro.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

import com.labpro.auth.SessionManager;
import com.labpro.auth.UserCourier;
import com.labpro.courier.Courier;
import com.labpro.courier.Gender;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.parsel.Parcel;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.pengiriman.StatusPengiriman;
import com.labpro.pengiriman.TrackingPengiriman;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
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
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;

public class TabbedDashboardController {
    
    // Tab components
    @FXML private TabPane mainTabPane;
    @FXML private Tab pengirimanTab;
    @FXML private Tab courierTab;
    @FXML private Tab parcelTab;
    @FXML private Tab trackingTab;
    
    // Pengiriman Tab Components
    @FXML private TableView<Pengiriman> pengirimanTable;
    @FXML private TableColumn<Pengiriman, String> pengirimanIdColumn;
    @FXML private TableColumn<Pengiriman, String> pengirimanTujuanColumn;
    @FXML private TableColumn<Pengiriman, String> pengirimanStatusColumn;
    @FXML private TableColumn<Pengiriman, String> pengirimanTipeColumn;
    @FXML private TableColumn<Pengiriman, String> pengirimanPengirimColumn;
    @FXML private TableColumn<Pengiriman, String> pengirimanPenerimaColumn;
    @FXML private TableColumn<Pengiriman, String> pengirimanCourierColumn;
    @FXML private TableColumn<Pengiriman, Void> pengirimanActionColumn;
    
    @FXML private TextField pengirimanIdField;
    @FXML private TextField pengirimanTujuanField;
    @FXML private ComboBox<Pengiriman.TipePengiriman> pengirimanTipeCombo;
    @FXML private TextField pengirimanPengirimField;
    @FXML private TextField pengirimanTelpPengirimField;
    @FXML private TextField pengirimanPenerimaField;
    @FXML private TextField pengirimanTelpPenerimaField;
    @FXML private ComboBox<String> pengirimanCourierCombo;
    @FXML private Button pengirimanSaveButton;
    @FXML private Label pengirimanStatusLabel;
    
    // Courier Tab Components  
    @FXML private TableView<Courier> courierTable;
    @FXML private TableColumn<Courier, ImageView> courierPhotoColumn;
    @FXML private TableColumn<Courier, String> courierNameColumn;
    @FXML private TableColumn<Courier, String> courierGenderColumn;
    @FXML private TableColumn<Courier, String> courierBirthColumn;
    @FXML private TableColumn<Courier, Void> courierActionColumn;
      // Parcel Tab Components
    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, String> parcelIdColumn;
    @FXML private TableColumn<Parcel, String> parcelDimensiColumn;
    @FXML private TableColumn<Parcel, Integer> parcelBeratColumn;
    @FXML private TableColumn<Parcel, String> parcelJenisColumn;
    @FXML private TableColumn<Parcel, String> parcelStatusColumn;
    @FXML private TableColumn<Parcel, Void> parcelActionColumn;
    
    // Tracking Tab Components
    @FXML private TableView<TrackingPengiriman> trackingTable;
    @FXML private TableColumn<TrackingPengiriman, String> trackingIdColumn;
    @FXML private TableColumn<TrackingPengiriman, String> trackingPengirimanIdColumn;
    @FXML private TableColumn<TrackingPengiriman, String> trackingTimestampColumn;
    @FXML private TableColumn<TrackingPengiriman, String> trackingDescriptionColumn;
    @FXML private ComboBox<String> trackingFilterCombo;
    
    // Repositories
    private PengirimanRepository pengirimanRepository;
    private CourierRepository courierRepository;
    private ParcelRepository parcelRepository;
    private TrackingPengirimanRepository trackingRepository;
    
    // Observable Lists
    private ObservableList<Pengiriman> pengirimanList;
    private ObservableList<Courier> courierList;
    private ObservableList<Parcel> parcelList;
    private ObservableList<TrackingPengiriman> trackingList;
      // Current editing objects
    private Pengiriman currentEditingPengiriman = null;

    @FXML
    public void initialize() {
        initializeRepositories();
        setupPengirimanTab();
        setupCourierTab();
        setupParcelTab();
        setupTrackingTab();
        loadAllData();
        setupTabVisibility();
    }
    
    private void initializeRepositories() {
        pengirimanRepository = new PengirimanRepository("data/pengiriman.json", new JSONDataStoreAdapter());
        courierRepository = new CourierRepository("data/courier.json", new JSONDataStoreAdapter());
        parcelRepository = new ParcelRepository("data/parsel.json", new JSONDataStoreAdapter());
        trackingRepository = new TrackingPengirimanRepository("data/tracking.json", new JSONDataStoreAdapter());
    }
      private void setupTabVisibility() {
        // Enable all tabs for all users
        pengirimanTab.setDisable(false);
        courierTab.setDisable(false);
        parcelTab.setDisable(false);
        trackingTab.setDisable(false);
    }

    // ====== PENGIRIMAN TAB SETUP ======
    private void setupPengirimanTab() {
        // Setup table columns
        pengirimanIdColumn.setCellValueFactory(new PropertyValueFactory<>("idPengiriman"));
        pengirimanTujuanColumn.setCellValueFactory(new PropertyValueFactory<>("tujuan"));
        pengirimanStatusColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getStatus().name()));
        pengirimanTipeColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getTipe().name()));
        pengirimanPengirimColumn.setCellValueFactory(new PropertyValueFactory<>("namaPengirim"));
        pengirimanPenerimaColumn.setCellValueFactory(new PropertyValueFactory<>("namaPenerima"));
        pengirimanCourierColumn.setCellValueFactory(new PropertyValueFactory<>("idCourier"));
        
        // Setup combo boxes
        pengirimanTipeCombo.setItems(FXCollections.observableArrayList(Pengiriman.TipePengiriman.values()));
        
        setupPengirimanActionColumn();
    }
    
    private void setupPengirimanActionColumn() {
        pengirimanActionColumn.setCellFactory(param -> new TableCell<Pengiriman, Void>() {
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
                    updatePengirimanStatus(pengiriman);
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

    // ====== COURIER TAB SETUP ======
    private void setupCourierTab() {
        courierPhotoColumn.setCellValueFactory(cellData -> {
            ImageView imageView = new ImageView(cellData.getValue().getFotoProfil());
            imageView.setFitWidth(64);
            imageView.setFitHeight(64);
            imageView.setPreserveRatio(true);
            return new javafx.beans.property.SimpleObjectProperty<>(imageView);
        });
        courierNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        courierGenderColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getGender().toString()));
        courierBirthColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getBirthDate().toString()));
        
        setupCourierActionColumn();
    }
    
    private void setupCourierActionColumn() {
        courierActionColumn.setCellFactory(param -> new TableCell<Courier, Void>() {
            private final Button viewButton = new Button("View");
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");

            {
                viewButton.setOnAction(event -> {
                    Courier courier = getTableView().getItems().get(getIndex());
                    viewCourier(courier);
                });
                
                editButton.setOnAction(event -> {
                    Courier courier = getTableView().getItems().get(getIndex());
                    editCourier(courier);
                });

                deleteButton.setOnAction(event -> {
                    Courier courier = getTableView().getItems().get(getIndex());
                    deleteCourier(courier);
                });

                viewButton.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-size: 10px;");
                editButton.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 10px;");
                deleteButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-size: 10px;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox(5);
                    hbox.getChildren().addAll(viewButton, editButton, deleteButton);
                    setGraphic(hbox);
                }
            }
        });
    }

    // ====== PARCEL TAB SETUP ======
    private void setupParcelTab() {
        parcelIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        parcelBeratColumn.setCellValueFactory(new PropertyValueFactory<>("berat"));
        parcelJenisColumn.setCellValueFactory(new PropertyValueFactory<>("jenis"));
        
        parcelDimensiColumn.setCellValueFactory(cellData -> {
            Parcel parcel = cellData.getValue();
            String dimensi = parcel.getDimensiP() + "×" + parcel.getDimensiL() + "×" + parcel.getDimensiT();
            return new SimpleStringProperty(dimensi);
        });

        parcelStatusColumn.setCellValueFactory(cellData -> {
            Parcel parcel = cellData.getValue();
            String status = parcel.isRegistered() ? "Registered" : "Unregistered";
            return new SimpleStringProperty(status);
        });
        
        setupParcelActionColumn();
    }
    
    private void setupParcelActionColumn() {
        parcelActionColumn.setCellFactory(param -> new TableCell<Parcel, Void>() {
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
                    Parcel parcel = getTableView().getItems().get(getIndex());
                    editButton.setDisable(parcel.isRegistered());
                    
                    javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox(5);
                    hbox.getChildren().addAll(editButton, deleteButton);
                    setGraphic(hbox);
                }
            }
        });
    }

    // ====== TRACKING TAB SETUP ======
    private void setupTrackingTab() {
        trackingIdColumn.setCellValueFactory(new PropertyValueFactory<>("idLog"));
        trackingPengirimanIdColumn.setCellValueFactory(new PropertyValueFactory<>("idPengiriman"));
        trackingTimestampColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getTimestamp().toString()));
        trackingDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("deskripsiStatus"));
        
        // Setup filter combo
        trackingFilterCombo.setItems(FXCollections.observableArrayList("Semua", "Filter by Pengiriman ID"));
        trackingFilterCombo.setValue("Semua");
        trackingFilterCombo.setOnAction(e -> loadTrackingData());
    }

    // ====== DATA LOADING METHODS ======
    private void loadAllData() {
        loadPengirimanData();
        loadCourierData();
        loadParcelData();
        loadTrackingData();
        loadCourierComboBox();
    }
    
    private void loadPengirimanData() {
        List<Pengiriman> pengirimans = pengirimanRepository.findAll();
        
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
    
    private void loadCourierData() {
        List<Courier> couriers = courierRepository.findAll();
        courierList = FXCollections.observableArrayList(couriers);
        courierTable.setItems(courierList);
    }
    
    private void loadParcelData() {
        updateParcelStatuses();
        List<Parcel> parcels = parcelRepository.findAll();
        parcelList = FXCollections.observableArrayList(parcels);
        parcelTable.setItems(parcelList);
    }
    
    private void loadTrackingData() {
        List<TrackingPengiriman> trackings = trackingRepository.findAll();
        trackingList = FXCollections.observableArrayList(trackings);
        trackingTable.setItems(trackingList);
    }
    
    private void loadCourierComboBox() {
        List<Courier> couriers = courierRepository.findAll();
        ObservableList<String> courierIds = FXCollections.observableArrayList();
        for (Courier courier : couriers) {
            courierIds.add(courier.getId());
        }
        pengirimanCourierCombo.setItems(courierIds);
    }
    
    private void updateParcelStatuses() {
        List<Pengiriman> shipments = pengirimanRepository.findAll();
        List<Parcel> parcels = parcelRepository.findAll();

        for (Parcel parcel : parcels) {
            boolean isAssigned = shipments.stream()
                    .flatMap(s -> s.getDaftarParsel().stream())
                    .anyMatch(p -> p.getId().equals(parcel.getId()));
            parcel.setRegistered(isAssigned);
        }

        parcelRepository.saveAll(parcels);
    }

    // ====== PENGIRIMAN ACTION METHODS ======
    @FXML
    private void handlePengirimanSave() {
        try {
            String id = pengirimanIdField.getText().trim();
            String tujuan = pengirimanTujuanField.getText().trim();
            Pengiriman.TipePengiriman tipe = pengirimanTipeCombo.getValue();
            String pengirim = pengirimanPengirimField.getText().trim();
            String telpPengirim = pengirimanTelpPengirimField.getText().trim();
            String penerima = pengirimanPenerimaField.getText().trim();
            String telpPenerima = pengirimanTelpPenerimaField.getText().trim();
            String courierId = pengirimanCourierCombo.getValue();

            if (id.isEmpty() || tujuan.isEmpty() || tipe == null || pengirim.isEmpty() || 
                telpPengirim.isEmpty() || penerima.isEmpty() || telpPenerima.isEmpty() || courierId == null) {
                showPengirimanStatus("Semua field harus diisi!", true);
                return;
            }

            List<Pengiriman> pengirimans = pengirimanRepository.findAll();

            if (currentEditingPengiriman == null) {
                // Adding new pengiriman
                boolean idExists = pengirimans.stream().anyMatch(p -> p.getIdPengiriman().equalsIgnoreCase(id));
                if (idExists) {
                    showPengirimanStatus("ID pengiriman sudah ada!", true);
                    return;
                }

                Pengiriman newPengiriman = new Pengiriman(id, tujuan, tipe, pengirim, telpPengirim, penerima, telpPenerima, courierId);
                pengirimans.add(newPengiriman);
                showPengirimanStatus("Pengiriman berhasil ditambahkan!", false);
            } else {
                // Editing existing pengiriman
                currentEditingPengiriman.setTujuan(tujuan);
                currentEditingPengiriman.setTipe(tipe);
                showPengirimanStatus("Pengiriman berhasil diperbarui!", false);
            }

            pengirimanRepository.saveAll(pengirimans);
            clearPengirimanForm();
            loadPengirimanData();

        } catch (Exception e) {
            showPengirimanStatus("Terjadi kesalahan: " + e.getMessage(), true);
        }
    }
    
    @FXML
    private void handlePengirimanCancel() {
        clearPengirimanForm();
    }
    
    private void editPengiriman(Pengiriman pengiriman) {
        currentEditingPengiriman = pengiriman;
        pengirimanIdField.setText(pengiriman.getIdPengiriman());
        pengirimanIdField.setDisable(true);
        pengirimanTujuanField.setText(pengiriman.getTujuan());
        pengirimanTipeCombo.setValue(pengiriman.getTipe());
        pengirimanPengirimField.setText(pengiriman.getNamaPengirim());
        pengirimanTelpPengirimField.setText(pengiriman.getNoTelpPengirim());
        pengirimanPenerimaField.setText(pengiriman.getNamaPenerima());
        pengirimanTelpPenerimaField.setText(pengiriman.getNoTelpPenerima());
        pengirimanCourierCombo.setValue(pengiriman.getIdCourier());
        
        pengirimanSaveButton.setText("Update");
        showPengirimanStatus("Mode edit: " + pengiriman.getIdPengiriman(), false);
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
            
            showPengirimanStatus("Pengiriman " + pengiriman.getIdPengiriman() + " berhasil dihapus!", false);
            loadPengirimanData();
        }
    }
    
    private void updatePengirimanStatus(Pengiriman pengiriman) {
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
        
        loadPengirimanData();
        loadTrackingData();
        showAlert("Status pengiriman berhasil di-update menjadi: " + nextStatus);
    }

    // ====== COURIER ACTION METHODS ======
    @FXML
    private void handleCreateCourier() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Tambah Kurir");
        dialog.setHeaderText("Input Data Kurir Baru");

        Label nameLabel = new Label("Nama:");
        TextField nameField = new TextField();
        Label genderLabel = new Label("Gender:");
        ComboBox<Gender> genderCombo = new ComboBox<>();
        genderCombo.getItems().setAll(Gender.values());
        Label birthLabel = new Label("Tanggal Lahir (yyyy-MM-dd):");
        TextField birthField = new TextField();
        Label fotoLabel = new Label("Foto Profil (opsional, path):");
        TextField fotoField = new TextField();
        fotoField.setPromptText("assets/DefaultProfile.png");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(genderLabel, 0, 1);
        grid.add(genderCombo, 1, 1);
        grid.add(birthLabel, 0, 2);
        grid.add(birthField, 1, 2);
        grid.add(fotoLabel, 0, 3);
        grid.add(fotoField, 1, 3);
        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                String newName = nameField.getText().trim();
                Gender newGender = genderCombo.getValue();
                String newBirth = birthField.getText().trim();
                String fotoPath = fotoField.getText().trim().isEmpty() ? "assets/DefaultProfile.png" : fotoField.getText().trim();
                
                if (newName.isEmpty() || newGender == null || newBirth.isEmpty()) {
                    showError("Semua field harus diisi.");
                    return;
                }
                try {
                    LocalDate birthDate = LocalDate.parse(newBirth);
                    List<Courier> listCourier = courierRepository.findAll();
                    int nextId = 1;
                    for (Courier c : listCourier) {
                        try {
                            int idNum = Integer.parseInt(c.getId().replace("C", ""));
                            if (idNum >= nextId) nextId = idNum + 1;
                        } catch (Exception ignored) {}
                    }
                    String newId = String.format("C%02d", nextId);
                    Courier newCourier = new Courier(fotoPath, newName, newGender, birthDate, newId);
                    listCourier.add(newCourier);
                    courierRepository.saveAll(listCourier);
                    loadCourierData();
                    loadCourierComboBox();
                } catch (DateTimeParseException e) {
                    showError("Format tanggal lahir salah. Gunakan yyyy-MM-dd.");
                }
            }
        });
    }
    
    private void viewCourier(Courier courier) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Detail Kurir");
        alert.setHeaderText("Detail Kurir");
        alert.setContentText("ID: " + courier.getId() + "\n" +
                "Nama: " + courier.getName() + "\n" +
                "Gender: " + courier.getGender() + "\n" +
                "Tanggal Lahir: " + courier.getBirthDate());
        alert.showAndWait();
    }
    
    private void editCourier(Courier courier) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Update Kurir");
        dialog.setHeaderText("Update Data Kurir");

        Label nameLabel = new Label("Nama:");
        TextField nameField = new TextField(courier.getName());
        Label genderLabel = new Label("Gender:");
        ComboBox<Gender> genderCombo = new ComboBox<>();
        genderCombo.getItems().setAll(Gender.values());
        genderCombo.setValue(courier.getGender());
        Label birthLabel = new Label("Tanggal Lahir (yyyy-MM-dd):");
        TextField birthField = new TextField(courier.getBirthDate().toString());
        Label fotoLabel = new Label("Foto Profil (opsional, path):");
        TextField fotoField = new TextField(courier.getFotoProfilPath());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(genderLabel, 0, 1);
        grid.add(genderCombo, 1, 1);
        grid.add(birthLabel, 0, 2);
        grid.add(birthField, 1, 2);
        grid.add(fotoLabel, 0, 3);
        grid.add(fotoField, 1, 3);
        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                String newName = nameField.getText().trim();
                Gender newGender = genderCombo.getValue();
                String newBirth = birthField.getText().trim();
                String fotoPath = fotoField.getText().trim();
                
                if (newName.isEmpty() || newGender == null || newBirth.isEmpty()) {
                    showError("Semua field harus diisi.");
                    return;
                }
                try {
                    LocalDate birthDate = LocalDate.parse(newBirth);
                    courier.setName(newName);
                    courier.setGender(newGender);
                    courier.setBirthDate(birthDate);
                    if (!fotoPath.isEmpty()) {
                        courier.setFotoProfilPath(fotoPath);
                    }
                    
                    List<Courier> listCourier = courierRepository.findAll();
                    for (int i = 0; i < listCourier.size(); i++) {
                        if (listCourier.get(i).getId().equals(courier.getId())) {
                            listCourier.set(i, courier);
                            break;
                        }
                    }
                    courierRepository.saveAll(listCourier);
                    loadCourierData();
                } catch (DateTimeParseException e) {
                    showError("Format tanggal lahir salah. Gunakan yyyy-MM-dd.");
                }
            }
        });
    }
    
    private void deleteCourier(Courier courier) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Konfirmasi Hapus");
        confirmation.setHeaderText("Hapus Kurir");
        confirmation.setContentText("Apakah Anda yakin ingin menghapus kurir " + courier.getName() + "?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<Courier> couriers = courierRepository.findAll();
            couriers.removeIf(c -> c.getId().equals(courier.getId()));
            courierRepository.saveAll(couriers);
            loadCourierData();
            loadCourierComboBox();
        }
    }    // ====== PARCEL ACTION METHODS ======
    @FXML
    private void handleAddParcel() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Tambah Parsel");
        dialog.setHeaderText("Input Data Parsel Baru");

        Label idLabel = new Label("ID Parsel:");
        TextField idField = new TextField();
        Label dimensiPLabel = new Label("Dimensi P (cm):");
        TextField dimensiPField = new TextField();
        Label dimensiLLabel = new Label("Dimensi L (cm):");
        TextField dimensiLField = new TextField();
        Label dimensiTLabel = new Label("Dimensi T (cm):");
        TextField dimensiTField = new TextField();
        Label beratLabel = new Label("Berat (gram):");
        TextField beratField = new TextField();
        Label jenisLabel = new Label("Jenis Barang:");
        TextField jenisField = new TextField();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(idLabel, 0, 0);
        grid.add(idField, 1, 0);
        grid.add(dimensiPLabel, 0, 1);
        grid.add(dimensiPField, 1, 1);
        grid.add(dimensiLLabel, 0, 2);
        grid.add(dimensiLField, 1, 2);
        grid.add(dimensiTLabel, 0, 3);
        grid.add(dimensiTField, 1, 3);
        grid.add(beratLabel, 0, 4);
        grid.add(beratField, 1, 4);
        grid.add(jenisLabel, 0, 5);
        grid.add(jenisField, 1, 5);
        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                try {
                    String id = idField.getText().trim();
                    String dimensiPText = dimensiPField.getText().trim();
                    String dimensiLText = dimensiLField.getText().trim();
                    String dimensiTText = dimensiTField.getText().trim();
                    String beratText = beratField.getText().trim();
                    String jenis = jenisField.getText().trim();

                    if (id.isEmpty() || dimensiPText.isEmpty() || dimensiLText.isEmpty() || 
                        dimensiTText.isEmpty() || beratText.isEmpty() || jenis.isEmpty()) {
                        showError("Semua field harus diisi!");
                        return;
                    }

                    int dimensiP = Integer.parseInt(dimensiPText);
                    int dimensiL = Integer.parseInt(dimensiLText);
                    int dimensiT = Integer.parseInt(dimensiTText);
                    int berat = Integer.parseInt(beratText);

                    if (dimensiP <= 0 || dimensiL <= 0 || dimensiT <= 0 || berat <= 0) {
                        showError("Dimensi dan berat harus bernilai positif!");
                        return;
                    }

                    List<Parcel> parcels = parcelRepository.findAll();
                    boolean idExists = parcels.stream().anyMatch(p -> p.getId().equalsIgnoreCase(id));
                    if (idExists) {
                        showError("ID parcel sudah ada!");
                        return;
                    }

                    Parcel newParcel = new Parcel(id, dimensiP, dimensiL, dimensiT, berat, jenis);
                    parcels.add(newParcel);
                    parcelRepository.saveAll(parcels);
                    loadParcelData();
                    showAlert("Parcel berhasil ditambahkan!");

                } catch (NumberFormatException e) {
                    showError("Dimensi dan berat harus berupa angka!");
                } catch (Exception e) {
                    showError("Terjadi kesalahan: " + e.getMessage());
                }
            }
        });
    }
    
    private void editParcel(Parcel parcel) {
        if (parcel.isRegistered()) {
            showAlert("Parcel yang sudah registered tidak dapat diubah!");
            return;
        }
        // Capture the original ID to update the correct repository object
        final String originalId = parcel.getId();

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Parsel");
        dialog.setHeaderText("Update Data Parsel");

        Label idLabel = new Label("ID Parsel:");
        TextField idField = new TextField(parcel.getId());
        Label dimensiPLabel = new Label("Dimensi P (cm):");
        TextField dimensiPField = new TextField(String.valueOf(parcel.getDimensiP()));
        Label dimensiLLabel = new Label("Dimensi L (cm):");
        TextField dimensiLField = new TextField(String.valueOf(parcel.getDimensiL()));
        Label dimensiTLabel = new Label("Dimensi T (cm):");
        TextField dimensiTField = new TextField(String.valueOf(parcel.getDimensiT()));
        Label beratLabel = new Label("Berat (gram):");
        TextField beratField = new TextField(String.valueOf(parcel.getBerat()));
        Label jenisLabel = new Label("Jenis Barang:");
        TextField jenisField = new TextField(parcel.getJenis());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(idLabel, 0, 0);
        grid.add(idField, 1, 0);
        grid.add(dimensiPLabel, 0, 1);
        grid.add(dimensiPField, 1, 1);
        grid.add(dimensiLLabel, 0, 2);
        grid.add(dimensiLField, 1, 2);
        grid.add(dimensiTLabel, 0, 3);
        grid.add(dimensiTField, 1, 3);
        grid.add(beratLabel, 0, 4);
        grid.add(beratField, 1, 4);
        grid.add(jenisLabel, 0, 5);
        grid.add(jenisField, 1, 5);
        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                try {
                    String id = idField.getText().trim();
                    String dimensiPText = dimensiPField.getText().trim();
                    String dimensiLText = dimensiLField.getText().trim();
                    String dimensiTText = dimensiTField.getText().trim();
                    String beratText = beratField.getText().trim();
                    String jenis = jenisField.getText().trim();

                    if (id.isEmpty() || dimensiPText.isEmpty() || dimensiLText.isEmpty() || 
                        dimensiTText.isEmpty() || beratText.isEmpty() || jenis.isEmpty()) {
                        showError("Semua field harus diisi!");
                        return;
                    }

                    int dimensiP = Integer.parseInt(dimensiPText);
                    int dimensiL = Integer.parseInt(dimensiLText);
                    int dimensiT = Integer.parseInt(dimensiTText);
                    int berat = Integer.parseInt(beratText);

                    if (dimensiP <= 0 || dimensiL <= 0 || dimensiT <= 0 || berat <= 0) {
                        showError("Dimensi dan berat harus bernilai positif!");
                        return;
                    }

                    List<Parcel> parcels = parcelRepository.findAll();
                    // Check if new ID conflicts with existing parcels (excluding current)
                    boolean idConflict = parcels.stream()
                            .anyMatch(p -> !p.getId().equals(originalId) && p.getId().equalsIgnoreCase(id));
                    if (idConflict) {
                        showError("ID parcel sudah ada!");
                        return;
                    }
                    // Find and update the repository object matching the original ID
                    Parcel repoParcel = parcels.stream()
                            .filter(p -> p.getId().equals(originalId))
                            .findFirst().orElse(null);
                    if (repoParcel == null) {
                        showError("Parcel tidak ditemukan di repositori!");
                        return;
                    }
                    // Update fields on the repository object
                    repoParcel.setId(id);
                    repoParcel.setDimensiP(dimensiP);
                    repoParcel.setDimensiL(dimensiL);
                    repoParcel.setDimensiT(dimensiT);
                    repoParcel.setBerat(berat);
                    repoParcel.setJenis(jenis);
                    // Persist changes and refresh UI
                    parcelRepository.saveAll(parcels);
                    loadParcelData();
                    showAlert("Parcel berhasil diperbarui!");

                } catch (NumberFormatException e) {
                    showError("Dimensi dan berat harus berupa angka!");
                } catch (Exception e) {
                    showError("Terjadi kesalahan: " + e.getMessage());
                }
            }
        });
    }
    
    private void deleteParcel(Parcel parcel) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Konfirmasi Hapus");
        confirmation.setHeaderText("Hapus Parcel");
        confirmation.setContentText("Apakah Anda yakin ingin menghapus parcel " + parcel.getId() + "?");        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<Parcel> parcels = parcelRepository.findAll();
            parcels.removeIf(p -> p.getId().equals(parcel.getId()));
            parcelRepository.saveAll(parcels);
            
            showAlert("Parcel " + parcel.getId() + " berhasil dihapus!");
            loadParcelData();
        }
    }

    // ====== UTILITY METHODS ======
    private void clearPengirimanForm() {
        currentEditingPengiriman = null;
        pengirimanIdField.clear();
        pengirimanIdField.setDisable(false);
        pengirimanTujuanField.clear();
        pengirimanTipeCombo.setValue(null);
        pengirimanPengirimField.clear();
        pengirimanTelpPengirimField.clear();
        pengirimanPenerimaField.clear();
        pengirimanTelpPenerimaField.clear();
        pengirimanCourierCombo.setValue(null);
        pengirimanSaveButton.setText("Simpan");
        pengirimanStatusLabel.setText("");
    }
      private void showPengirimanStatus(String message, boolean isError) {
        pengirimanStatusLabel.setText(message);
        pengirimanStatusLabel.setTextFill(isError ? javafx.scene.paint.Color.RED : javafx.scene.paint.Color.GREEN);
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    @FXML
    private void handleLogout() {
        SessionManager.logout();
        SceneController.switchTo("/view/LoginView.fxml");
    }
    
    @FXML
    private void goToProfile() {
        SceneController.switchTo("/view/ProfileView.fxml");
    }
    
    @FXML
    private void refreshAllData() {
        loadAllData();
    }
}
