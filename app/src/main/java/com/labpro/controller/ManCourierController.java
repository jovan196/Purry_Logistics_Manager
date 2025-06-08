package com.labpro.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import com.labpro.courier.Courier;
import com.labpro.courier.Gender;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.pengiriman.LogStatus;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.pengiriman.StatusPengiriman;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.PengirimanRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

public class ManCourierController {

    @FXML private TableView<Courier> TabelManagementKurir;
    @FXML private TableColumn<Courier, ImageView> fotoprofilkurirColumn;
    @FXML private TableColumn<Courier, String> namakurirColumn;
    @FXML private TableColumn<Courier, String> genderkurirColumn;
    @FXML private TableColumn<Courier, String> tanggallahirColumn;
    @FXML private TableColumn<Courier, Void> actionColumn;

    private CourierRepository courierRepository;
    private PengirimanRepository pengirimanRepository;

    @FXML
    public void initialize() {
        courierRepository = new CourierRepository("data/courier.json", new JSONDataStoreAdapter());
        pengirimanRepository = PengirimanRepository.getInstance();

        TabelManagementKurir.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        fotoprofilkurirColumn.setCellValueFactory(cellData -> {
            ImageView imageView = new ImageView(cellData.getValue().getFotoProfil());
            double radius = 20;
            imageView.setFitWidth(radius * 2);
            imageView.setFitHeight(radius * 2);
            imageView.setPreserveRatio(false);
            Circle clip = new Circle(radius, radius, radius);
            imageView.setClip(clip);
            return new javafx.beans.property.SimpleObjectProperty<>(imageView);
        });

        namakurirColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getName()));
        genderkurirColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getGender().toString()));
        tanggallahirColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getBirthDate().toString()));

        addActionButtonToTable();
        loadManCourier();
    }

    private void addActionButtonToTable() {
        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button readButton = new Button("\uD83D\uDCC4"); // 📄 paper icon
            {
                readButton.getStyleClass().add("read-button");
                readButton.setOnAction(event -> {
                    Courier courier = getTableView().getItems().get(getIndex());
                    showCourierAlert(courier);
                });
                // Show 'Read' text on hover, paper icon otherwise
                readButton.setOnMouseEntered(e -> readButton.setText("Read"));
                readButton.setOnMouseExited(e -> readButton.setText("\uD83D\uDCC4"));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : readButton);
            }
        });
    }

    private void showCourierAlert(Courier courier) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Detail Kurir");
        alert.setHeaderText("Detail Kurir");
        alert.setContentText("Nama: " + courier.getName() + "\n" +
                "Gender: " + courier.getGender() + "\n" +
                "Tanggal Lahir: " + courier.getBirthDate());
        ButtonType updateButton = new ButtonType("Update");
        ButtonType deleteButton = new ButtonType("Delete");
        ButtonType closeButton = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(updateButton, deleteButton, closeButton);
        alert.showAndWait().ifPresent(type -> {
            if (type == updateButton) {
                showUpdateCourierDialog(courier);
            } else if (type == deleteButton) {
                deleteCourier(courier);
                loadManCourier();
            }
        });
    }

    private void showUpdateCourierDialog(Courier courier) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Update Kurir");
        dialog.setHeaderText("Update Data Kurir");

        Label nameLabel = new Label("Nama:");
        TextField nameField = new TextField(courier.getName());
        Label genderLabel = new Label("Gender:");
        ComboBox<Gender> genderCombo = new ComboBox<>();
        genderCombo.getItems().setAll(Gender.values());
        genderCombo.setValue(courier.getGender());
        Label birthLabel = new Label("Tanggal Lahir (yyyy-MM-dd):");
        TextField birthField = new TextField(courier.getBirthDate().toString());
        Label fotoLabel = new Label("Foto Profil:");
        TextField fotoField = new TextField(courier.getFotoProfilPath());
        fotoField.setPromptText("/DefaultProfile.png");
        Button pilihFotoButton = new Button("Ganti Foto");

        ImageView previewImage = new ImageView(courier.getFotoProfil());
        double radius = 30;
        previewImage.setFitWidth(radius * 2);
        previewImage.setFitHeight(radius * 2);
        previewImage.setPreserveRatio(false);
        previewImage.setClip(new Circle(radius, radius, radius));

        pilihFotoButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Pilih Foto Profil");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
            );
            java.io.File selectedFile = fileChooser.showOpenDialog(dialog.getDialogPane().getScene().getWindow());
            if (selectedFile != null) {
                String absolutePath = selectedFile.getAbsolutePath();
                fotoField.setText(absolutePath);
                previewImage.setImage(new Image("file:" + absolutePath));
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(genderLabel, 0, 1);
        grid.add(genderCombo, 1, 1);
        grid.add(birthLabel, 0, 2);
        grid.add(birthField, 1, 2);
        grid.add(fotoLabel, 0, 3);
        grid.add(fotoField, 1, 3);
        grid.add(pilihFotoButton, 2, 3);
        grid.add(previewImage, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                updateCourierFromForm(courier, nameField, genderCombo, birthField, fotoField);
            }
        });
    }

    private void updateCourierFromForm(Courier courier, TextField nameField, ComboBox<Gender> genderCombo,
                                       TextField birthField, TextField fotoField) {
        String newName = nameField.getText().trim();
        Gender newGender = genderCombo.getValue();
        String newBirth = birthField.getText().trim();
        String fotoPath = fotoField.getText().trim();
        if (newName.isEmpty() || newGender == null || newBirth.isEmpty()) {
            showError("Semua field harus diisi.");
            return;
        }
        try {
            LocalDate birthDate = LocalDate.parse(newBirth);
            courier.setName(newName);
            courier.setGender(newGender);
            courier.setBirthDate(birthDate);
            courier.setFotoProfilPath(fotoPath);
            updateCourierInRepository(courier);
            loadManCourier();
        } catch (DateTimeParseException e) {
            showError("Format tanggal lahir salah. Gunakan yyyy-MM-dd.");
        }
    }

    private void updateCourierInRepository(Courier updatedCourier) {
        ObservableList<Courier> listCourier = FXCollections.observableArrayList(courierRepository.findAll());
        for (int i = 0; i < listCourier.size(); i++) {
            if (listCourier.get(i).getId().equals(updatedCourier.getId())) {
                listCourier.set(i, updatedCourier);
                break;
            }
        }
        courierRepository.saveAll(listCourier);
    }

    public void deleteCourier(Courier courier) {
        // Hapus kurir
        ObservableList<Courier> listCourier = FXCollections.observableArrayList(courierRepository.findAll());
        listCourier.removeIf(c -> c.getId().equals(courier.getId()));
        courierRepository.saveAll(listCourier);

        // Update semua pengiriman yg sedang dikerjakan oleh kurir ini
        List<Pengiriman> semuaPengiriman = pengirimanRepository.findAll();

        for (Pengiriman pengiriman : semuaPengiriman) {
            if (courier.getId().equals(pengiriman.getIdCourier())
                    && pengiriman.getStatus() != StatusPengiriman.GAGAL)
            {
                pengiriman.setStatus(StatusPengiriman.GAGAL);
                pengiriman.setTanggalDiperbarui(LocalDateTime.now());
                if (pengiriman.getLogStatus() == null)
                    pengiriman.setLogStatus(new ArrayList<>());
                pengiriman.getLogStatus().add(new LogStatus(
                        LocalDateTime.now(),
                        StatusPengiriman.GAGAL,
                        "Pengiriman gagal karena kurir dihapus dari sistem."
                ));
            }
        }
        pengirimanRepository.saveAll(semuaPengiriman);
    }

    public void loadManCourier() {
        ObservableList<Courier> listCourier = FXCollections.observableArrayList(courierRepository.findAll());
        TabelManagementKurir.setItems(listCourier);
    }

    public void createCourier() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Tambah Kurir");
        dialog.setHeaderText("Input Data Kurir Baru");

        Label nameLabel = new Label("Nama:");
        TextField nameField = new TextField();
        Label genderLabel = new Label("Gender:");
        ComboBox<Gender> genderCombo = new ComboBox<>();
        genderCombo.getItems().setAll(Gender.values());
        Label birthLabel = new Label("Tanggal Lahir (yyyy-MM-dd):");
        TextField birthField = new TextField();
        Label fotoLabel = new Label("Foto Profil (opsional, path):");
        TextField fotoField = new TextField("/DefaultProfile.png");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(genderLabel, 0, 1);
        grid.add(genderCombo, 1, 1);
        grid.add(birthLabel, 0, 2);
        grid.add(birthField, 1, 2);
        grid.add(fotoLabel, 0, 3);
        grid.add(fotoField, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                addNewCourier(nameField, genderCombo, birthField, fotoField);
            }
        });
    }

    private void addNewCourier(TextField nameField, ComboBox<Gender> genderCombo, TextField birthField, TextField fotoField) {
        String newName = nameField.getText().trim();
        Gender newGender = genderCombo.getValue();
        String newBirth = birthField.getText().trim();
        String fotoPath = fotoField.getText().trim();

        if (newName.isEmpty() || newGender == null || newBirth.isEmpty()) {
            showError("Semua field harus diisi.");
            return;
        }
        try {
            LocalDate birthDate = LocalDate.parse(newBirth);
            ObservableList<Courier> listCourier = FXCollections.observableArrayList(courierRepository.findAll());
            int nextId = 1;
            for (Courier c : listCourier) {
                try {
                    int idNum = Integer.parseInt(c.getId().replace("C", ""));
                    if (idNum >= nextId) nextId = idNum + 1;
                } catch (Exception ignored) {}
            }
            String newId = String.format("C%02d", nextId);
            Courier newCourier = new Courier(fotoPath, newName, newGender, birthDate, newId);
            listCourier.add(newCourier);
            courierRepository.saveAll(listCourier);
            loadManCourier();
        } catch (DateTimeParseException e) {
            showError("Format tanggal lahir salah. Gunakan yyyy-MM-dd.");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void handleGoToDashboard() {
        SceneController.switchTo("/view/AdminDashboard.fxml");
    }
}