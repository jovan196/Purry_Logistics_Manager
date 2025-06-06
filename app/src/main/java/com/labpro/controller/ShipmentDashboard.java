package com.labpro.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.*;

import com.labpro.pengiriman.Pengiriman;
import com.labpro.pengiriman.pencarian.SearchCriteria;
import com.labpro.pengiriman.pencarian.Searcher;
import com.labpro.pengiriman.pencarian.ShipmentSearcher;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ShipmentDashboard implements Initializable {

    @FXML private TableView<Pengiriman> shipmentTable;
    @FXML private TableColumn<Pengiriman, String> idColumn;
    @FXML private TableColumn<Pengiriman, String> destinationColumn;
    @FXML private TableColumn<Pengiriman, String> typeColumn;
    @FXML private TableColumn<Pengiriman, Pengiriman.StatusPengiriman> statusColumn;
    @FXML private TableColumn<Pengiriman, LocalDateTime> createdDateColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<Pengiriman.StatusPengiriman> statusFilterComboBox;
    @FXML private ToggleButton allFilterButton;
    @FXML private ToggleButton domesticFilterButton;
    @FXML private ToggleButton internationalFilterButton;

    @FXML private Button newShipmentButton;

    private ObservableList<Pengiriman> shipmentList = FXCollections.observableArrayList();
    private ShipmentSearcher<Pengiriman> searcher;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Setup tabel
        idColumn.setCellValueFactory(new PropertyValueFactory<>("idPengiriman"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("tujuan"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("tipe")); // Menggunakan method getTipe()
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        createdDateColumn.setCellValueFactory(new PropertyValueFactory<>("tanggalDibuat"));

        // Setup filter status
        statusFilterComboBox.setItems(FXCollections.observableArrayList(Pengiriman.StatusPengiriman.values()));

        // Masukkan data dummy
        loadDataFromJson();
        searcher = new Searcher<>(shipmentList);
        shipmentTable.setItems(shipmentList);
    }

    private void loadDataFromJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());

            CollectionType listType = mapper.getTypeFactory()
                    .constructCollectionType(List.class, Pengiriman.class);

            List<Pengiriman> pengirimanData = mapper.readValue(
                    new File("app/data/pengiriman.json"), listType);

            shipmentList.setAll(pengirimanData);

        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Gagal Membaca Data");
            alert.setContentText("Gagal memuat data pengiriman dari JSON.");
            alert.showAndWait();
        }
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText();
        String tipe = "All";
        if (domesticFilterButton.isSelected()) tipe = "Domestik";
        else if (internationalFilterButton.isSelected()) tipe = "Internasional";
        Pengiriman.StatusPengiriman status = statusFilterComboBox.getValue();

        SearchCriteria criteria = new SearchCriteria(keyword, tipe, status);
        Collection<? extends Pengiriman> result = searcher.search(criteria);
        shipmentTable.setItems(FXCollections.observableArrayList(result));
    }

    @FXML
    void handleNewShipment() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/labpro/view/AddShipment.fxml"));
            Parent root = loader.load();

            AddShipmentController controller = loader.getController();

            Stage stage = new Stage();
            stage.setTitle("Buat Pengiriman Baru");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            
            stage.showAndWait();

            Pengiriman newShipment = controller.getNewShipment();
            if (newShipment != null) {
                shipmentList.add(newShipment);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleViewShipmentDetails() {
        Pengiriman selectedShipment = shipmentTable.getSelectionModel().getSelectedItem();

        if (selectedShipment == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Tidak Ada Pilihan");
            alert.setHeaderText(null);
            alert.setContentText("Silakan pilih salah satu pengiriman dari tabel untuk melihat detail.");
            alert.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/labpro/view/TrackingDashboard.fxml"));
            Parent root = loader.load();
            TrackingDashboardController controller = loader.getController();

            controller.loadShipmentData(selectedShipment);

            Stage stage = new Stage();
            stage.setTitle("Detail Tracking Pengiriman: " + selectedShipment.getIdPengiriman());
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL); 
            stage.initOwner(shipmentTable.getScene().getWindow()); 
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Gagal Memuat Halaman");
            alert.setContentText("Tidak dapat memuat halaman detail tracking.");
            alert.showAndWait();
        }
    }
}