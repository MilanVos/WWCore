package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class ReloadConfigCommand implements CommandExecutor {

    private final WWCore plugin;

    public ReloadConfigCommand(WWCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("wwcore.admin")) {
            sender.sendMessage(ChatColor.RED + "Je hebt geen toestemming voor dit commando.");
            return true;
        }

        if (plugin.getGameManager().isActive()) {
            sender.sendMessage(ChatColor.RED + "Waarschuwing: Er is een actief spel. Herlaad de configuratie met voorzichtigheid.");
        }

        plugin.getConfigManager().reload();
        sender.sendMessage(ChatColor.GREEN + "Configuratie succesvol herladen.");
        return true;
    }
}
