package nl.phoenixdev.wWCore;

import nl.phoenixdev.wWCore.model.GameState;
import nl.phoenixdev.wWCore.model.WWPlayer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;

public class GameManager {

    private final WWCore plugin;
    private GameState state = GameState.LOBBY;
    private UUID hostUUID;
    private boolean frozen = false;
    private final Map<UUID, UUID> votes = new HashMap<>();

    public GameManager(WWCore plugin) {
        this.plugin = plugin;
    }

    public void createGame(Player host) {
        state = GameState.DAY;
        hostUUID = host.getUuid();
        frozen = false;
        votes.clear();
        plugin.getPlayerManager().clearPlayers();
        plugin.getPlayerManager().setupHideNametags();
        plugin.getDiscordBot().start();
        broadcast(ChatColor.GOLD + "Het spel is gestart door " + host.getName() + "!");
        broadcast(ChatColor.YELLOW + "Naamplaatjes zijn verborgen. Veel plezier!");
    }

    public void endGame() {
        state = GameState.ENDED;
        frozen = false;
        votes.clear();
        setAllFrozen(false);
        plugin.getPlayerManager().restoreNametags();
        plugin.getDiscordBot().unmuteAll();
        plugin.getDiscordBot().shutdown();
        broadcast(ChatColor.RED + "Het spel is beëindigd.");
        plugin.getPlayerManager().clearPlayers();
        state = GameState.LOBBY;
    }

    public void setFrozen(boolean freeze) {
        this.frozen = freeze;
        setAllFrozen(freeze);
        if (freeze) {
            broadcast(ChatColor.AQUA + "Alle spelers zijn bevroren.");
        } else {
            broadcast(ChatColor.AQUA + "Alle spelers zijn ontbevroren.");
        }
    }

    private void setAllFrozen(boolean freeze) {
        for (WWPlayer wwPlayer : plugin.getPlayerManager().getAllPlayers()) {
            if (hostUUID != null && wwPlayer.getUuid().equals(hostUUID)) continue;
            wwPlayer.setFrozen(freeze);
        }
    }

