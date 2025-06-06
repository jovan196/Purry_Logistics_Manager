package com.labpro.datastore;

import com.labpro.settings.SettingsManager;

/**
 * Factory for creating DataStoreAdapter instances.
 * Follows Factory Pattern and Open/Closed Principle.
 */
public class DataStoreFactory {
    
    /**
     * Create appropriate DataStoreAdapter based on current settings
     * @return DataStoreAdapter instance
     */
    public static DataStoreAdapter createAdapter() {
        String format = SettingsManager.getInstance().getDataStoreFormat();
        return createAdapter(format);
    }
    
    /**
     * Create DataStoreAdapter for specific format
     * @param format Format type ("JSON" or "XML")
     * @return DataStoreAdapter instance
     */
    public static DataStoreAdapter createAdapter(String format) {
        if (format == null) {
            format = "JSON"; // Default fallback
        }
        
        switch (format.toUpperCase()) {
            // case "XML":
            //     return new XMLDataStoreAdapter();
            case "JSON":
            default:
                return new JSONDataStoreAdapter();
        }
    }
    
    /**
     * Get available data store formats
     * @return Array of supported formats
     */
    public static String[] getSupportedFormats() {
        return new String[]{"JSON", "XML"};
    }
    
    /**
     * Check if format is supported
     * @param format Format to check
     * @return true if supported, false otherwise
     */
    public static boolean isFormatSupported(String format) {
        if (format == null) return false;
        
        for (String supportedFormat : getSupportedFormats()) {
            if (supportedFormat.equalsIgnoreCase(format)) {
                return true;
            }
        }
        return false;
    }
}
