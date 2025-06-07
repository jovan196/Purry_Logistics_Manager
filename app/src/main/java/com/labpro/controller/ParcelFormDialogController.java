package com.labpro.controller;

import java.util.List;

import com.labpro.parsel.Parcel;
import com.labpro.repository.ParcelRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ParcelFormDialogController {

    @FXML private Label headerLabel;
    @FXML private TextField idField;
    @FXML private TextField dimensiPField;
    @FXML private TextField dimensiLField;
    @FXML private TextField dimensiTField;
    @FXML private TextField beratField;
    @FXML private TextField jenisField;
    @FXML private Button saveButton;
    @FXML private Label statusLabel;

    private ParcelRepository parcelRepository;
    private Parcel editingParcel = null;
    private boolean saveClicked = false;
    private Stage dialogStage;
    private Runnable onSaveCallback;

    public void setParcelRepository(ParcelRepository parcelRepository) {
        this.parcelRepository = parcelRepository;
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setOnSaveCallback(Runnable callback) {
        this.onSaveCallback = callback;
    }

    /**
     * Set the parcel to be edited. If null, this is for adding a new parcel.
     */
    public void setParcel(Parcel parcel) {
        this.editingParcel = parcel;
        if (parcel != null) {
            // Edit mode
            headerLabel.setText("Edit Parsel");
            saveButton.setText("Update");
            populateFields(parcel);
        } else {
            // Add mode
            headerLabel.setText("Tambah Parsel Baru");
            saveButton.setText("Simpan");
        }
    }

    private void populateFields(Parcel parcel) {
        idField.setText(parcel.getId());
        dimensiPField.setText(String.valueOf(parcel.getDimensiP()));
        dimensiLField.setText(String.valueOf(parcel.getDimensiL()));
        dimensiTField.setText(String.valueOf(parcel.getDimensiT()));
        beratField.setText(String.valueOf(parcel.getBerat()));
        jenisField.setText(parcel.getJenis());
    }

    @FXML
    private void handleSave() {
        try {
            String id = idField.getText().trim();
            String dimensiPText = dimensiPField.getText().trim();
            String dimensiLText = dimensiLField.getText().trim();
            String dimensiTText = dimensiTField.getText().trim();
            String beratText = beratField.getText().trim();
            String jenis = jenisField.getText().trim();

            // Validation
            if (id.isEmpty() || dimensiPText.isEmpty() || dimensiLText.isEmpty() || 
                dimensiTText.isEmpty() || beratText.isEmpty() || jenis.isEmpty()) {
                showStatus("Semua field harus diisi!", true);
                return;
            }

            int dimensiP = Integer.parseInt(dimensiPText);
            int dimensiL = Integer.parseInt(dimensiLText);
            int dimensiT = Integer.parseInt(dimensiTText);
            int berat = Integer.parseInt(beratText);

            if (dimensiP <= 0 || dimensiL <= 0 || dimensiT <= 0 || berat <= 0) {
                showStatus("Dimensi dan berat harus bernilai positif!", true);
                return;
            }

            List<Parcel> parcels = parcelRepository.findAll();

            if (editingParcel == null) {
                // Adding new parcel
                boolean idExists = parcels.stream().anyMatch(p -> p.getId().equalsIgnoreCase(id));
                if (idExists) {
                    showStatus("ID parsel sudah ada!", true);
                    return;
                }

                Parcel newParcel = new Parcel(id, dimensiP, dimensiL, dimensiT, berat, jenis);
                parcels.add(newParcel);
                showStatus("Parsel berhasil ditambahkan!", false);
            } else {
                // Editing existing parcel
                if (editingParcel.isRegistered()) {
                    showStatus("Parsel yang sudah registered tidak dapat diubah!", true);
                    return;
                }

                // Check if new ID conflicts with existing parcels (excluding current)
                boolean idConflict = parcels.stream()
                        .anyMatch(p -> !p.getId().equals(editingParcel.getId()) && 
                                      p.getId().equalsIgnoreCase(id));
                if (idConflict) {
                    showStatus("ID parsel sudah ada!", true);
                    return;
                }

                // Update the parcel object directly in the list
                for (Parcel p : parcels) {
                    if (p.getId().equals(editingParcel.getId())) {
                        p.setId(id);
                        p.setDimensiP(dimensiP);
                        p.setDimensiL(dimensiL);
                        p.setDimensiT(dimensiT);
                        p.setBerat(berat);
                        p.setJenis(jenis);
                        break;
                    }
                }
                showStatus("Parsel berhasil diperbarui!", false);
            }

            // Save to repository
            parcelRepository.saveAll(parcels);
            saveClicked = true;

            // Call the callback to refresh the main table
            if (onSaveCallback != null) {
                onSaveCallback.run();
            }

            // Close dialog after a short delay to show status message
            javafx.application.Platform.runLater(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    // Ignore
                }
                dialogStage.close();
            });

        } catch (NumberFormatException e) {
            showStatus("Dimensi dan berat harus berupa angka!", true);
        } catch (Exception e) {
            showStatus("Terjadi kesalahan: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setTextFill(isError ? javafx.scene.paint.Color.RED : javafx.scene.paint.Color.GREEN);
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }
}
