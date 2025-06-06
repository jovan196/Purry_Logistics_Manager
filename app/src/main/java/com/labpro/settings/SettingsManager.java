package com.labpro.settings;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Settings Manager following Singleton Pattern.
 * Implements Single Responsibility Principle - only manages application settings.
 */
public class SettingsManager {
    
    private static SettingsManager instance;
    private Settings currentSettings;
    private final String settingsFilePath = "config/settings.json";
    private final Gson gson;
    
    // Private constructor for Singleton pattern
    private SettingsManager() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        loadSettings();
    }
    
    /**
     * Get the singleton instance of SettingsManager
     * @return SettingsManager instance
     */
    public static synchronized SettingsManager getInstance() {
        if (instance == null) {
            instance = new SettingsManager();
        }
        return instance;
    }
    
    /**
     * Get current settings
     * @return Current Settings object
     */
    public Settings getSettings() {
        return currentSettings;
    }
    
    /**
     * Update settings and save to file
     * @param settings New settings to apply
     * @return true if saved successfully, false otherwise
     */
    public boolean updateSettings(Settings settings) {
        if (settings == null) {
            return false;
        }
        
        this.currentSettings = settings;
        return saveSettings();
    }
    
    /**
     * Save current settings to file
     * @return true if saved successfully, false otherwise
     */
    public boolean saveSettings() {
        try {
            // Create config directory if it doesn't exist
            File configDir = new File("config");
            if (!configDir.exists()) {
                configDir.mkdirs();
            }
            
            // Write settings to JSON file
            String json = gson.toJson(currentSettings);
            Files.write(Paths.get(settingsFilePath), json.getBytes());
            
            System.out.println("Settings saved successfully to " + settingsFilePath);
            return true;
            
        } catch (IOException e) {
            System.err.println("Failed to save settings: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Load settings from file
     * @return true if loaded successfully, false otherwise
     */
    public boolean loadSettings() {
        try {
            File settingsFile = new File(settingsFilePath);
            
            if (!settingsFile.exists()) {
                // Create default settings if file doesn't exist
                currentSettings = new Settings();
                saveSettings();
                System.out.println("Created default settings file");
                return true;
            }
            
            // Read and parse JSON file
            String json = new String(Files.readAllBytes(Paths.get(settingsFilePath)));
            currentSettings = gson.fromJson(json, Settings.class);
            
            // Handle null case (corrupted file)
            if (currentSettings == null) {
                currentSettings = new Settings();
                saveSettings();
            }
            
            System.out.println("Settings loaded successfully from " + settingsFilePath);
            return true;
            
        } catch (IOException e) {
            System.err.println("Failed to load settings: " + e.getMessage());
            // Create default settings on failure
            currentSettings = new Settings();
            return false;
        }
    }
    
    /**
     * Reset settings to default values
     * @return true if reset and saved successfully
     */
    public boolean resetToDefaults() {
        currentSettings = new Settings();
        return saveSettings();
    }
    
    /**
     * Get data store format
     * @return Current data store format (JSON/XML)
     */
    public String getDataStoreFormat() {
        return currentSettings.getDataStoreFormat();
    }
    
    /**
     * Set data store format
     * @param format Format to set (JSON/XML)
     * @return true if set and saved successfully
     */
    public boolean setDataStoreFormat(String format) {
        if (format != null && (format.equals("JSON") || format.equals("XML"))) {
            currentSettings.setDataStoreFormat(format);
            return saveSettings();
        }
        return false;
    }
    
    /**
     * Add plugin to enabled list
     * @param pluginPath Path to plugin JAR
     * @return true if added and saved successfully
     */
    public boolean addEnabledPlugin(String pluginPath) {
        if (pluginPath != null && !pluginPath.trim().isEmpty()) {
            currentSettings.addEnabledPlugin(pluginPath);
            return saveSettings();
        }
        return false;
    }
    
    /**
     * Remove plugin from enabled list
     * @param pluginPath Path to plugin JAR
     * @return true if removed and saved successfully
     */
    public boolean removeEnabledPlugin(String pluginPath) {
        currentSettings.removeEnabledPlugin(pluginPath);
        return saveSettings();
    }
    
    /**
     * Check if auto-load plugins is enabled
     * @return true if auto-load is enabled
     */
    public boolean isAutoLoadPlugins() {
        return currentSettings.isAutoLoadPlugins();
    }
    
    /**
     * Set auto-load plugins setting
     * @param autoLoad true to enable auto-load
     * @return true if set and saved successfully
     */
    public boolean setAutoLoadPlugins(boolean autoLoad) {
        currentSettings.setAutoLoadPlugins(autoLoad);
        return saveSettings();
    }
}
