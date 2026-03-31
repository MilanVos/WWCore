package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetSpawnCommand implements CommandExecutor {

    private final WWCore plugin;

    public SetSpawnCommand(WWCore plugin) {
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

        plugin.getConfigManager().setSpawn(player.getLocation());
        player.sendMessage(ChatColor.GREEN + "Spawnlocatie ingesteld op jouw huidige positie: "
                + ChatColor.YELLOW + String.format("%.1f, %.1f, %.1f",
                        player.getLocation().getX(),
                        player.getLocation().getY(),
                        player.getLocation().getZ())
                + ChatColor.GREEN + " in wereld " + ChatColor.YELLOW + player.getWorld().getName() + ChatColor.GREEN + ".");
        return true;
    }
}
