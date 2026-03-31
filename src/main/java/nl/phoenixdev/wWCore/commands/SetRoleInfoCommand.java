package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;

public class SetRoleInfoCommand implements CommandExecutor, TabCompleter {

    private final WWCore plugin;

    public SetRoleInfoCommand(WWCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("wwcore.host")) {
            sender.sendMessage(ChatColor.RED + "Je hebt geen toestemming voor dit commando.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Gebruik: /setroleinfo <rol> <beschrijving...>");
            return true;
        }

        String role = args[0].toLowerCase();
        StringBuilder description = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            if (i > 1) description.append(" ");
            description.append(args[i]);
        }

        plugin.getConfigManager().setRoleInfo(role, description.toString());
        sender.sendMessage(ChatColor.GREEN + "Rol-informatie voor '" + ChatColor.BOLD + role
                + ChatColor.RESET + ChatColor.GREEN + "' ingesteld: " + ChatColor.YELLOW + description);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return plugin.getConfigManager().getAllRoles().keySet().stream()
                    .filter(r -> r.toLowerCase().startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
