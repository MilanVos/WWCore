package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import nl.phoenixdev.wWCore.model.GameState;
import nl.phoenixdev.wWCore.model.WWPlayer;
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
            sendHelp(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "create" -> handleCreate(player);
            case "start" -> handleStart(player);
            case "freeze" -> handleFreeze(player);
            case "nacht" -> handleNacht(player);
            case "dag" -> handleDag(player);
            case "end" -> handleEnd(player);
            case "status" -> handleStatus(player);
            case "list" -> handleList(player);
            case "eliminate" -> handleEliminate(player, args);
            case "dagboek" -> handleDagboek(player, args);
            default -> sendHelp(player);
        }
        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "      🎮 HOST COMMANDO'S");
        player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage(ChatColor.YELLOW + "/host dagboek <speler> " + ChatColor.GRAY + "— Lees het dagboek van een speler");
        player.sendMessage(ChatColor.YELLOW + "/host create " + ChatColor.GRAY + "— Start een nieuw spel");
        player.sendMessage(ChatColor.YELLOW + "/host start " + ChatColor.GRAY + "— Verdeel rollen automatisch & onthul ze");
        player.sendMessage(ChatColor.YELLOW + "/host freeze " + ChatColor.GRAY + "— Bevries/ontbevrijs spelers");
        player.sendMessage(ChatColor.YELLOW + "/host nacht " + ChatColor.GRAY + "— Start de nacht (5s countdown)");
        player.sendMessage(ChatColor.YELLOW + "/host dag " + ChatColor.GRAY + "— Start de dag (lost nachtacties op)");
        player.sendMessage(ChatColor.YELLOW + "/host status " + ChatColor.GRAY + "— Toon spelstatus (zonder rollen)");
        player.sendMessage(ChatColor.YELLOW + "/host list " + ChatColor.GRAY + "— Toon alle spelers met rollen");
        player.sendMessage(ChatColor.YELLOW + "/host eliminate <speler> " + ChatColor.GRAY + "— Elimineer een speler");
        player.sendMessage(ChatColor.YELLOW + "/host end " + ChatColor.GRAY + "— Beëindig het spel");
        player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private void handleCreate(Player player) {
        if (plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is al een spel actief. Gebruik /host end om het te beëindigen.");
            return;
        }
        plugin.getGameManager().createGame(player);
        player.sendMessage(ChatColor.GREEN + "✔ Spel aangemaakt! Voeg spelers toe met /addplayer <speler> <kleur>.");
        player.sendMessage(ChatColor.YELLOW + "Gebruik daarna /host start om rollen automatisch te verdelen.");
    }

    private void handleStart(Player player) {
        if (!plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is geen actief spel. Gebruik eerst /host create.");
            return;
        }
        player.sendMessage(ChatColor.GOLD + "🎭 Rollen worden verdeeld...");
        plugin.getGameManager().startGame();
    }

    private void handleFreeze(Player player) {
        if (!plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is geen actief spel.");
            return;
        }
        boolean newState = !plugin.getGameManager().isFrozen();
        plugin.getGameManager().setFrozen(newState);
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
        player.sendMessage(ChatColor.DARK_PURPLE + "🌙 Nacht-countdown gestart!");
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

    private void handleStatus(Player player) {
        if (!plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is geen actief spel.");
            return;
        }
        for (String line : plugin.getGameManager().getStatusLines(false)) {
            player.sendMessage(line);
        }
    }

    private void handleList(Player player) {
        if (!plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is geen actief spel.");
            return;
        }
        for (String line : plugin.getGameManager().getStatusLines(true)) {
            player.sendMessage(line);
        }
    }

    private void handleEliminate(Player player, String[] args) {
        if (!plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is geen actief spel.");
            return;
        }
        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Gebruik: /host eliminate <speler>");
            return;
        }
        String targetName = args[1];
        WWPlayer target = plugin.getPlayerManager().getPlayerByName(targetName);
        if (target == null) {
            player.sendMessage(ChatColor.RED + "Speler '" + targetName + "' is niet in het spel.");
            return;
        }
        if (!target.isAlive()) {
            player.sendMessage(ChatColor.RED + target.getName() + " is al geëlimineerd.");
            return;
        }
        if (target.getUuid().equals(plugin.getGameManager().getHostUUID())) {
            player.sendMessage(ChatColor.RED + "Je kunt de host niet elimineren.");
            return;
        }
        plugin.getGameManager().eliminatePlayer(target);
        player.sendMessage(ChatColor.GOLD + "✔ " + target.getName() + " handmatig geëlimineerd.");
    }

    private void handleDagboek(Player player, String[] args) {
        if (!plugin.getGameManager().isActive()) {
            player.sendMessage(ChatColor.RED + "Er is geen actief spel.");
            return;
        }
        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Gebruik: /host dagboek <speler>");
            return;
        }
        WWPlayer target = plugin.getPlayerManager().getPlayerByName(args[1]);
        if (target == null) {
            player.sendMessage(ChatColor.RED + "Speler '" + args[1] + "' is niet in het spel.");
            return;
        }
        org.bukkit.entity.Player targetOnline = org.bukkit.Bukkit.getPlayer(target.getUuid());
        if (targetOnline == null) {
            player.sendMessage(ChatColor.RED + target.getName() + " is momenteel offline.");
            return;
        }
        org.bukkit.inventory.ItemStack book = plugin.getPlayerManager().findGameBook(targetOnline);
        if (book == null || book.getType() != org.bukkit.Material.WRITABLE_BOOK) {
            player.sendMessage(ChatColor.RED + target.getName() + " heeft geen dagboek in zijn inventaris.");
            return;
        }
        org.bukkit.inventory.meta.BookMeta srcMeta = (org.bukkit.inventory.meta.BookMeta) book.getItemMeta();
        java.util.List<String> pages = srcMeta.getPages();

        org.bukkit.inventory.ItemStack writtenBook = new org.bukkit.inventory.ItemStack(org.bukkit.Material.WRITTEN_BOOK);
        org.bukkit.inventory.meta.BookMeta writtenMeta = (org.bukkit.inventory.meta.BookMeta) writtenBook.getItemMeta();
        writtenMeta.setTitle("\uD83D\uDCD6 Dagboek van " + target.getName());
        writtenMeta.setAuthor(target.getName());
        writtenMeta.setPages(pages.isEmpty() ? java.util.List.of(ChatColor.GRAY + "(Leeg dagboek)") : pages);
        writtenBook.setItemMeta(writtenMeta);

        player.getInventory().addItem(writtenBook);
        player.sendMessage(ChatColor.GOLD + "\uD83D\uDCD6 Je hebt het dagboek van " + ChatColor.WHITE + target.getName()
                + ChatColor.GOLD + " ontvangen!");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("create", "start", "freeze", "nacht", "dag", "status", "list", "eliminate", "dagboek", "end")
                    .stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("eliminate") || args[0].equalsIgnoreCase("dagboek"))) {
            return plugin.getPlayerManager().getAllPlayers().stream()
                    .map(WWPlayer::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
