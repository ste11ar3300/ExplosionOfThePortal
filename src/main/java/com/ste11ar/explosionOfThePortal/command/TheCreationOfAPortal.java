package com.ste11ar.explosionOfThePortal.command;

import com.ste11ar.explosionOfThePortal.listeners.PortalListener;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class TheCreationOfAPortal implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {

        if (args.length == 1) {
            if (args[0].equals("true")) {
                PortalListener.appointThePossibilityToCreateAPortal(true);
                sender.sendMessage(Component.text("Настройки успешно обновлены! Теперь можно создовать портал в Незер"));
                return true;
            } else if (args[0].equals("false")) {
                sender.sendMessage(Component.text("Настройки успешно обновлены! Теперь нельзя создовать портал в Незер"));
                PortalListener.appointThePossibilityToCreateAPortal(false);
                return true;
            } else {
                sender.sendMessage(Component.text("Неправильно введен аргумент, нужно указать true/false"));
                return false;
            }
        } else if (args.length == 0) {
            sender.sendMessage(Component.text("Нужно указать аргумент true/false"));
            return false;
        } else {
            sender.sendMessage(Component.text("Требуется только один аргумент true/false"));
            return false;
        }
    }
}
