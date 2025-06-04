package com.labpro.controller;

import com.labpro.pengiriman.Pengiriman;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddShipmentController {

    @FXML private TextField idField;
    @FXML private TextField resiField;
    @FXML private TextField tujuanField;
    @FXML private TextField namaPengirimField;
    @FXML private TextField telpPengirimField;
    @FXML private TextField namaPenerimaField;
    @FXML private TextField telpPenerimaField;
    @FXML private Button saveButton;
    
    private Pengiriman newShipment = null;

    public Pengiriman getNewShipment() {
        return newShipment;
    }

    @FXML
    void handleSave() {
        try {
            newShipment = new Pengiriman(
                idField.getText(),
                resiField.getText(),
                tujuanField.getText(),
                namaPengirimField.getText(),
                telpPengirimField.getText(),
                namaPenerimaField.getText(),
                telpPenerimaField.getText()
            );
            closeWindow();

        } catch (IllegalArgumentException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error Validasi");
            alert.setHeaderText("Data yang dimasukkan tidak valid.");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }
}