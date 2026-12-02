package com.ste11ar.explosionOfThePortal.manager;

import com.ste11ar.explosionOfThePortal.command.TheCreationOfAPortal;
import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.Plugin;

import java.util.Objects;

public class CommandManager {

    private static Plugin plugin;

    public static void AppointCommands(Plugin plugins) {
        plugin = plugins;
        Appoint(new TheCreationOfAPortal(),"create_portal");
    }

    private static void Appoint(CommandExecutor command, String commandName) {
        Objects.requireNonNull(plugin.getServer().getPluginCommand(commandName)).setExecutor(command);
    }
}
