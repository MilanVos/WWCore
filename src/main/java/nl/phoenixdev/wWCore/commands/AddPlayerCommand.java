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

import java.util.Arrays;
import java.util.List;

public class AddPlayerCommand implements CommandExecutor, TabCompleter {

    private static final List<String> KLEUREN = Arrays.asList(
            "rood", "blauw", "groen", "geel", "oranje", "paars", "roze", "wit", "zwart", "cyaan", "grijs"
    );

    private final WWCore plugin;

    public AddPlayerCommand(WWCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("wwcore.host")) {
            sender.sendMessage(ChatColor.RED + "Je hebt geen toestemming voor dit commando.");
            return true;
        }

        if (args.length < 3) {
            sender.sendMessage(ChatColor.RED + "Gebruik: /addplayer <speler> <kleur> <rol>");
            return true;
        }

        if (!plugin.getGameManager().isActive()) {
            sender.sendMessage(ChatColor.RED + "Er is geen actief spel. Start eerst een spel met /host create.");
            return true;
        }

        String targetName = args[0];
        String kleur = args[1];
        String rol = args[2];

        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Speler '" + targetName + "' is niet online.");
            return true;
        }

        if (plugin.getPlayerManager().hasPlayer(target.getUuid())) {
            sender.sendMessage(ChatColor.RED + target.getName() + " is al toegevoegd aan het spel.");
            return true;
        }

        WWPlayer wwPlayer = plugin.getPlayerManager().addPlayer(target, kleur, rol);

        sender.sendMessage(ChatColor.GREEN + target.getName() + " toegevoegd als " + ChatColor.BOLD + rol
                + ChatColor.RESET + ChatColor.GREEN + " met kleur " + ChatColor.BOLD + kleur + ChatColor.RESET + ChatColor.GREEN + ".");
        target.sendMessage(ChatColor.GOLD + "Je bent toegevoegd aan het Weerwolven spel!");
        target.sendMessage(ChatColor.YELLOW + "Jouw kleur: " + ChatColor.BOLD + kleur);

        plugin.getGameManager().notifyHost("Speler toegevoegd: " + target.getName() + " | Kleur: " + kleur + " | Rol: " + rol);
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
        if (args.length == 2) {
            return KLEUREN.stream()
                    .filter(k -> k.startsWith(args[1].toLowerCase()))
                    .toList();
        }
        if (args.length == 3) {
            return plugin.getConfigManager().getAllRoles().keySet().stream()
                    .filter(r -> r.toLowerCase().startsWith(args[2].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
