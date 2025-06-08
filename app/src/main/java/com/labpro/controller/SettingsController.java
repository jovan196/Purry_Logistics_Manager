package com.labpro.controller;

import com.labpro.plugin.Plugin;
import com.labpro.plugin.PluginManager;
import com.labpro.settings.Settings;
import com.labpro.settings.SettingsManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
import java.util.Optional;

/**
 * Controller for Settings view.
 * Handles plugin management and application settings.
 */
public class SettingsController {
    
    @FXML private ComboBox<String> dataFormatComboBox;
    @FXML private TableView<PluginInfo> pluginTable;
    @FXML private TableColumn<PluginInfo, String> pluginNameColumn;
    @FXML private TableColumn<PluginInfo, String> pluginPathColumn;
    @FXML private TableColumn<PluginInfo, Void> actionColumn;
    @FXML private Button addPluginButton;
    @FXML private Button saveButton;
    @FXML private Label statusLabel;
    
    private SettingsManager settingsManager;
    private PluginManager pluginManager;
    private ObservableList<PluginInfo> pluginInfoList;
    
    @FXML
    public void initialize() {
        settingsManager = SettingsManager.getInstance();
        pluginManager = PluginManager.getInstance();
        
        // Initialize data format combo box (hanya JSON)
        dataFormatComboBox.setItems(FXCollections.observableArrayList("JSON"));
        
        // Initialize plugin table
        setupPluginTable();
        loadCurrentSettings();
    }
    
    private void setupPluginTable() {
        pluginNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        pluginPathColumn.setCellValueFactory(new PropertyValueFactory<>("path"));
        
        // Action column with remove button
        actionColumn.setCellFactory(param -> new TableCell<PluginInfo, Void>() {
            private final Button removeButton = new Button("Remove");
            
            {
                removeButton.setOnAction(event -> {
                    PluginInfo pluginInfo = getTableView().getItems().get(getIndex());
                    removePlugin(pluginInfo);
                });
                removeButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(removeButton);
                }
            }
        });
        
        pluginInfoList = FXCollections.observableArrayList();
        pluginTable.setItems(pluginInfoList);
    }
    
    private void loadCurrentSettings() {
        Settings settings = settingsManager.getSettings();
        dataFormatComboBox.setValue(settings.getDataStoreFormat());
        
        // Load enabled plugins
        pluginInfoList.clear();
        for (String pluginPath : settings.getEnabledPlugins()) {
            // Cari nama plugin dari PluginManager jika sudah ter-load, fallback ke nama file
            String pluginName = new File(pluginPath).getName();
            Plugin loaded = pluginManager.getLoadedPlugins().stream()
                .filter(p -> p.getClass().getProtectionDomain().getCodeSource().getLocation().getPath().endsWith(pluginPath.replace("\\", "/")))
                .findFirst().orElse(null);
            if (loaded != null) {
                pluginName = loaded.getName();
            }
            pluginInfoList.add(new PluginInfo(pluginName, pluginPath));
        }
    }
    
    @FXML
    private void handleAddPlugin() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Plugin JAR File");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("JAR Files", "*.jar")
        );
        
        File selectedFile = fileChooser.showOpenDialog(addPluginButton.getScene().getWindow());
        if (selectedFile != null) {
            String pluginPath = selectedFile.getAbsolutePath();
            // Check if plugin already added
            boolean alreadyExists = pluginInfoList.stream()
                    .anyMatch(info -> info.getPath().equals(pluginPath));
            if (alreadyExists) {
                showStatus("Plugin already added!", true);
                return;
            }
            // Try to load the plugin to validate it
            if (pluginManager.loadPlugin(pluginPath)) {
                // Ambil nama plugin dari PluginManager
                Plugin loaded = pluginManager.getLoadedPlugins().stream()
                    .filter(p -> p.getClass().getProtectionDomain().getCodeSource().getLocation().getPath().endsWith(selectedFile.getName()))
                    .findFirst().orElse(null);
                String pluginName = loaded != null ? loaded.getName() : selectedFile.getName();
                pluginInfoList.add(new PluginInfo(pluginName, pluginPath));
                showStatus("Plugin added successfully!", false);
            } else {
                showStatus("Failed to load plugin! Invalid JAR file.", true);
            }
        }
    }
    
    private void removePlugin(PluginInfo pluginInfo) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Remove Plugin");
        confirmation.setHeaderText("Remove Plugin");
        confirmation.setContentText("Are you sure you want to remove this plugin?");
        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Cari plugin berdasarkan nama plugin (bukan nama file)
            Plugin pluginToRemove = pluginManager.getLoadedPlugins().stream()
                .filter(p -> pluginInfo.getName().equals(p.getName()))
                .findFirst()
                .orElse(null);
            if (pluginToRemove != null) {
                pluginManager.unloadPlugin(pluginToRemove.getName());
            }
            // Remove from list
            pluginInfoList.remove(pluginInfo);
            showStatus("Plugin removed successfully!", false);
        }
    }
    
    @FXML
    private void handleSave() {
        try {
            Settings settings = settingsManager.getSettings();
            
            // Update data format
            String selectedFormat = dataFormatComboBox.getValue();
            if (selectedFormat != null) {
                settings.setDataStoreFormat(selectedFormat);
            }
            
            // Update enabled plugins list
            List<String> enabledPlugins = pluginInfoList.stream()
                    .map(PluginInfo::getPath)
                    .collect(java.util.stream.Collectors.toList());
            settings.setEnabledPlugins(enabledPlugins);
            
            // Save settings
            if (settingsManager.updateSettings(settings)) {
                showStatus("Settings saved successfully!", false);
            } else {
                showStatus("Failed to save settings!", true);
            }
            
        } catch (Exception e) {
            showStatus("Error saving settings: " + e.getMessage(), true);
        }
    }
    
    @FXML
    private void goBack() {
        SceneController.switchTo("/view/AdminDashboard.fxml");
    }
    
    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setTextFill(isError ? javafx.scene.paint.Color.RED : javafx.scene.paint.Color.GREEN);
        
        // Clear status message after 3 seconds
        javafx.concurrent.Task<Void> clearStatusTask = new javafx.concurrent.Task<Void>() {
            @Override
            protected Void call() throws Exception {
                Thread.sleep(3000);
                javafx.application.Platform.runLater(() -> statusLabel.setText(""));
                return null;
            }
        };
        Thread thread = new Thread(clearStatusTask);
        thread.setDaemon(true);
        thread.start();
    }
    
    // Inner class for plugin table data
    public static class PluginInfo {
        private String name;
        private String path;
        
        public PluginInfo(String name, String path) {
            this.name = name;
            this.path = path;
        }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPath() { return path; }
        public void setPath(String path) { this.path = path; }
    }
}