    public void startNight() {
        state = GameState.NIGHT;
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.getWorld().setTime(18000L);
            break;
        }
        for (WWPlayer wwPlayer : plugin.getPlayerManager().getAlivePlayers()) {
            Player player = Bukkit.getPlayer(wwPlayer.getUuid());
            if (player == null) continue;
            Location house = wwPlayer.getHouse();
            if (house == null) {
                house = plugin.getConfigManager().getHouse(wwPlayer.getName());
            }
            if (house != null) {
                player.teleport(house);
                player.sendMessage(ChatColor.DARK_BLUE + "Het is nacht. Je bent naar je huisje geteleporteerd.");
            } else {
                player.sendMessage(ChatColor.RED + "Geen huisje ingesteld. Gebruik /sethouse <speler> om een huisje in te stellen.");
            }
        }
        plugin.getDiscordBot().muteAll(true);
        broadcast(ChatColor.DARK_BLUE + "" + ChatColor.BOLD + "Het is nacht gevallen...");
    }

    public void startDay() {
        state = GameState.DAY;
        votes.clear();
        broadcast(ChatColor.YELLOW + "" + ChatColor.BOLD + "Een nieuwe dag begint!");
        plugin.getDiscordBot().muteAll(false);

        Location spawn = plugin.getConfigManager().getSpawn();
        if (spawn != null) {
            for (WWPlayer wwPlayer : plugin.getPlayerManager().getAlivePlayers()) {
                Player player = Bukkit.getPlayer(wwPlayer.getUuid());
                if (player != null) {
                    player.teleport(spawn);
                }
            }
        }
    }

    public boolean castVote(Player voter, String targetName) {
        if (state != GameState.DAY && state != GameState.VOTING) return false;
        WWPlayer voterWW = plugin.getPlayerManager().getPlayer(voter.getUuid());
        if (voterWW == null || !voterWW.isAlive()) {
            voter.sendMessage(ChatColor.RED + "Je kunt niet stemmen als je niet in het spel zit of dood bent.");
            return false;
        }
        if (hostUUID != null && voter.getUuid().equals(hostUUID)) {
            voter.sendMessage(ChatColor.RED + "De host kan niet stemmen.");
            return false;
        }
        WWPlayer targetWW = plugin.getPlayerManager().getPlayerByName(targetName);
        if (targetWW == null || !targetWW.isAlive()) {
            voter.sendMessage(ChatColor.RED + "Die speler zit niet in het spel of is al dood.");
            return false;
        }
        if (targetWW.getUuid().equals(voter.getUuid())) {
            voter.sendMessage(ChatColor.RED + "Je kunt niet op jezelf stemmen.");
            return false;
        }

        votes.put(voter.getUuid(), targetWW.getUuid());
        state = GameState.VOTING;
        voter.sendMessage(ChatColor.GREEN + "Je stem is anoniem uitgebracht.");
        broadcast(ChatColor.GRAY + "Een stem is uitgebracht. (" + votes.size() + "/" + getEligibleVoterCount() + ")");

        if (votes.size() >= getEligibleVoterCount()) {
            Bukkit.getScheduler().runTask(plugin, this::resolveVotes);
        }
        return true;
    }

    private int getEligibleVoterCount() {
        int count = 0;
        for (WWPlayer p : plugin.getPlayerManager().getAlivePlayers()) {
            if (hostUUID != null && p.getUuid().equals(hostUUID)) continue;
            count++;
        }
        return count;
    }

    private void resolveVotes() {
        Map<UUID, Integer> voteCounts = new HashMap<>();
        for (UUID voted : votes.values()) {
            voteCounts.merge(voted, 1, Integer::sum);
        }

        UUID mostVoted = null;
        int maxVotes = 0;
        boolean tie = false;

        for (Map.Entry<UUID, Integer> entry : voteCounts.entrySet()) {
            if (entry.getValue() > maxVotes) {
                maxVotes = entry.getValue();
                mostVoted = entry.getKey();
                tie = false;
            } else if (entry.getValue() == maxVotes) {
                tie = true;
            }
        }

        broadcast(ChatColor.GOLD + "=== Stemresultaten ===");
        for (Map.Entry<UUID, Integer> entry : voteCounts.entrySet()) {
            WWPlayer p = plugin.getPlayerManager().getPlayer(entry.getKey());
            if (p != null) {
                broadcast(ChatColor.YELLOW + p.getName() + ": " + entry.getValue() + " stem(men)");
            }
        }

        if (tie || mostVoted == null) {
            broadcast(ChatColor.RED + "Gelijkspel! Niemand wordt geëlimineerd.");
            votes.clear();
            state = GameState.DAY;
            return;
        }

        WWPlayer eliminated = plugin.getPlayerManager().getPlayer(mostVoted);
        if (eliminated != null) {
            eliminatePlayer(eliminated);
        }
        votes.clear();
        state = GameState.DAY;
    }

    public void eliminatePlayer(WWPlayer wwPlayer) {
        wwPlayer.setAlive(false);
        Player player = Bukkit.getPlayer(wwPlayer.getUuid());
        broadcast(ChatColor.RED + wwPlayer.getName() + " is geëlimineerd uit het spel!");
        if (player != null) {
            player.sendMessage(ChatColor.DARK_RED + "Je bent geëlimineerd. Je kunt het spel nog volgen, maar je mag niet meer meepraten.");
        }
        if (wwPlayer.getDiscordId() != null) {
            plugin.getDiscordBot().mutePlayer(wwPlayer.getDiscordId(), true);
        }
        notifyHost("Geëlimineerde speler: " + wwPlayer.getName() + " (Rol: " + wwPlayer.getRole() + ")");
    }

    public void notifyHost(String message) {
        if (hostUUID == null) return;
        Player host = Bukkit.getPlayer(hostUUID);
        if (host != null) {
            host.sendMessage(ChatColor.DARK_GRAY + "[HOST] " + ChatColor.WHITE + message);
        }
    }

    private void broadcast(String message) {
        Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', message));
    }

    public GameState getState() {
        return state;
    }

    public UUID getHostUUID() {
        return hostUUID;
    }

    public boolean isFrozen() {
        return frozen;
    }

    public boolean isActive() {
        return state != GameState.LOBBY && state != GameState.ENDED;
    }

    public Map<UUID, UUID> getVotes() {
        return Collections.unmodifiableMap(votes);
    }
}
