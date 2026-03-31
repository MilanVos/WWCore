package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import nl.phoenixdev.wWCore.model.Role;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class DiefCommand implements CommandExecutor, TabCompleter {

    private final WWCore plugin;

    public DiefCommand(WWCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }

        if (args.length == 0) {
            plugin.getRoleManager().showDiefCards(player);
        } else {
            plugin.getRoleManager().pickDiefRole(player, args[0]);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> suggestions = new ArrayList<>();
        if (args.length == 1) {
            for (Role r : plugin.getRoleManager().getDiefCenterCards()) {
                if (r.getId().toLowerCase().startsWith(args[0].toLowerCase())) {
                    suggestions.add(r.getId());
                }
            }
        }
        return suggestions;
    }
}
