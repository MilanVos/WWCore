package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import nl.phoenixdev.wWCore.model.WWPlayer;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class HeksCommand implements CommandExecutor, TabCompleter {

    private final WWCore plugin;

    public HeksCommand(WWCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Dit commando kan alleen door spelers worden uitgevoerd.");
            return true;
        }

        if (!plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is geen actief spel.");
            return true;
        }

        if (args.length < 1) {
            player.sendMessage(ChatColor.RED + "Gebruik: /heks redden  of  /heks vergiftigen <speler>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "redden" -> plugin.getRoleManager().witchHeal(player);
            case "vergiftigen" -> {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "Gebruik: /heks vergiftigen <speler>");
                    return true;
                }
                plugin.getRoleManager().witchKill(player, args[1]);
            }
            default -> player.sendMessage(ChatColor.RED + "Onbekende actie. Gebruik: redden of vergiftigen.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("redden", "vergiftigen").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("vergiftigen") && sender instanceof Player player) {
            return plugin.getPlayerManager().getAlivePlayers().stream()
                    .filter(p -> !p.getUuid().equals(player.getUniqueId()))
                    .map(WWPlayer::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
