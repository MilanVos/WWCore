package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GlurCommand implements CommandExecutor {

    private final WWCore plugin;

    public GlurCommand(WWCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }

        plugin.getRoleManager().onschuldigMeisjeGlur(player);
        return true;
    }
}
