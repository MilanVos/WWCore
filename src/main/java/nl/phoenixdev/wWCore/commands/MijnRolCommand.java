package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import nl.phoenixdev.wWCore.model.Role;
import nl.phoenixdev.wWCore.model.WWPlayer;
import nl.phoenixdev.wWCore.utils.MessageUtils;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class MijnRolCommand implements CommandExecutor, TabCompleter {

    private final WWCore plugin;

    public MijnRolCommand(WWCore plugin) {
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

        if (args.length >= 1 && player.hasPermission("wwcore.host")) {
            WWPlayer target = plugin.getPlayerManager().getPlayerByName(args[0]);
            if (target == null) {
                player.sendMessage(ChatColor.RED + "Speler '" + args[0] + "' zit niet in het spel.");
                return true;
            }
            showRoleInfo(player, target, true);
            return true;
        }

        WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        if (wwPlayer == null) {
            player.sendMessage(ChatColor.RED + "Jij zit niet in het spel.");
            return true;
        }

        showRoleInfo(player, wwPlayer, false);
        return true;
    }

    private void showRoleInfo(Player viewer, WWPlayer target, boolean isHostView) {
        Role role = Role.fromId(target.getRole());

        viewer.sendMessage(MessageUtils.BORDER);
        if (isHostView) {
            viewer.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "  ROL VAN: " + ChatColor.WHITE + target.getName());
        }
        viewer.sendMessage(ChatColor.BOLD + "  " + (role != null ? role.getEmoji() : "?")
                + " JOUW ROL: " + ChatColor.YELLOW + ChatColor.BOLD
                + (role != null ? role.getDisplayName().toUpperCase() : target.getRole().toUpperCase()));
        viewer.sendMessage(MessageUtils.BORDER);

        if (role != null) {
            for (String line : role.getDescription().split("\n")) {
                viewer.sendMessage(ChatColor.GRAY + ChatColor.translateAlternateColorCodes('§', line));
            }
        } else {
            viewer.sendMessage(ChatColor.GRAY + "Geen beschrijving beschikbaar.");
        }

        viewer.sendMessage(MessageUtils.BORDER);
        viewer.sendMessage(ChatColor.GRAY + "Status: "
                + (target.isAlive() ? ChatColor.GREEN + "✔ Levend" : ChatColor.RED + "✘ Geëlimineerd")
                + (target.isCoupled() ? ChatColor.LIGHT_PURPLE + " | 💘 Gekoppeld" : ""));
        viewer.sendMessage(MessageUtils.BORDER);

        if (!isHostView) {
            viewer.playSound(viewer.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("wwcore.host")) {
            return plugin.getPlayerManager().getAllPlayers().stream()
                    .map(WWPlayer::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
