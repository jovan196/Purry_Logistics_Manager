package com.labpro.plugin;

/**
 * Simple integration test to verify plugin system functionality
 */
public class PluginSystemDemo {
    
    public static void main(String[] args) {
        System.out.println("=== Plugin System Integration Demo ===");
        
        // Get plugin manager instance
        PluginManager pluginManager = PluginManager.getInstance();
        System.out.println("✓ PluginManager initialized");
        
        // Test loading our sample plugins
        testLoadSampleAnalyticsPlugin(pluginManager);
        testLoadPerformanceMetricsPlugin(pluginManager);
        
        // Show loaded plugins
        showLoadedPlugins(pluginManager);
        
        // Test analytics plugins
        testAnalyticsPlugins(pluginManager);
        
        // Cleanup
        pluginManager.shutdown();
        System.out.println("✓ Plugin system shutdown complete");
        
        System.out.println("\n=== Demo Complete ===");
    }
    
    private static void testLoadSampleAnalyticsPlugin(PluginManager pluginManager) {
        System.out.println("\n--- Testing Sample Analytics Plugin ---");
        String jarPath = "plugins/sample-analytics-plugin.jar";
        
        boolean loaded = pluginManager.loadPlugin(jarPath);
        if (loaded) {
            System.out.println("✓ Sample Analytics Plugin loaded successfully");
        } else {
            System.out.println("✗ Failed to load Sample Analytics Plugin");
        }
    }
    
    private static void testLoadPerformanceMetricsPlugin(PluginManager pluginManager) {
        System.out.println("\n--- Testing Performance Metrics Plugin ---");
        String jarPath = "plugins/performance-metrics-plugin.jar";
        
        boolean loaded = pluginManager.loadPlugin(jarPath);
        if (loaded) {
            System.out.println("✓ Performance Metrics Plugin loaded successfully");
        } else {
            System.out.println("✗ Failed to load Performance Metrics Plugin");
        }
    }
    
    private static void showLoadedPlugins(PluginManager pluginManager) {
        System.out.println("\n--- Loaded Plugins ---");
        var plugins = pluginManager.getLoadedPlugins();
        System.out.println("Total loaded plugins: " + plugins.size());
        
        for (Plugin plugin : plugins) {
            System.out.println("Plugin: " + plugin.getName() + " v" + plugin.getVersion());
            System.out.println("  Description: " + plugin.getDescription());
        }
    }
    
    private static void testAnalyticsPlugins(PluginManager pluginManager) {
        System.out.println("\n--- Testing Analytics Plugins ---");
        var analyticsPlugins = pluginManager.getPluginsOfType(AnalyticsPlugin.class);
        System.out.println("Analytics plugins found: " + analyticsPlugins.size());
          for (AnalyticsPlugin plugin : analyticsPlugins) {
            System.out.println("Testing analytics plugin: " + plugin.getName());
            try {
                // Note: Widget creation requires JavaFX Platform, 
                // so we'll skip actual widget creation in this demo
                System.out.println("✓ Plugin interface accessible: " + plugin.getClass().getSimpleName());
            } catch (Exception e) {
                System.out.println("✗ Error accessing plugin: " + e.getMessage());
            }
        }
    }
}
