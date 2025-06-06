package com.labpro.plugin;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * Plugin Manager following Singleton Pattern for managing plugin lifecycle.
 * Implements Single Responsibility Principle - only handles plugin management.
 */
public class PluginManager {
    
    private static PluginManager instance;
    private final Map<String, Plugin> loadedPlugins;
    private final Map<String, ClassLoader> pluginClassLoaders;
    private final List<PluginLoadListener> listeners;
    
    // Private constructor for Singleton pattern
    private PluginManager() {
        this.loadedPlugins = new ConcurrentHashMap<>();
        this.pluginClassLoaders = new ConcurrentHashMap<>();
        this.listeners = new CopyOnWriteArrayList<>();
    }
    
    /**
     * Get the singleton instance of PluginManager
     * @return PluginManager instance
     */
    public static synchronized PluginManager getInstance() {
        if (instance == null) {
            instance = new PluginManager();
        }
        return instance;
    }
    
    /**
     * Load a plugin from JAR file
     * @param jarPath Path to the JAR file
     * @return true if loaded successfully, false otherwise
     */
    public boolean loadPlugin(String jarPath) {
        try {
            File jarFile = new File(jarPath);
            if (!jarFile.exists() || !jarFile.getName().endsWith(".jar")) {
                System.err.println("Invalid JAR file: " + jarPath);
                return false;
            }
            
            // Create classloader for the plugin
            URL[] urls = {jarFile.toURI().toURL()};
            URLClassLoader classLoader = new URLClassLoader(urls, this.getClass().getClassLoader());
            
            // Find plugin classes in JAR
            List<String> pluginClasses = findPluginClasses(jarFile);
            
            boolean anyLoaded = false;
            for (String className : pluginClasses) {
                try {
                    Class<?> clazz = classLoader.loadClass(className);
                    if (Plugin.class.isAssignableFrom(clazz)) {
                        Plugin plugin = (Plugin) clazz.getDeclaredConstructor().newInstance();
                        
                        // Check if plugin already loaded
                        if (loadedPlugins.containsKey(plugin.getName())) {
                            System.out.println("Plugin already loaded: " + plugin.getName());
                            continue;
                        }
                        
                        // Initialize and register plugin
                        plugin.initialize();
                        loadedPlugins.put(plugin.getName(), plugin);
                        pluginClassLoaders.put(plugin.getName(), classLoader);
                        
                        // Notify listeners
                        notifyPluginLoaded(plugin);
                        
                        System.out.println("Plugin loaded successfully: " + plugin.getName());
                        anyLoaded = true;
                    }
                } catch (Exception e) {
                    System.err.println("Failed to load plugin class " + className + ": " + e.getMessage());
                }
            }
            
            return anyLoaded;
            
        } catch (Exception e) {
            System.err.println("Failed to load plugin from " + jarPath + ": " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Unload a plugin
     * @param pluginName Name of the plugin to unload
     * @return true if unloaded successfully, false otherwise
     */
    public boolean unloadPlugin(String pluginName) {
        Plugin plugin = loadedPlugins.get(pluginName);
        if (plugin == null) {
            return false;
        }
        
        try {
            // Shutdown plugin
            plugin.shutdown();
            
            // Remove from maps
            loadedPlugins.remove(pluginName);
            ClassLoader classLoader = pluginClassLoaders.remove(pluginName);
            
            // Close classloader if it's URLClassLoader
            if (classLoader instanceof URLClassLoader) {
                ((URLClassLoader) classLoader).close();
            }
            
            // Notify listeners
            notifyPluginUnloaded(plugin);
            
            System.out.println("Plugin unloaded: " + pluginName);
            return true;
            
        } catch (Exception e) {
            System.err.println("Failed to unload plugin " + pluginName + ": " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get all loaded plugins
     * @return Collection of loaded plugins
     */
    public Collection<Plugin> getLoadedPlugins() {
        return new ArrayList<>(loadedPlugins.values());
    }
    
    /**
     * Get plugins of specific type
     * @param pluginType The class type to filter by
     * @param <T> Plugin type
     * @return List of plugins of the specified type
     */
    @SuppressWarnings("unchecked")
    public <T extends Plugin> List<T> getPluginsOfType(Class<T> pluginType) {
        List<T> result = new ArrayList<>();
        for (Plugin plugin : loadedPlugins.values()) {
            if (pluginType.isInstance(plugin)) {
                result.add((T) plugin);
            }
        }
        return result;
    }
    
    /**
     * Get a specific plugin by name
     * @param name Plugin name
     * @return Plugin instance or null if not found
     */
    public Plugin getPlugin(String name) {
        return loadedPlugins.get(name);
    }
    
    /**
     * Check if a plugin is loaded
     * @param name Plugin name
     * @return true if loaded, false otherwise
     */
    public boolean isPluginLoaded(String name) {
        return loadedPlugins.containsKey(name);
    }
    
    /**
     * Find plugin classes in JAR file
     * @param jarFile JAR file to scan
     * @return List of class names that implement Plugin interface
     */
    private List<String> findPluginClasses(File jarFile) {
        List<String> classNames = new ArrayList<>();
        
        try (JarFile jar = new JarFile(jarFile)) {
            Enumeration<JarEntry> entries = jar.entries();
            
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (entry.getName().endsWith(".class")) {
                    String className = entry.getName()
                            .replace('/', '.')
                            .replace(".class", "");
                    classNames.add(className);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to scan JAR file: " + e.getMessage());
        }
        
        return classNames;
    }
    
    // Plugin Load Listener interface
    public interface PluginLoadListener {
        void onPluginLoaded(Plugin plugin);
        void onPluginUnloaded(Plugin plugin);
    }
    
    /**
     * Add plugin load listener
     * @param listener Listener to add
     */
    public void addPluginLoadListener(PluginLoadListener listener) {
        listeners.add(listener);
    }
    
    /**
     * Remove plugin load listener
     * @param listener Listener to remove
     */
    public void removePluginLoadListener(PluginLoadListener listener) {
        listeners.remove(listener);
    }
    
    private void notifyPluginLoaded(Plugin plugin) {
        for (PluginLoadListener listener : listeners) {
            try {
                listener.onPluginLoaded(plugin);
            } catch (Exception e) {
                System.err.println("Error notifying plugin load listener: " + e.getMessage());
            }
        }
    }
    
    private void notifyPluginUnloaded(Plugin plugin) {
        for (PluginLoadListener listener : listeners) {
            try {
                listener.onPluginUnloaded(plugin);
            } catch (Exception e) {
                System.err.println("Error notifying plugin unload listener: " + e.getMessage());
            }
        }
    }
    
    /**
     * Shutdown all plugins
     */
    public void shutdown() {
        for (String pluginName : new ArrayList<>(loadedPlugins.keySet())) {
            unloadPlugin(pluginName);
        }
    }
}
