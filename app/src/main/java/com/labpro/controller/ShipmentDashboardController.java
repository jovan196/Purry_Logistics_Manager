// ShipmentDashboardController.java
package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import com.labpro.auth.SessionManager;
import com.labpro.courier.Courier;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.pengiriman.Pengiriman.TipePengiriman;
import com.labpro.pengiriman.StatusPengiriman;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.PengirimanRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;

public class ShipmentDashboardController implements Initializable {

    // --- Variabel Data dan Paginasi ---
    private List<Pengiriman> masterShipmentList = new ArrayList<>();
    private List<Pengiriman> currentlyDisplayedFilteredList = new ArrayList<>();
    private final ObservableList<Pengiriman> pagedShipmentList = FXCollections.observableArrayList();

    @FXML private TableView<Pengiriman> shipmentTable;
    @FXML private TableColumn<Pengiriman, String> idColumn;
    @FXML private TableColumn<Pengiriman, String> destinationColumn;
    @FXML private TableColumn<Pengiriman, String> typeColumn;
    @FXML private TableColumn<Pengiriman, StatusPengiriman> statusColumn;
    @FXML private TableColumn<Pengiriman, String> courierColumn;
    @FXML private TableColumn<Pengiriman, Integer> parcelCountColumn;
    @FXML private TableColumn<Pengiriman, LocalDateTime> createdDateColumn;
    @FXML private TableColumn<Pengiriman, LocalDateTime> updatedDateColumn;
    @FXML private TableColumn<Pengiriman, Void> actionsColumn;
    
    @FXML private TextField searchField;
    @FXML private ToggleButton allFilterButton;
    @FXML private ToggleButton domesticFilterButton;
    @FXML private ToggleButton internationalFilterButton;
    @FXML private ToggleGroup typeFilterGroup;
    @FXML private ComboBox<StatusPengiriman> statusFilterComboBox;
    
    @FXML private ToggleButton shipmentNavButton;
    @FXML private ToggleButton courierNavButton;
    @FXML private ToggleButton parcelNavButton;
    @FXML private ToggleGroup navigationToggleGroup;
    @FXML private ComboBox<String> adminMenu;
    @FXML private Button addShipmentButton;

    private PengirimanRepository pengirimanRepository;
    private CourierRepository courierRepository;
    private ParcelRepository parcelRepository;    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        pengirimanRepository = PengirimanRepository.getInstance();
        courierRepository = new CourierRepository("data/courier.json", new JSONDataStoreAdapter());
        parcelRepository = new ParcelRepository("data/parsel.json", new JSONDataStoreAdapter());

        setupTableColumns();
        setupActionsColumn();

        shipmentTable.setItems(pagedShipmentList);

        if (addShipmentButton != null) addShipmentButton.setOnAction(event -> handleNewShipment());

        setupSearchFilter();
        setupTypeFilterButtons();
        setupStatusFilterComboBox();

        loadDataAndRefreshView();
        
        if (navigationToggleGroup != null && shipmentNavButton != null) {
            navigationToggleGroup.selectToggle(shipmentNavButton);
        }

