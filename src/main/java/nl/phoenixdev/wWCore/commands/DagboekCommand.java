package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import nl.phoenixdev.wWCore.model.WWPlayer;
import nl.phoenixdev.wWCore.utils.MessageUtils;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DagboekCommand implements CommandExecutor {

    private final WWCore plugin;

    public DagboekCommand(WWCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }

        if (!plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is geen actief spel.");
            return true;
        }

        WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        if (wwPlayer == null) {
            player.sendMessage(ChatColor.RED + "Je bent geen deelnemer van dit spel.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Gebruik: /dagboek <tekst>");
            return true;
        }

        String entry = String.join(" ", args);
        wwPlayer.addDiaryEntry(entry);

        player.sendMessage(MessageUtils.BORDER);
        player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "📖 DAGBOEK");
        player.sendMessage(ChatColor.YELLOW + "Je hebt een aantekening toegevoegd:");
        player.sendMessage(ChatColor.WHITE + "" + ChatColor.ITALIC + "\"" + entry + "\"");
        player.sendMessage(ChatColor.GRAY + "(Totaal: " + wwPlayer.getDiary().size() + " aantekening(en))");
        player.sendMessage(MessageUtils.BORDER);
        MessageUtils.sendSound(player, Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.2f);
        return true;
    }
}
