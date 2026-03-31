package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import nl.phoenixdev.wWCore.model.WWPlayer;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class AmorCommand implements CommandExecutor, TabCompleter {

    private final WWCore plugin;

    public AmorCommand(WWCore plugin) {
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

        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Gebruik: /amor <speler1> <speler2>");
            return true;
        }

        plugin.getRoleManager().setAmor(player, args[0], args[1]);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if ((args.length == 1 || args.length == 2) && sender instanceof Player player) {
            String filter = args[args.length - 1].toLowerCase();
            String already = args.length == 2 ? args[0].toLowerCase() : null;
            return plugin.getPlayerManager().getAlivePlayers().stream()
                    .map(WWPlayer::getName)
                    .filter(n -> !n.equalsIgnoreCase(already))
                    .filter(n -> n.toLowerCase().startsWith(filter))
                    .toList();
        }
        return List.of();
    }
}
