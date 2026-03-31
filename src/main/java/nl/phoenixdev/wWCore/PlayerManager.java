package nl.phoenixdev.wWCore;

import nl.phoenixdev.wWCore.model.Role;
import nl.phoenixdev.wWCore.model.WWPlayer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scoreboard.*;

import java.util.*;
import java.util.stream.Collectors;

public class PlayerManager {

    private final WWCore plugin;
    private final NamespacedKey armorKey;
    private final NamespacedKey bookKey;

    private final Map<UUID, WWPlayer> players = new HashMap<>();
    private final Map<UUID, Scoreboard> playerBoards = new HashMap<>();

    private UUID hostUUID;
    private Scoreboard hostBoard;

    public PlayerManager(WWCore plugin) {
        this.plugin = plugin;
        this.armorKey = new NamespacedKey(plugin, "ww_armor");
        this.bookKey = new NamespacedKey(plugin, "ww_diary");
    }

    public WWPlayer addPlayer(Player player, String color) {
        WWPlayer wwPlayer = new WWPlayer(player.getUniqueId(), player.getName(), color, "burger");
        String discordId = plugin.getConfigManager().getDiscordLink(player.getName());
        if (discordId != null) wwPlayer.setDiscordId(discordId);
        players.put(player.getUniqueId(), wwPlayer);

        applyColoredArmor(player, color);
        giveGameBook(player);
        setupPlayerBoard(player);
        updateAllBoardTeams(player.getName());
        updateHostSidebar();
        return wwPlayer;
    }

    public void setupHostBoard(Player host) {
        this.hostUUID = host.getUniqueId();
        hostBoard = Bukkit.getScoreboardManager().getNewScoreboard();

        Team hideTeam = hostBoard.registerNewTeam("ww_hide");
        hideTeam.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
        hideTeam.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
        hideTeam.addEntry(host.getName());

        Objective obj = hostBoard.registerNewObjective("ww_host", "dummy",
                "\u00a76\u00a7lHOST OVERZICHT");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);
        obj.getScore("\u00a77Geen spelers nog...").setScore(0);

