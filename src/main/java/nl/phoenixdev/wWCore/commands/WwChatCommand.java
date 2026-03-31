package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import nl.phoenixdev.wWCore.model.GameState;
import nl.phoenixdev.wWCore.model.Role;
import nl.phoenixdev.wWCore.model.WWPlayer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WwChatCommand implements CommandExecutor {

    private final WWCore plugin;

    public WwChatCommand(WWCore plugin) {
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

        WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        if (wwPlayer == null || !wwPlayer.isAlive()) {
            player.sendMessage(ChatColor.RED + "Je zit niet (meer) in het spel.");
            return true;
        }

        Role playerRole = Role.fromId(wwPlayer.getRole());
        if (playerRole == null || !playerRole.isWolfTeam()) {
            player.sendMessage(ChatColor.RED + "Alleen weerwolven kunnen dit commando gebruiken.");
            return true;
        }

        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            player.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts overleggen.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Gebruik: /wwchat <bericht>");
            return true;
        }

        String message = String.join(" ", args);
        String formatted = ChatColor.DARK_RED + "[🐺 WEERWOLF] " + ChatColor.RED + player.getName()
                + ChatColor.GRAY + ": " + ChatColor.WHITE + message;

        for (WWPlayer p : plugin.getPlayerManager().getAllPlayers()) {
            Role r = Role.fromId(p.getRole());
            if (r == null || !r.isWolfTeam()) continue;
            Player bp = Bukkit.getPlayer(p.getUuid());
            if (bp != null) {
                bp.sendMessage(formatted);
                bp.playSound(bp.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.5f, 0.8f);
            }
        }

        plugin.getGameManager().notifyHost(ChatColor.DARK_RED + "[🐺 WWCHAT] " + ChatColor.RED + player.getName()
                + ChatColor.GRAY + ": " + ChatColor.WHITE + message);
        return true;
    }
}