        if (adminMenu != null) {
            adminMenu.getItems().addAll("Profil", "Logout");
            adminMenu.setOnAction(event -> {
                String selectedOption = adminMenu.getSelectionModel().getSelectedItem();
                if ("Logout".equals(selectedOption)) {
                    handleLogout(); 
                } else if ("Profil".equals(selectedOption)) {
                    System.out.println("Navigasi ke Profil Admin");
                    SceneController.switchTo("/view/AdminProfile.fxml"); // Pastikan file ini ada
                }
            });
        }
    }    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("idPengiriman"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("tujuan"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("tipe"));

        // Courier column - show courier name
        courierColumn.setCellValueFactory(cellData -> {
            Pengiriman pengiriman = cellData.getValue();
            if (pengiriman.getIdCourier() != null) {
                Courier courier = courierRepository.findById(pengiriman.getIdCourier());
                return new javafx.beans.property.SimpleStringProperty(courier != null ? courier.getName() : "Unknown");
            }
            return new javafx.beans.property.SimpleStringProperty("Not Assigned");
        });

        // Parcel count column
        parcelCountColumn.setCellValueFactory(cellData -> {
            Pengiriman pengiriman = cellData.getValue();
            int parcelCount = pengiriman.getDaftarParsel().size();
            return new javafx.beans.property.SimpleObjectProperty<>(parcelCount);
        });

        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setCellFactory(column -> new TableCell<Pengiriman, StatusPengiriman>() {
            @Override
            protected void updateItem(StatusPengiriman item, boolean empty) {
                super.updateItem(item, empty);
                String baseStyleClass = "status-";
                String styleClassToAdd = empty || item == null ? "" : baseStyleClass + item.name().toLowerCase().replace("_", "-");
                
                getStyleClass().removeIf(style -> style.startsWith(baseStyleClass));
                
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString().replace("_", " "));
                    if (!styleClassToAdd.isEmpty()) {
                        getStyleClass().add(styleClassToAdd);
                    }
                }
            }
        });

        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM uuuu, HH:mm");

        createdDateColumn.setCellValueFactory(new PropertyValueFactory<>("tanggalDibuat"));
        createdDateColumn.setCellFactory(column -> new TableCell<Pengiriman, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatter.format(item));
            }
        });

        updatedDateColumn.setCellValueFactory(new PropertyValueFactory<>("tanggalDiperbarui"));
        updatedDateColumn.setCellFactory(column -> new TableCell<Pengiriman, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatter.format(item));
            }
        });
    }

    private void setupActionsColumn() {
        Callback<TableColumn<Pengiriman, Void>, TableCell<Pengiriman, Void>> cellFactory = param -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Button viewBtn = createIconButton("/images/view_icon.png", "Lihat Detail", "👁️");
                    Button editBtn = createIconButton("/images/edit_icon.png", "Edit Pengiriman", "✏️");
                    Button deleteBtn = createIconButton("/images/delete_icon.png", "Hapus Pengiriman", "🗑️");
                    HBox pane = new HBox(5, viewBtn, editBtn, deleteBtn);

                    viewBtn.setOnAction(event -> {
                        Pengiriman data = getTableRow().getItem();
                        if (data != null) handleViewShipmentDetails(data);
                    });
                    editBtn.setOnAction(event -> {
                        Pengiriman data = getTableRow().getItem();
                        if (data != null) handleEditShipment(data);
                    });
                    deleteBtn.setOnAction(event -> {
                        Pengiriman data = getTableRow().getItem();
                        if (data != null) handleDeleteShipment(data);
                    });
                    setGraphic(pane);
                }
            }
        };
        actionsColumn.setCellFactory(cellFactory);
    }    private Button createIconButton(String iconPath, String tooltipText, String fallbackText) {
        Button button = new Button();
        
        button.setPrefSize(30, 30);
        button.setMinSize(30, 30);
        button.setMaxSize(30, 30);
        
        // Use Unicode symbols directly since image files don't exist
        String iconSymbol;
        String color;
        
        if (iconPath.contains("view")) {
            iconSymbol = "👁";  // Eye symbol
            color = "#17a2b8";
        } else if (iconPath.contains("edit")) {
            iconSymbol = "✎";   // Pencil symbol
            color = "#28a745";
        } else if (iconPath.contains("delete")) {
            iconSymbol = "🗑";  // Trash symbol
            color = "#dc3545";
        } else {
            iconSymbol = fallbackText;
            color = "#6c757d";
        }
        
        button.setText(iconSymbol);
        button.setStyle(String.format(
            "-fx-background-color: transparent; " +
            "-fx-text-fill: %s; " +
            "-fx-font-size: 16px; " +
            "-fx-border-color: %s; " +
            "-fx-border-width: 1px; " +
            "-fx-border-radius: 4px; " +
            "-fx-background-radius: 4px;",
            color, color
        ));
        
        // Add hover effects
        final String originalStyle = button.getStyle();
        button.setOnMouseEntered(e -> {
            button.setStyle(String.format(
                "-fx-background-color: %s; " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 16px; " +
                "-fx-border-color: %s; " +
                "-fx-border-width: 1px; " +
                "-fx-border-radius: 4px; " +
                "-fx-background-radius: 4px;",
                color, color
            ));
        });
        
        button.setOnMouseExited(e -> button.setStyle(originalStyle));
        
        Tooltip.install(button, new Tooltip(tooltipText));
        return button;
    }

    private void loadDataAndRefreshView() {
        masterShipmentList = pengirimanRepository.findAll();
        if (masterShipmentList.isEmpty()) {
            System.out.println("Repository pengiriman kosong.");
        }
        applyFiltersAndPaginate();
    }
    
    private void setupSearchFilter() {
        if (searchField != null) {
            searchField.textProperty().addListener((observable, oldValue, newValue) -> applyFiltersAndPaginate());
        }
    }

    private void setupTypeFilterButtons() {
        if (typeFilterGroup != null) {
            typeFilterGroup.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> applyFiltersAndPaginate());
        }
    }

    private void setupStatusFilterComboBox() {
        if (statusFilterComboBox != null) {
            statusFilterComboBox.getItems().add(null);
            statusFilterComboBox.getItems().addAll(StatusPengiriman.values());
            statusFilterComboBox.setPromptText("Pilih Status");

            Callback<ListView<StatusPengiriman>, ListCell<StatusPengiriman>> factory = lv -> new ListCell<StatusPengiriman>() {
                @Override
                protected void updateItem(StatusPengiriman item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? "" : (item == null ? "Semua Status" : item.toString().replace("_", " ")));
                }
            };

            statusFilterComboBox.setCellFactory(factory);
            statusFilterComboBox.setButtonCell(factory.call(null));
            statusFilterComboBox.valueProperty().addListener((obs, oldVal, newVal) -> applyFiltersAndPaginate());
        }
    }

