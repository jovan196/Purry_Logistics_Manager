package com.labpro.plugin;

/**
 * Base interface for all plugins in the system.
 * Follows the Interface Segregation Principle (ISP) by providing minimal required methods.
 */
public interface Plugin {
    
    /**
     * Get the unique name of the plugin
     * @return Plugin name
     */
    String getName();
    
    /**
     * Get the version of the plugin
     * @return Plugin version
     */
    String getVersion();
    
    /**
     * Get the description of the plugin
     * @return Plugin description
     */
    String getDescription();
    
    /**
     * Initialize the plugin
     * Called when plugin is loaded
     */
    void initialize();
    
    /**
     * Cleanup and shutdown the plugin
     * Called when plugin is unloaded
     */
    void shutdown();
    
    /**
     * Check if plugin is enabled
     * @return true if enabled, false otherwise
     */
    default boolean isEnabled() {
        return true;
    }
}
