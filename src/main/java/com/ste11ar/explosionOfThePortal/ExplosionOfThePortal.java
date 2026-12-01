package com.ste11ar.explosionOfThePortal;

import com.ste11ar.explosionOfThePortal.manager.ListenersManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class ExplosionOfThePortal extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ListenersManager.setPlugin(this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
