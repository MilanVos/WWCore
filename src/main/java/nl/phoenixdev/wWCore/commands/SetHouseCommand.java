package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import nl.phoenixdev.wWCore.model.WWPlayer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class SetHouseCommand implements CommandExecutor, TabCompleter {

    private final WWCore plugin;

    public SetHouseCommand(WWCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Dit commando kan alleen door spelers worden uitgevoerd.");
            return true;
        }

        if (!player.hasPermission("wwcore.host")) {
            player.sendMessage(ChatColor.RED + "Je hebt geen toestemming voor dit commando.");
            return true;
        }

        if (args.length < 1) {
            player.sendMessage(ChatColor.RED + "Gebruik: /sethouse <speler>");
            return true;
        }

        String targetName = args[0];
        Player target = Bukkit.getPlayerExact(targetName);

        if (target == null) {
            player.sendMessage(ChatColor.RED + "Speler '" + targetName + "' is niet online.");
            return true;
        }

        plugin.getConfigManager().setHouse(target.getName(), player.getLocation());

        if (plugin.getGameManager().isActive()) {
            WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(target.getUniqueId());
            if (wwPlayer != null) {
                wwPlayer.setHouse(player.getLocation());
            }
        }

        player.sendMessage(ChatColor.GREEN + "Huisje van " + target.getName() + " ingesteld op jouw huidige locatie.");
        target.sendMessage(ChatColor.GOLD + "Jouw huisje is ingesteld door de host.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
