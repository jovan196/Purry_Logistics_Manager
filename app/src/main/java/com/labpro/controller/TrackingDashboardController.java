// TrackingDashboardController.java
package com.labpro.controller;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

import com.labpro.courier.Courier;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.parsel.Parcel; 
import com.labpro.pengiriman.LogStatus;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.pengiriman.StatusPengiriman;
import com.labpro.repository.CourierRepository;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class TrackingDashboardController implements Initializable {

    @FXML private Label trackingTitleLabel;
    @FXML private Label statusLabel;
    @FXML private Label courierLabel;
    @FXML private Label senderLabel;
    @FXML private Label receiverLabel;

    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, String> parcelIdColumn;
    @FXML private TableColumn<Parcel, String> itemTypeColumn;
    @FXML private TableColumn<Parcel, String> dimensionColumn; 
    @FXML private TableColumn<Parcel, String> weightColumn;

    @FXML private TableView<LogStatus> logTable;
    @FXML private TableColumn<LogStatus, LocalDateTime> datetimeColumn;
    @FXML private TableColumn<LogStatus, StatusPengiriman> logStatusColumn;
    @FXML private TableColumn<LogStatus, String> messageColumn;

    private CourierRepository courierRepository; 

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.courierRepository = new CourierRepository("data/courier.json", new JSONDataStoreAdapter()); 

        // tabel parsel
        parcelIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        itemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("jenisBarang"));
        dimensionColumn.setCellValueFactory(new PropertyValueFactory<>("dimensi")); 
        weightColumn.setCellValueFactory(new PropertyValueFactory<>("berat"));

        // tabel logstatus
        datetimeColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        logStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));

        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM uuuu, HH:mm:ss");
        datetimeColumn.setCellFactory(column -> new TableCell<LogStatus, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatter.format(item));
            }
        });
    }

    public void loadShipmentData(Pengiriman shipment) {
        if (shipment == null) {
            System.err.println("Data pengiriman tidak valid (null) di TrackingDashboard.");
            return;
        }

        // Set info dasar
        trackingTitleLabel.setText("Tracking Pengiriman: " + shipment.getIdPengiriman());
        statusLabel.setText(shipment.getStatus().toString().replace("_", " "));
        senderLabel.setText(shipment.getNamaPengirim() + " / " + shipment.getNoTelpPengirim());
        receiverLabel.setText(shipment.getNamaPenerima() + " / " + shipment.getNoTelpPenerima());

        String idKurir = shipment.getIdCourier();
        if (idKurir != null && !idKurir.isEmpty()) {
            Courier courier = courierRepository.findById(idKurir);
            courierLabel.setText(courier.getName());
        } else {
            courierLabel.setText("- Belum Ditetapkan -");
        }

        if (shipment.getDaftarParsel() != null) {
            parcelTable.setItems(FXCollections.observableArrayList(shipment.getDaftarParsel()));
        }

        if (shipment.getLogStatus() != null) {
            logTable.setItems(FXCollections.observableArrayList(shipment.getLogStatus()));
        }
    }
}