package com.labpro;

import com.labpro.plugin.PluginManager;
import com.labpro.plugin.Plugin;
import com.labpro.plugin.AnalyticsPlugin;

/**
 * Demo class showing how to load and unload plugins
 */
public class PluginSystemDemo {
    
    public static void main(String[] args) {
        System.out.println("=== Plugin System Demo ===");
        
        PluginManager pluginManager = PluginManager.getInstance();
        
        // 1. Show initial state
        System.out.println("Initial loaded plugins: " + pluginManager.getLoadedPlugins().size());
        
        // 2. Load plugins
        System.out.println("\n--- Loading Plugins ---");
        
        String[] pluginPaths = {
            "plugins/sample-analytics-plugin.jar",
            "plugins/performance-metrics-plugin.jar"
        };
        
        for (String path : pluginPaths) {
            boolean success = pluginManager.loadPlugin(path);
            System.out.println("Loading " + path + ": " + (success ? "SUCCESS" : "FAILED"));
        }
        
        // 3. Show loaded plugins
        System.out.println("\n--- Loaded Plugins ---");
        for (Plugin plugin : pluginManager.getLoadedPlugins()) {
            System.out.println("- " + plugin.getName() + " v" + plugin.getVersion());
            System.out.println("  Description: " + plugin.getDescription());
        }
        
        // 4. Test analytics plugins
        System.out.println("\n--- Analytics Plugins ---");
        var analyticsPlugins = pluginManager.getPluginsOfType(AnalyticsPlugin.class);
        System.out.println("Found " + analyticsPlugins.size() + " analytics plugins");
        
        for (AnalyticsPlugin plugin : analyticsPlugins) {
            System.out.println("- " + plugin.getName() + " can create widgets");
        }
        
        // 5. Unload specific plugin
        System.out.println("\n--- Unloading Plugin ---");
        boolean unloadSuccess = pluginManager.unloadPlugin("Sample Analytics Plugin");
        System.out.println("Unload Sample Analytics Plugin: " + (unloadSuccess ? "SUCCESS" : "FAILED"));
        
        // 6. Show remaining plugins
        System.out.println("\n--- Remaining Plugins ---");
        System.out.println("Remaining loaded plugins: " + pluginManager.getLoadedPlugins().size());
        for (Plugin plugin : pluginManager.getLoadedPlugins()) {
            System.out.println("- " + plugin.getName());
        }
        
        // 7. Shutdown all plugins
        System.out.println("\n--- Shutdown All Plugins ---");
        pluginManager.shutdown();
        System.out.println("All plugins unloaded. Remaining: " + pluginManager.getLoadedPlugins().size());
        
        System.out.println("\n=== Demo Complete ===");
    }
}
