// File: TrackingDashboardController.java
package com.labpro.controller;

import com.labpro.courier.Courier;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.parsel.Parcel;
import com.labpro.pengiriman.LogStatus;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.repository.CourierRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;



public class TrackingDashboardController implements Initializable {

    // ... FXML lainnya untuk Label, dll. ...
    @FXML private Label trackingTitleLabel;
    @FXML private Label statusLabel;
    @FXML private Label courierLabel;
    @FXML private Label senderLabel;
    @FXML private Label receiverLabel;

    // 1. Deklarasikan TableView dan semua TableColumn untuk Parsel
    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, String> parcelIdColumn;
    @FXML private TableColumn<Parcel, String> dimensionColumn;
    @FXML private TableColumn<Parcel, String> weightColumn;
    @FXML private TableColumn<Parcel, String> itemTypeColumn;

    // (Asumsi) Deklarasi untuk Log Status Table
    @FXML private TableView<LogStatus> logTable;
    @FXML private TableColumn<LogStatus, String> datetimeColumn;
    @FXML private TableColumn<LogStatus, String> logStatusColumn;
    @FXML private TableColumn<LogStatus, String> messageColumn;
    
    private Pengiriman currentShipment;
    private CourierRepository courierRepository;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        courierRepository = new CourierRepository("data/courier.json",new JSONDataStoreAdapter());

        parcelIdColumn.setCellValueFactory(new PropertyValueFactory<>("id")); 

        itemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("jenis")); 

        dimensionColumn.setCellValueFactory(cellData -> {
            Parcel p = cellData.getValue();
            String dimensions = String.format("%d x %d x %d cm", p.getDimensiP(), p.getDimensiL(), p.getDimensiT());
            return new SimpleStringProperty(dimensions);
        });
        
        weightColumn.setCellValueFactory(cellData -> {
            String weight = cellData.getValue().getBerat() + " g";
            return new SimpleStringProperty(weight);
        });

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        datetimeColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getTimestamp().format(formatter))
        );
        logStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
    }

    public void setShipment(Pengiriman shipment) {
        this.currentShipment = shipment;
        displayShipmentDetails();
    }

    private void displayShipmentDetails() {
        if (currentShipment == null) return;

        trackingTitleLabel.setText("Tracking Pengiriman: " + currentShipment.getNomorResi());
        statusLabel.setText(currentShipment.getStatus().toString());
        senderLabel.setText(currentShipment.getNamaPengirim() + " / " + currentShipment.getNoTelpPengirim());
        receiverLabel.setText(currentShipment.getNamaPenerima() + " / " + currentShipment.getNoTelpPenerima());

        // Penanganan aman untuk courier
        String idKurir = currentShipment.getIdCourier();
        if (idKurir == null) {
            courierLabel.setText("Belum ada kurir");
        } else {
            Courier courier = courierRepository.findById(idKurir);
            if (courier != null) {
                courierLabel.setText(courier.getName());
            } else {
                courierLabel.setText("Unknown Courier");
            }
        }

        parcelTable.setItems(FXCollections.observableArrayList(currentShipment.getDaftarParsel()));
        logTable.setItems(FXCollections.observableArrayList(currentShipment.getLogStatus()));
    }
}