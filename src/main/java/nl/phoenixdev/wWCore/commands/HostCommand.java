package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import nl.phoenixdev.wWCore.model.GameState;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class HostCommand implements CommandExecutor, TabCompleter {

    private final WWCore plugin;

    public HostCommand(WWCore plugin) {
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

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "Gebruik: /host <create|freeze|nacht|dag|end>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "create" -> handleCreate(player);
            case "freeze" -> handleFreeze(player);
            case "nacht" -> handleNacht(player);
            case "dag" -> handleDag(player);
            case "end" -> handleEnd(player);
            default -> player.sendMessage(ChatColor.RED + "Onbekend subcommando. Gebruik: /host <create|freeze|nacht|dag|end>");
        }
        return true;
    }

    private void handleCreate(Player player) {
        if (plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is al een spel actief. Gebruik /host end om het te beëindigen.");
            return;
        }
        plugin.getGameManager().createGame(player);
        player.sendMessage(ChatColor.GREEN + "Spel aangemaakt! Voeg spelers toe met /addplayer <speler> <kleur> <rol>.");
    }

    private void handleFreeze(Player player) {
        if (!plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is geen actief spel.");
            return;
        }
        boolean newState = !plugin.getGameManager().isFrozen();
        plugin.getGameManager().setFrozen(newState);
        player.sendMessage(ChatColor.AQUA + "Spelers zijn " + (newState ? "bevroren" : "ontbevroren") + ".");
    }

    private void handleNacht(Player player) {
        if (!plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is geen actief spel.");
            return;
        }
        if (plugin.getGameManager().getState() == GameState.NIGHT) {
            player.sendMessage(ChatColor.RED + "Het is al nacht.");
            return;
        }
        plugin.getGameManager().startNight();
    }

    private void handleDag(Player player) {
        if (!plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is geen actief spel.");
            return;
        }
        if (plugin.getGameManager().getState() == GameState.DAY) {
            player.sendMessage(ChatColor.RED + "Het is al dag.");
            return;
        }
        plugin.getGameManager().startDay();
    }

    private void handleEnd(Player player) {
        if (!plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is geen actief spel.");
            return;
        }
        plugin.getGameManager().endGame();
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("create", "freeze", "nacht", "dag", "end").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
