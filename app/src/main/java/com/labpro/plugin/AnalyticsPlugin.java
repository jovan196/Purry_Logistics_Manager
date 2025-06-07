package com.labpro.plugin;

import javafx.scene.Node;

/**
 * Interface for analytics plugins that can create UI widgets.
 * Extends Plugin interface following Interface Segregation Principle.
 */
public interface AnalyticsPlugin extends Plugin {
    
    /**
     * Create a UI widget for displaying analytics
     * @return JavaFX Node containing the analytics widget
     */
    Node createWidget();
    
    /**
     * Refresh the analytics data
     * Called when data needs to be updated
     */
    default void refresh() {
        // Default implementation does nothing
    }
    
    /**
     * Get the category of this analytics plugin
     * @return Category name (e.g., "Charts", "Statistics", "Reports")
     */
    default String getCategory() {
        return "General";
    }
}
