package com.labpro.settings;

import java.util.ArrayList;
import java.util.List;

/**
 * Settings data model for application configuration.
 * Follows Data Transfer Object pattern.
 */
public class Settings {
    
    private String dataStoreFormat = "JSON"; // Default format
    private List<String> enabledPlugins = new ArrayList<>();
    private boolean autoLoadPlugins = true;
    private String pluginDirectory = "plugins";
    
    // Default constructor
    public Settings() {}
    
    // Constructor with parameters
    public Settings(String dataStoreFormat, List<String> enabledPlugins) {
        this.dataStoreFormat = dataStoreFormat;
        this.enabledPlugins = enabledPlugins != null ? new ArrayList<>(enabledPlugins) : new ArrayList<>();
    }
    
    /**
     * Get data store format (JSON/XML)
     * @return Data store format
     */
    public String getDataStoreFormat() {
        return dataStoreFormat;
    }
    
    /**
     * Set data store format
     * @param dataStoreFormat Format to set (JSON/XML)
     */
    public void setDataStoreFormat(String dataStoreFormat) {
        this.dataStoreFormat = dataStoreFormat;
    }
    
    /**
     * Get list of enabled plugin paths
     * @return List of plugin paths
     */
    public List<String> getEnabledPlugins() {
        return new ArrayList<>(enabledPlugins);
    }
    
    /**
     * Set enabled plugins
     * @param enabledPlugins List of plugin paths
     */
    public void setEnabledPlugins(List<String> enabledPlugins) {
        this.enabledPlugins = enabledPlugins != null ? new ArrayList<>(enabledPlugins) : new ArrayList<>();
    }
    
    /**
     * Add a plugin to enabled list
     * @param pluginPath Path to plugin JAR
     */
    public void addEnabledPlugin(String pluginPath) {
        if (pluginPath != null && !enabledPlugins.contains(pluginPath)) {
            enabledPlugins.add(pluginPath);
        }
    }
    
    /**
     * Remove a plugin from enabled list
     * @param pluginPath Path to plugin JAR
     */
    public void removeEnabledPlugin(String pluginPath) {
        enabledPlugins.remove(pluginPath);
    }
    
    /**
     * Check if auto-load plugins is enabled
     * @return true if auto-load is enabled
     */
    public boolean isAutoLoadPlugins() {
        return autoLoadPlugins;
    }
    
    /**
     * Set auto-load plugins setting
     * @param autoLoadPlugins true to enable auto-load
     */
    public void setAutoLoadPlugins(boolean autoLoadPlugins) {
        this.autoLoadPlugins = autoLoadPlugins;
    }
    
    /**
     * Get plugin directory
     * @return Plugin directory path
     */
    public String getPluginDirectory() {
        return pluginDirectory;
    }
    
    /**
     * Set plugin directory
     * @param pluginDirectory Plugin directory path
     */
    public void setPluginDirectory(String pluginDirectory) {
        this.pluginDirectory = pluginDirectory;
    }
    
    @Override
    public String toString() {
        return "Settings{" +
                "dataStoreFormat='" + dataStoreFormat + '\'' +
                ", enabledPlugins=" + enabledPlugins +
                ", autoLoadPlugins=" + autoLoadPlugins +
                ", pluginDirectory='" + pluginDirectory + '\'' +
                '}';
    }
}
