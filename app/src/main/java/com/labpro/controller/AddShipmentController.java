// AddShipmentController.java
package com.labpro.controller;

import com.labpro.courier.Courier;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.parsel.Parcel;
import com.labpro.pengiriman.*;
import com.labpro.pengiriman.Pengiriman.TipePengiriman;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.PengirimanRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class AddShipmentController implements Initializable {
    @FXML private Label idLabel;
    @FXML private Label resiLabel;
    @FXML private HBox infoBox;
    @FXML private TextField tujuan;
    @FXML private TextField namaPengirim;
    @FXML private TextField telpPengirim;
    @FXML private TextField namaPenerima;
    @FXML private TextField telpPenerima;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;    @FXML private ComboBox<TipePengiriman> tipePengirimanComboBox;
    @FXML private ComboBox<Courier> courierComboBox;
    @FXML private ComboBox<StatusPengiriman> statusComboBox;
    @FXML private VBox customsInfoBox;
    @FXML private TextField kodePajak;
    @FXML private TextField pathDokumenPdf;
    
    // Parcel selection components
    @FXML private VBox parcelSelectionBox;
    @FXML private ComboBox<Parcel> availableParcelComboBox;
    @FXML private ListView<Parcel> selectedParcelListView;
    
    // State variables
    private Pengiriman newOrUpdatedShipment = null;
    private Pengiriman pengirimanToEdit = null;
    private ObservableList<Parcel> selectedParcels;

    // Repositories
    private PengirimanRepository pengirimanRepository;
    private CourierRepository courierRepository;
    private ParcelRepository parcelRepository;    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.pengirimanRepository = PengirimanRepository.getInstance();
        this.courierRepository = new CourierRepository("data/courier.json", new JSONDataStoreAdapter());
        this.parcelRepository = new ParcelRepository("data/parsel.json", new JSONDataStoreAdapter());
        
        // Initialize selected parcels list
        selectedParcels = FXCollections.observableArrayList();
        selectedParcelListView.setItems(selectedParcels);
        
        // Setup info box visibility
        if (infoBox != null) {
            infoBox.setVisible(false);
            infoBox.setManaged(false);
        }
        
        // Setup shipment type combo box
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
        
        // Setup customs info box visibility
        if (customsInfoBox != null) {
            customsInfoBox.setVisible(false);
            customsInfoBox.setManaged(false);
        }
          // Setup courier combo box
        setupCourierComboBox();
        
        // Setup status combo box
        setupStatusComboBox();
        
        // Setup parcel combo box
        setupParcelComboBox();
    }    public void loadShipmentForEdit(Pengiriman pengiriman) {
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
          // Set courier selection
        if (courierComboBox != null && pengiriman.getIdCourier() != null) {
            Courier courier = courierRepository.findById(pengiriman.getIdCourier());
            if (courier != null) {
                courierComboBox.setValue(courier);
            }
        }
        
        // Set status selection
        if (statusComboBox != null) {
            statusComboBox.setValue(pengiriman.getStatus());
        }
        
        // Load existing parcels
        selectedParcels.clear();
        selectedParcels.addAll(pengiriman.getDaftarParsel());
        loadAvailableParcels(); // Refresh available parcels        tipePengirimanComboBox.setDisable(true);
        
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
    }    @FXML
    void handleSave() {
        try {
            String tujuanText = this.tujuan.getText();
            String namaPengirimText = this.namaPengirim.getText();
            String telpPengirimText = this.telpPengirim.getText();
            String namaPenerimaText = this.namaPenerima.getText();
            String telpPenerimaText = this.telpPenerima.getText();
              // Validate courier and status selection
            Courier selectedCourier = courierComboBox.getSelectionModel().getSelectedItem();
            StatusPengiriman selectedStatus = statusComboBox.getSelectionModel().getSelectedItem();
            
            if (selectedStatus == null) {
                throw new IllegalArgumentException("Status harus dipilih."); // kalo statusnya null
            }
            
            // Business logic: If status is DIKIRIM, courier must be selected 
            if (selectedStatus == StatusPengiriman.DIKIRIM && selectedCourier == null) {
                throw new IllegalArgumentException("Kurir harus dipilih untuk status DIKIRIM.");
            }
            
            // Business logic: Automatically set status to DIKIRIM when courier is assigned (if status is MENUNGGU_KURIR)
            if (selectedCourier != null && selectedStatus == StatusPengiriman.MENUNGGU_KURIR) {
                selectedStatus = StatusPengiriman.DIKIRIM;
                statusComboBox.setValue(selectedStatus);
            }
            
            // Validate parcel selection for new shipments
            if (pengirimanToEdit == null && selectedParcels.isEmpty()) {
                throw new IllegalArgumentException("Minimal satu parsel harus dipilih.");
            }            if (pengirimanToEdit != null) { // Mode Update
                pengirimanToEdit.setTujuan(tujuanText);
                pengirimanToEdit.setNamaPengirim(namaPengirimText);
                pengirimanToEdit.setNoTelpPengirim(telpPengirimText);
                pengirimanToEdit.setNamaPenerima(namaPenerimaText);                pengirimanToEdit.setNoTelpPenerima(telpPenerimaText);
                pengirimanToEdit.setIdCourier(selectedCourier != null ? selectedCourier.getId() : null);
                pengirimanToEdit.setStatus(selectedStatus);
                pengirimanToEdit.setTanggalDiperbarui(java.time.LocalDateTime.now());
                
                // Update parcels - mark old parcels as unregistered
                for (Parcel oldParcel : pengirimanToEdit.getDaftarParsel()) {
                    oldParcel.setRegistered(false);
                }
                parcelRepository.saveAll(parcelRepository.findAll());
                
                // Clear old parcels and add new ones
                pengirimanToEdit.getDaftarParsel().clear();
                for (Parcel parcel : selectedParcels) {
                    pengirimanToEdit.tambahParsel(parcel);
                    parcel.setRegistered(true);
                }                // Update customs info for international shipments
                if (pengirimanToEdit instanceof PengirimanInternasional) {
                    PengirimanInternasional pi = (PengirimanInternasional) pengirimanToEdit;
                    pi.setCustomsInfo(new CustomsInformation(kodePajak.getText(), pathDokumenPdf.getText())); 
                }
                
                // Save changes to repositories
                parcelRepository.saveAll(parcelRepository.findAll());
                pengirimanRepository.update(pengirimanToEdit);
                
                this.newOrUpdatedShipment = pengirimanToEdit;            } else { // Mode Tambah Baru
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
                
                this.newOrUpdatedShipment.setIdCourier(selectedCourier != null ? selectedCourier.getId() : null);
                this.newOrUpdatedShipment.setStatus(selectedStatus);
                this.newOrUpdatedShipment.setTanggalDiperbarui(java.time.LocalDateTime.now());
                
                // Add selected parcels to shipment
                for (Parcel parcel : selectedParcels) {
                    this.newOrUpdatedShipment.tambahParsel(parcel);
                    parcel.setRegistered(true);
                }
                
                // Save the new shipment and parcel changes
                pengirimanRepository.add(this.newOrUpdatedShipment);
                parcelRepository.saveAll(parcelRepository.findAll());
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
    
    private void setupCourierComboBox() {
        if (courierComboBox != null) {
            List<Courier> couriers = courierRepository.findAll();
            courierComboBox.setItems(FXCollections.observableArrayList(couriers));
            
            // Custom converter to display courier name and ID
            courierComboBox.setConverter(new StringConverter<Courier>() {
                @Override
                public String toString(Courier courier) {
                    return courier != null ? courier.getName() + " (" + courier.getId() + ")" : "";
                }

                @Override
                public Courier fromString(String string) {
                    return null; // Not needed for this use case
                }
            });
            
            courierComboBox.setPromptText("Pilih Kurir");
        }    }
    
    private void setupStatusComboBox() {
        if (statusComboBox != null) {
            statusComboBox.getItems().setAll(StatusPengiriman.values());
            statusComboBox.setValue(StatusPengiriman.MENUNGGU_KONFIRMASI);
            statusComboBox.setPromptText("Pilih Status");
            
            // Custom converter to display readable status names
            statusComboBox.setConverter(new StringConverter<StatusPengiriman>() {
                @Override
                public String toString(StatusPengiriman status) {
                    if (status != null) {
                        return switch (status) {
                            case MENUNGGU_KONFIRMASI -> "Menunggu Konfirmasi";
                            case DIPROSES -> "Diproses";
                            case MENUNGGU_KURIR -> "Menunggu Kurir";
                            case DIKIRIM -> "Dikirim";
                            case TIBA_DI_TUJUAN -> "Tiba di Tujuan";
                            case GAGAL -> "Gagal";
                        };
                    }
                    return "";
                }

                @Override
                public StatusPengiriman fromString(String string) {
                    return null; // Not needed for this use case
                }
            });
        }
    }
    
    private void setupParcelComboBox() {
        if (availableParcelComboBox != null) {
            loadAvailableParcels();
            
            // Custom converter to display parcel info
            availableParcelComboBox.setConverter(new StringConverter<Parcel>() {
                @Override
                public String toString(Parcel parcel) {
                    if (parcel != null) {
                        return String.format("%s - %s (%dx%dx%d, %dg)", 
                            parcel.getId(), parcel.getJenis(),
                            parcel.getDimensiP(), parcel.getDimensiL(), 
                            parcel.getDimensiT(), parcel.getBerat());
                    }
                    return "";
                }

                @Override
                public Parcel fromString(String string) {
                    return null; // Not needed
                }
            });
            
            availableParcelComboBox.setPromptText("Pilih parsel yang tersedia");
        }
        
        // Setup ListView cell factory for better display
        if (selectedParcelListView != null) {
            selectedParcelListView.setCellFactory(listView -> new ListCell<Parcel>() {
                @Override
                protected void updateItem(Parcel parcel, boolean empty) {
                    super.updateItem(parcel, empty);
                    if (empty || parcel == null) {
                        setText(null);
                    } else {
                        setText(String.format("%s - %s (%dx%dx%d, %dg)", 
                            parcel.getId(), parcel.getJenis(),
                            parcel.getDimensiP(), parcel.getDimensiL(), 
                            parcel.getDimensiT(), parcel.getBerat()));
                    }
                }
            });
        }
    }
    
    private void loadAvailableParcels() {
        if (availableParcelComboBox != null) {
            List<Parcel> allParcels = parcelRepository.findAll();
            
            // Filter out already selected parcels and registered parcels
            List<Parcel> availableParcels = allParcels.stream()
                .filter(p -> !p.isRegistered() && !selectedParcels.contains(p))
                .collect(Collectors.toList());
                
            availableParcelComboBox.setItems(FXCollections.observableArrayList(availableParcels));
        }
    }
    
    @FXML
    private void handleAddParcel() {
        Parcel selectedParcel = availableParcelComboBox.getSelectionModel().getSelectedItem();
        if (selectedParcel != null) {
            selectedParcels.add(selectedParcel);
            loadAvailableParcels(); // Refresh available parcels
            availableParcelComboBox.getSelectionModel().clearSelection();
        } else {
            showAlert("Peringatan", "Silakan pilih parsel yang akan ditambahkan.");
        }
    }
}
