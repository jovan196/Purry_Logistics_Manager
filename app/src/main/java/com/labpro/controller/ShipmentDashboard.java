package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ResourceBundle;

import com.labpro.pengiriman.Pengiriman;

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
    @FXML private Button newShipmentButton;

    private ObservableList<Pengiriman> shipmentList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Setup tabel
        idColumn.setCellValueFactory(new PropertyValueFactory<>("idPengiriman"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("tujuan"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("tipe")); // Menggunakan method getTipe()
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        createdDateColumn.setCellValueFactory(new PropertyValueFactory<>("tanggalDibuat"));

        // Masukkan data dummy
        loadDummyData();
        shipmentTable.setItems(shipmentList);
    }

    private void loadDummyData() {
        try {
            shipmentList.add(new Pengiriman("1001", "SPX001", "Jl. Merdeka No. 1", "John Doe", "081234567890", "Jane Roe", "087654321098"));
            shipmentList.add(new Pengiriman("1002", "SPX002", "Jl. Sudirman No. 2", "Budi Santoso", "081234567891", "Siti Aminah", "087654321097"));
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        }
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