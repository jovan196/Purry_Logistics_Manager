package com.labpro.controller;

import com.labpro.courier.Courier;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.pengiriman.*;
import com.labpro.pengiriman.Pengiriman.TipePengiriman;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.PengirimanRepository;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

public class AddShipmentController implements Initializable {
    @FXML private Label idLabel;
    @FXML private Label resiLabel;
    @FXML private HBox infoBox;
    @FXML private TextField tujuan;
    @FXML private TextField namaPengirim;
    @FXML private TextField telpPengirim;
    @FXML private TextField namaPenerima;
    @FXML private TextField telpPenerima;
    @FXML private TextField idCourier;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private ComboBox<TipePengiriman> tipePengirimanComboBox;
    @FXML private VBox customsInfoBox;
    @FXML private TextField kodePajak;
    @FXML private TextField pathDokumenPdf;
    
    // Variabel state
    private Pengiriman newOrUpdatedShipment = null;
    private Pengiriman pengirimanToEdit = null;

    // Repositories
    private PengirimanRepository pengirimanRepository;
    private CourierRepository courierRepository;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.pengirimanRepository = PengirimanRepository.getInstance();
        this.courierRepository = new CourierRepository("data/courier.json", new JSONDataStoreAdapter());
        
        if (infoBox != null) {
            infoBox.setVisible(false);
            infoBox.setManaged(false);
        }
        if (tipePengirimanComboBox != null) {
            tipePengirimanComboBox.getItems().setAll(TipePengiriman.values());
            tipePengirimanComboBox.setValue(TipePengiriman.DOMESTIK);
            tipePengirimanComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
                boolean isInternasional = newVal == TipePengiriman.INTERNASIONAL;
                if (customsInfoBox != null) {
                    customsInfoBox.setVisible(isInternasional);
                    customsInfoBox.setManaged(isInternasional);
                }
            });
        }
        if (customsInfoBox != null) {
            customsInfoBox.setVisible(false);
            customsInfoBox.setManaged(false);
        }
    }

    public void loadShipmentForEdit(Pengiriman pengiriman) {
        this.pengirimanToEdit = pengiriman;
        
        if (infoBox != null) {
            infoBox.setVisible(true);
            infoBox.setManaged(true);
        }
        if(idLabel != null) idLabel.setText(pengiriman.getIdPengiriman());
        if(resiLabel != null) resiLabel.setText(pengiriman.getNomorResi());
        
        tujuan.setText(pengiriman.getTujuan());
        namaPengirim.setText(pengiriman.getNamaPengirim());
        telpPengirim.setText(pengiriman.getNoTelpPengirim());
        namaPenerima.setText(pengiriman.getNamaPenerima());
        telpPenerima.setText(pengiriman.getNoTelpPenerima());
        idCourier.setText(pengiriman.getIdCourier());
        

        tipePengirimanComboBox.setDisable(true); 

        if (pengiriman instanceof PengirimanInternasional) {
            PengirimanInternasional pi = (PengirimanInternasional) pengiriman;
            tipePengirimanComboBox.setValue(TipePengiriman.INTERNASIONAL);
            CustomsInformation ci = pi.getCustomsInfo();
            if (ci != null) {
                kodePajak.setText(ci.getKodePajak());
                pathDokumenPdf.setText(ci.getPathDokumenPdf());
            }
        } else {
            tipePengirimanComboBox.setValue(TipePengiriman.DOMESTIK);
        }
        saveButton.setText("Update");
    }

    public Pengiriman getNewShipment() {
        return newOrUpdatedShipment;
    }

    @FXML
    void handleSave() {
        try {
            String tujuanText = this.tujuan.getText();
            String namaPengirimText = this.namaPengirim.getText();
            String telpPengirimText = this.telpPengirim.getText();
            String namaPenerimaText = this.namaPenerima.getText();
            String telpPenerimaText = this.telpPenerima.getText();
            String idKurirText = this.idCourier.getText();
            
            if (idKurirText == null || idKurirText.trim().isEmpty()) {
                throw new IllegalArgumentException("ID Kurir harus diisi.");
            }
            if (courierRepository.findById(idKurirText.trim()) == null) {
                throw new IllegalArgumentException("Kurir dengan ID '" + idKurirText + "' tidak ditemukan.");
            }

            if (pengirimanToEdit != null) { // Mode Update
                pengirimanToEdit.setTujuan(tujuanText);
                pengirimanToEdit.setNamaPengirim(namaPengirimText);
                pengirimanToEdit.setNoTelpPengirim(telpPengirimText);
                pengirimanToEdit.setNamaPenerima(namaPenerimaText);
                pengirimanToEdit.setNoTelpPenerima(telpPenerimaText);
                pengirimanToEdit.setIdCourier(idKurirText.trim());
                if (pengirimanToEdit instanceof PengirimanInternasional) {
                    PengirimanInternasional pi = (PengirimanInternasional) pengirimanToEdit;
                    pi.setCustomsInfo(new CustomsInformation(kodePajak.getText(), pathDokumenPdf.getText())); 
                }
                this.newOrUpdatedShipment = pengirimanToEdit;

            } else { // Mode Tambah Baru
                TipePengiriman tipe = tipePengirimanComboBox.getValue();
                if (tipe == TipePengiriman.INTERNASIONAL) {
                    String kodePajakText = this.kodePajak.getText();
                    if (kodePajakText == null || kodePajakText.trim().isEmpty()) {
                        throw new IllegalArgumentException("Kode pajak tidak boleh kosong.");
                    }
                    CustomsInformation customsInfo = new CustomsInformation(kodePajakText, this.pathDokumenPdf.getText());
                    this.newOrUpdatedShipment = new PengirimanInternasional(tujuanText, namaPengirimText, telpPengirimText, namaPenerimaText, telpPenerimaText, customsInfo);
                } else {
                    this.newOrUpdatedShipment = new Pengiriman(tujuanText, namaPengirimText, telpPengirimText, namaPenerimaText, telpPenerimaText);
                }
                this.newOrUpdatedShipment.setIdCourier(idKurirText.trim());
            }
            
            closeWindow();
        } catch (IllegalArgumentException e) {
            showAlert("Error Validasi", e.getMessage());
        }
    }

    @FXML
    void handlePilihDokumenPajak(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Dokumen Pajak PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File selectedFile = fileChooser.showOpenDialog(getSceneWindow());
        if (selectedFile != null) {
            pathDokumenPdf.setText(selectedFile.getAbsolutePath());
        }
    }

    @FXML
    void handleCancel() {
        closeWindow();
    }

    private Stage getSceneWindow() {
        return (Stage) saveButton.getScene().getWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(getSceneWindow());
        alert.showAndWait();
    }
}
