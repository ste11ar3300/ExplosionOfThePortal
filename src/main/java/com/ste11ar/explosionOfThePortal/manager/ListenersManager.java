package com.ste11ar.explosionOfThePortal.manager;

import com.ste11ar.explosionOfThePortal.listeners.PortalListener;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

import java.util.HashSet;
import java.util.Set;

public class ListenersManager {

    private static Plugin plugin;

    private static final Set<Listener> serverListeners = new HashSet<>();

    public static void setPlugin(Plugin plugins) {
        plugin = plugins;
        addListener();
        registerListeners();
        issuingPlugins();
    }

    private static void addListener() {
        serverListeners.add(new PortalListener());
    }

    private static void registerListeners() {
        for (Listener listener : ListenersManager.serverListeners) {
            plugin.getServer().getPluginManager().registerEvents(listener,plugin);
        }
    }

    public static void issuingPlugins() {
        PortalListener.setPlugin(plugin);
    }


}
