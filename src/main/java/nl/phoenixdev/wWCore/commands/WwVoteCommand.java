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

public class WwVoteCommand implements CommandExecutor, TabCompleter {

    private final WWCore plugin;

    public WwVoteCommand(WWCore plugin) {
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
            player.sendMessage(ChatColor.RED + "Gebruik: /ww <speler>");
            return true;
        }

        plugin.getRoleManager().castWerewolfVote(player, args[0]);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender instanceof Player player) {
            WWPlayer voter = plugin.getPlayerManager().getPlayer(player.getUniqueId());
            if (voter == null) return List.of();
            return plugin.getPlayerManager().getAlivePlayers().stream()
                    .filter(p -> !p.getRole().equalsIgnoreCase("weerwolf"))
                    .map(WWPlayer::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
