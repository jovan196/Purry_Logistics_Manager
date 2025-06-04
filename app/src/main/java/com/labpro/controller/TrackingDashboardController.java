package com.labpro.controller;

import com.labpro.auth.Courier;
import com.labpro.pengiriman.LogStatus;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.parsel.Parcel;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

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
    @FXML private TableColumn<LogStatus, Pengiriman.StatusPengiriman> logStatusColumn;
    @FXML private TableColumn<LogStatus, String> messageColumn;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm:ss");

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        parcelIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        itemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("jenisBarang"));

        dimensionColumn.setCellValueFactory(new PropertyValueFactory<>("dimensi")); 
        weightColumn.setCellValueFactory(new PropertyValueFactory<>("berat"));

        datetimeColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        logStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
    }

    public void loadShipmentData(Pengiriman shipment) {
        if (shipment == null) {
            System.err.println("Data pengiriman tidak valid (null).");
            return;
        }

        trackingTitleLabel.setText("Tracking Pengiriman: " + shipment.getIdPengiriman());
        statusLabel.setText(shipment.getStatus().toString());
        senderLabel.setText(shipment.getNamaPengirim() + " / " + shipment.getNoTelpPengirim());
        receiverLabel.setText(shipment.getNamaPenerima() + " / " + shipment.getNoTelpPenerima());

        if (shipment.getNamaPengirim() != null) {
            courierLabel.setText(shipment.getNamaPengirim());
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