        host.setScoreboard(hostBoard);
    }

    private void setupPlayerBoard(Player player) {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();

        Team hideTeam = board.registerNewTeam("ww_hide");
        hideTeam.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
        hideTeam.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);

        for (WWPlayer p : players.values()) hideTeam.addEntry(p.getName());
        if (hostUUID != null) {
            Player host = Bukkit.getPlayer(hostUUID);
            if (host != null) hideTeam.addEntry(host.getName());
        }

        Objective obj = board.registerNewObjective("ww_role", "dummy",
                "\u00a76\u00a7lWEERWOLVEN");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);
        obj.getScore("\u00a77Wacht op /host start...").setScore(0);

        playerBoards.put(player.getUniqueId(), board);
        player.setScoreboard(board);
    }

    private void updateAllBoardTeams(String newName) {
        for (Scoreboard board : playerBoards.values()) {
            Team team = board.getTeam("ww_hide");
            if (team != null) team.addEntry(newName);
        }
        if (hostBoard != null) {
            Team team = hostBoard.getTeam("ww_hide");
            if (team != null) team.addEntry(newName);
        }
    }

    public void updatePlayerRoleSidebar(WWPlayer wwPlayer) {
        Scoreboard board = playerBoards.get(wwPlayer.getUuid());
        if (board == null) return;

        Objective old = board.getObjective("ww_role");
        if (old != null) old.unregister();

        Objective obj = board.registerNewObjective("ww_role", "dummy",
                "\u00a76\u00a7lWEERWOLVEN");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        Role role = Role.fromId(wwPlayer.getRole());
        if (role == null) {
            obj.getScore("\u00a77Geen rol...").setScore(0);
            return;
        }

        String aliveStr = wwPlayer.isAlive()
                ? "\u00a7a\u2714 Levend"
                : "\u00a7c\u2718 Ge\u00eblimineerd";
        String coupledStr = wwPlayer.isCoupled() ? " \u00a7d\u2665" : "";

        obj.getScore(aliveStr + coupledStr).setScore(0);
        obj.getScore("\u00a78\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500").setScore(1);
        obj.getScore("\u00a77" + getShortHint(role)).setScore(2);
        obj.getScore(" ").setScore(3);
        obj.getScore("\u00a7e\u00a7l" + role.getEmoji() + " " + role.getDisplayName().toUpperCase()).setScore(4);
        obj.getScore("\u00a78\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500").setScore(5);
    }

    public void updateHostSidebar() {
        if (hostBoard == null) return;

        Objective old = hostBoard.getObjective("ww_host");
        if (old != null) old.unregister();

        Objective obj = hostBoard.registerNewObjective("ww_host", "dummy",
                "\u00a76\u00a7lHOST OVERZICHT");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        List<WWPlayer> all = new ArrayList<>(players.values());
        if (all.isEmpty()) {
            obj.getScore("\u00a77Geen spelers nog...").setScore(0);
            return;
        }

        int score = all.size();
        for (WWPlayer p : all) {
            Role role = Role.fromId(p.getRole());
            String emoji = role != null ? role.getEmoji() : "?";
            String line = (p.isAlive() ? "\u00a7f" : "\u00a78\u00a7m") + p.getName()
                    + "\u00a7r \u00a7e" + emoji;
            obj.getScore(line).setScore(score--);
        }
    }

    public void updateAllRoleSidebars() {
        for (WWPlayer p : players.values()) {
            updatePlayerRoleSidebar(p);
        }
        updateHostSidebar();
    }

    private String getShortHint(Role role) {
        return switch (role) {
            case WEERWOLF -> "Stem: /ww | Chat: /wwchat";
            case ALPHA -> "Stem: /ww | Extra: /alpha | Chat: /wwchat";
            case BESMETTELIJKE_WEERWOLF -> "Stem: /ww | Besmet: /besmetten | Chat: /wwchat";
            case BURGER -> "Stem overdag: /vote";
            case ZIENER -> "Bekijk rol: /ziener";
            case HEKS -> "Drankjes: /heks redden|vergiftigen";
            case JAGER -> "Registreer doelwit: /jager";
            case ONSCHULDIG_MEISJE -> "Gluur: /glur (risico!)";
            case CUPIDO -> "Koppel jezelf: /cupido";
            case DIEF -> "Middenkaarten: /dief";
            case BESCHERMENGEL -> "Bescherm (3x): /bescherm";
            case BURGEMEESTER -> "Dubbelste stem: /vote";
            case ZONDEBOK -> "Stem overdag: /vote (sterft bij gelijkspel)";
            case DORPSOUDSTE -> "Overleeft eerste aanval. Stem: /vote";
        };
    }

    public void applyColoredArmor(Player player, String color) {
        Color c = getArmorColor(color);
        Material[] types = {Material.LEATHER_BOOTS, Material.LEATHER_LEGGINGS,
                Material.LEATHER_CHESTPLATE, Material.LEATHER_HELMET};
        for (Material type : types) {
            ItemStack item = new ItemStack(type);
            LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
            meta.setColor(c);
            meta.setDisplayName("\u00a77[WW] " + color);
            meta.setUnbreakable(true);
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_UNBREAKABLE, ItemFlag.HIDE_ENCHANTS);
            meta.getPersistentDataContainer().set(armorKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
            switch (type) {
                case LEATHER_HELMET -> player.getInventory().setHelmet(item);
                case LEATHER_CHESTPLATE -> player.getInventory().setChestplate(item);
                case LEATHER_LEGGINGS -> player.getInventory().setLeggings(item);
                case LEATHER_BOOTS -> player.getInventory().setBoots(item);
                default -> {}
            }
        }
    }

    public boolean isGameArmor(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;
        if (!item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer()
                .has(armorKey, PersistentDataType.BYTE);
    }

    public void giveGameBook(Player player) {
        ItemStack book = new ItemStack(Material.WRITABLE_BOOK);
        ItemMeta meta = book.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "\uD83D\uDCD6 Jouw Dagboek");
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.getPersistentDataContainer().set(bookKey, PersistentDataType.BYTE, (byte) 1);
        book.setItemMeta(meta);
        player.getInventory().setItem(8, book);
    }

    public boolean isGameBook(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;
        if (!item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(bookKey, PersistentDataType.BYTE);
    }

    public ItemStack findGameBook(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (isGameBook(item)) return item;
        }
        return null;
    }

    public void removeGameArmor(Player player) {
        if (isGameArmor(player.getInventory().getHelmet())) player.getInventory().setHelmet(null);
        if (isGameArmor(player.getInventory().getChestplate())) player.getInventory().setChestplate(null);
        if (isGameArmor(player.getInventory().getLeggings())) player.getInventory().setLeggings(null);
        if (isGameArmor(player.getInventory().getBoots())) player.getInventory().setBoots(null);
    }

    private Color getArmorColor(String color) {
        return switch (color.toLowerCase()) {
            case "rood", "red" -> Color.RED;
            case "blauw", "blue" -> Color.BLUE;
            case "groen", "green" -> Color.GREEN;
            case "geel", "yellow" -> Color.YELLOW;
            case "oranje", "orange" -> Color.ORANGE;
            case "paars", "purple" -> Color.PURPLE;
            case "roze", "pink" -> Color.fromRGB(255, 105, 180);
            case "wit", "white" -> Color.WHITE;
            case "zwart", "black" -> Color.fromRGB(30, 30, 30);
            case "cyaan", "cyan", "aqua" -> Color.AQUA;
            case "grijs", "gray", "grey" -> Color.SILVER;
            default -> Color.WHITE;
        };
    }

    public void restoreAll() {
        Scoreboard main = Bukkit.getScoreboardManager().getMainScoreboard();
        for (WWPlayer wwPlayer : players.values()) {
            Player bukkit = Bukkit.getPlayer(wwPlayer.getUuid());
            if (bukkit != null) {
                removeGameArmor(bukkit);
                bukkit.setScoreboard(main);
            }
        }
        if (hostUUID != null) {
            Player host = Bukkit.getPlayer(hostUUID);
            if (host != null) host.setScoreboard(main);
        }
        playerBoards.clear();
        hostBoard = null;
        hostUUID = null;
    }

    public void removePlayer(UUID uuid) {
        players.remove(uuid);
        playerBoards.remove(uuid);
    }

    public WWPlayer getPlayer(UUID uuid) {
        return players.get(uuid);
    }

    public WWPlayer getPlayerByName(String name) {
        return players.values().stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    public Collection<WWPlayer> getAllPlayers() {
        return players.values();
    }

    public List<WWPlayer> getAlivePlayers() {
        return players.values().stream()
                .filter(WWPlayer::isAlive)
                .collect(Collectors.toList());
    }

    public List<WWPlayer> getDeadPlayers() {
        return players.values().stream()
                .filter(p -> !p.isAlive())
                .collect(Collectors.toList());
    }

    public void clearPlayers() {
        players.clear();
        playerBoards.clear();
    }

    public boolean hasPlayer(UUID uuid) {
        return players.containsKey(uuid);
    }
}