//    private void applyFiltersAndPaginate() {
//        String searchText = (searchField != null && searchField.getText() != null) ? searchField.getText().toLowerCase() : "";
//
//        TipePengiriman selectedTypeEnum = null;
//        if (typeFilterGroup != null) {
//            if (domesticFilterButton != null && domesticFilterButton.isSelected()) selectedTypeEnum = TipePengiriman.DOMESTIK;
//            else if (internationalFilterButton != null && internationalFilterButton.isSelected()) selectedTypeEnum = TipePengiriman.INTERNASIONAL;
//        }
//
//        StatusPengiriman selectedStatus = (statusFilterComboBox != null) ? statusFilterComboBox.getValue() : null;
//
//        final TipePengiriman finalSelectedTypeEnum = selectedTypeEnum;
//
//        this.currentlyDisplayedFilteredList = masterShipmentList.stream()
//            .filter(pengiriman -> {
//                boolean searchMatch = true;
//                if (!searchText.isEmpty()) {
//                    searchMatch = (pengiriman.getIdPengiriman() != null && pengiriman.getIdPengiriman().toLowerCase().contains(searchText)) ||
//                                  (pengiriman.getNomorResi() != null && pengiriman.getNomorResi().toLowerCase().contains(searchText)) ||
//                                  (pengiriman.getTujuan() != null && pengiriman.getTujuan().toLowerCase().contains(searchText)) ||
//                                  (pengiriman.getNamaPengirim() != null && pengiriman.getNamaPengirim().toLowerCase().contains(searchText)) ||
//                                  (pengiriman.getNamaPenerima() != null && pengiriman.getNamaPenerima().toLowerCase().contains(searchText));
//                }                boolean typeMatch = true;
//                if (finalSelectedTypeEnum != null) {
//                    typeMatch = pengiriman.getTipe() == finalSelectedTypeEnum;
//                }
//
//                boolean statusMatch = true;
//                if (selectedStatus != null) {
//                    statusMatch = pengiriman.getStatus() == selectedStatus;
//                }
//                return searchMatch && typeMatch && statusMatch;
//            })
//            .collect(Collectors.toList());
//    }

    private void applyFiltersAndPaginate() {
        String searchText = (searchField != null && searchField.getText() != null) ? searchField.getText().toLowerCase() : "";

        TipePengiriman selectedTypeEnum = null;
        if (typeFilterGroup != null) {
            if (domesticFilterButton != null && domesticFilterButton.isSelected()) selectedTypeEnum = TipePengiriman.DOMESTIK;
            else if (internationalFilterButton != null && internationalFilterButton.isSelected()) selectedTypeEnum = TipePengiriman.INTERNASIONAL;
        }

        StatusPengiriman selectedStatus = (statusFilterComboBox != null) ? statusFilterComboBox.getValue() : null;

        final TipePengiriman finalSelectedTypeEnum = selectedTypeEnum;

        this.currentlyDisplayedFilteredList = masterShipmentList.stream()
                .filter(pengiriman -> {
                    boolean searchMatch = true;
                    if (!searchText.isEmpty()) {
                        searchMatch = (pengiriman.getIdPengiriman() != null && pengiriman.getIdPengiriman().toLowerCase().contains(searchText)) ||
                                (pengiriman.getNomorResi() != null && pengiriman.getNomorResi().toLowerCase().contains(searchText)) ||
                                (pengiriman.getTujuan() != null && pengiriman.getTujuan().toLowerCase().contains(searchText)) ||
                                (pengiriman.getNamaPengirim() != null && pengiriman.getNamaPengirim().toLowerCase().contains(searchText)) ||
                                (pengiriman.getNamaPenerima() != null && pengiriman.getNamaPenerima().toLowerCase().contains(searchText));
                    }
                    boolean typeMatch = finalSelectedTypeEnum == null || pengiriman.getTipe() == finalSelectedTypeEnum;
                    boolean statusMatch = selectedStatus == null || pengiriman.getStatus() == selectedStatus;
                    return searchMatch && typeMatch && statusMatch;
                })
                .collect(Collectors.toList());

        // Ini yang sebelumnya hilang:
        pagedShipmentList.setAll(currentlyDisplayedFilteredList);
    }

    @FXML
    void handleNewShipment() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/AddShipment.fxml"));
            Parent root = loader.load();
            AddShipmentController controller = loader.getController();

            Stage stage = new Stage();
            stage.setTitle("Buat Pengiriman Baru");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(getSceneWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            Pengiriman newShipment = controller.getNewShipment();
            if (newShipment != null) {
                pengirimanRepository.add(newShipment);
                loadDataAndRefreshView();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showErrorDialog("Gagal Memuat Form", "Terjadi kesalahan saat membuka form tambah pengiriman: " + e.getMessage());
        }
    }

    private void handleViewShipmentDetails(Pengiriman pengiriman) {
        if (pengiriman == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TrackingDashboard.fxml"));
            Parent root = loader.load();
            TrackingDashboardController controller = loader.getController();
            controller.setShipment(pengiriman);

            Stage stage = new Stage();
            stage.setTitle("Detail Tracking: " + pengiriman.getIdPengiriman());
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(getSceneWindow());
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorDialog("Gagal Memuat Halaman", "Tidak dapat memuat halaman detail tracking.");
        }
    }

    private void handleEditShipment(Pengiriman pengiriman) {
        if (pengiriman == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/AddShipment.fxml"));
            Parent root = loader.load();
            AddShipmentController controller = loader.getController();
            controller.loadShipmentForEdit(pengiriman);

            Stage stage = new Stage();
            stage.setTitle("Edit Pengiriman: " + pengiriman.getIdPengiriman());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(getSceneWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            Pengiriman updatedShipment = controller.getNewShipment(); 
            if (updatedShipment != null && pengiriman.getIdPengiriman().equals(updatedShipment.getIdPengiriman())) {
                pengirimanRepository.update(updatedShipment);
                loadDataAndRefreshView();
            } else if (updatedShipment != null) {
                 showErrorDialog("Peringatan Edit", "Pengiriman tidak diperbarui karena ID tidak cocok.");
            }
        } catch (Exception e) {
             e.printStackTrace();
            showErrorDialog("Gagal Memperbarui Pengiriman", e.getMessage());
        }
    }

    private void handleDeleteShipment(Pengiriman pengiriman) {
        if (pengiriman == null) return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Hapus");
        alert.setHeaderText("Hapus Pengiriman: " + pengiriman.getIdPengiriman());
        alert.setContentText("Apakah Anda yakin ingin menghapus data pengiriman ini?");
        alert.initOwner(getSceneWindow());

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK){
            boolean removed = pengirimanRepository.remove(pengiriman.getIdPengiriman());
            if (removed) {
                loadDataAndRefreshView();
                System.out.println("Pengiriman " + pengiriman.getIdPengiriman() + " berhasil dihapus.");
            } else {
                showErrorDialog("Gagal Hapus", "Pengiriman dengan ID " + pengiriman.getIdPengiriman() + " tidak ditemukan.");
            }
        }
    }

    private Stage getSceneWindow() {
        return (Stage) shipmentTable.getScene().getWindow();
    }

    private void showErrorDialog(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(getSceneWindow());
        alert.showAndWait();
    }
    
    private void handleLogout() {
        System.out.println("Logout action triggered from Admin Menu");
        SceneController.switchTo("/view/LoginView.fxml"); 
    }

    @FXML
    private void goBack() {
        if (SessionManager.isAdmin()) {
            SceneController.switchTo("/view/AdminDashboard.fxml");
        } else if (SessionManager.isCourier()) {
            SceneController.switchTo("/view/CourierDashboard.fxml");
        }
    }
}