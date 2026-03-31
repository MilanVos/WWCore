package nl.phoenixdev.wWCore;

import nl.phoenixdev.wWCore.model.WWPlayer;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.*;
import java.util.stream.Collectors;

public class PlayerManager {

    private final WWCore plugin;
    private final Map<UUID, WWPlayer> players = new HashMap<>();
    private Scoreboard scoreboard;
    private Team hideNametagsTeam;

    public PlayerManager(WWCore plugin) {
        this.plugin = plugin;
    }

    public WWPlayer addPlayer(Player player, String color, String role) {
        WWPlayer wwPlayer = new WWPlayer(player.getUuid(), player.getName(), color, role);
        String discordId = plugin.getConfigManager().getDiscordLink(player.getName());
        if (discordId != null) {
            wwPlayer.setDiscordId(discordId);
        }
        players.put(player.getUuid(), wwPlayer);
        applyColor(player, color);
        if (hideNametagsTeam != null) {
            hideNametagsTeam.addPlayer(player);
        }
        return wwPlayer;
    }

    public void removePlayer(UUID uuid) {
        players.remove(uuid);
    }

    public WWPlayer getPlayer(UUID uuid) {
        return players.get(uuid);
    }

    public WWPlayer getPlayerByName(String name) {
        return players.values().stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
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
    }

    public boolean hasPlayer(UUID uuid) {
        return players.containsKey(uuid);
    }

    public void setupHideNametags() {
        scoreboard = plugin.getServer().getScoreboardManager().getNewScoreboard();
        hideNametagsTeam = scoreboard.registerNewTeam("ww_players");
        hideNametagsTeam.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
        for (WWPlayer wwPlayer : players.values()) {
            Player bukkit = plugin.getServer().getPlayer(wwPlayer.getUuid());
            if (bukkit != null) {
                hideNametagsTeam.addPlayer(bukkit);
                bukkit.setScoreboard(scoreboard);
            }
        }
    }

    public void restoreNametags() {
        if (hideNametagsTeam != null) {
            hideNametagsTeam.unregister();
            hideNametagsTeam = null;
        }
        Scoreboard main = plugin.getServer().getScoreboardManager().getMainScoreboard();
        for (WWPlayer wwPlayer : players.values()) {
            Player bukkit = plugin.getServer().getPlayer(wwPlayer.getUuid());
            if (bukkit != null) {
                bukkit.setScoreboard(main);
            }
        }
    }

    private void applyColor(Player player, String color) {
        ChatColor chatColor = parseChatColor(color);
        if (chatColor != null) {
            player.setDisplayName(chatColor + player.getName() + ChatColor.RESET);
            player.setPlayerListName(chatColor + player.getName() + ChatColor.RESET);
        }
    }

    public ChatColor parseChatColor(String color) {
        return switch (color.toLowerCase()) {
            case "rood", "red" -> ChatColor.RED;
            case "blauw", "blue" -> ChatColor.BLUE;
            case "groen", "green" -> ChatColor.GREEN;
            case "geel", "yellow" -> ChatColor.YELLOW;
            case "oranje", "orange" -> ChatColor.GOLD;
            case "paars", "purple" -> ChatColor.DARK_PURPLE;
            case "roze", "pink" -> ChatColor.LIGHT_PURPLE;
            case "wit", "white" -> ChatColor.WHITE;
            case "zwart", "black" -> ChatColor.BLACK;
            case "cyaan", "cyan", "aqua" -> ChatColor.AQUA;
            case "grijs", "gray", "grey" -> ChatColor.GRAY;
            default -> null;
        };
    }
}
