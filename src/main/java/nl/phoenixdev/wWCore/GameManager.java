package nl.phoenixdev.wWCore;

import nl.phoenixdev.wWCore.model.GameState;
import nl.phoenixdev.wWCore.model.Role;
import nl.phoenixdev.wWCore.model.WWPlayer;
import nl.phoenixdev.wWCore.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class GameManager {

    private final WWCore plugin;
    private GameState state = GameState.LOBBY;
    private UUID hostUUID;
    private boolean frozen = false;
    private boolean transitioning = false;
    private int roundNumber = 0;
    private final Map<UUID, UUID> votes = new HashMap<>();
    private BossBar votingBossBar;
    private BukkitTask hostActionBarTask;
    private BukkitTask frozenActionBarTask;

    public GameManager(WWCore plugin) {
        this.plugin = plugin;
    }

    public void createGame(Player host) {
        state = GameState.DAY;
        hostUUID = host.getUniqueId();
        frozen = false;
        transitioning = false;
        roundNumber = 1;
        votes.clear();
        plugin.getPlayerManager().clearPlayers();
        plugin.getPlayerManager().setupHostBoard(host);
        plugin.getDiscordBot().start();

        broadcastBordered(
                ChatColor.GOLD + "" + ChatColor.BOLD + "WEERWOLVEN",
                ChatColor.YELLOW + "Gestart door " + host.getName()
        );

        MessageUtils.broadcastTitle(
                ChatColor.GOLD + "" + ChatColor.BOLD + "WEERWOLVEN",
                ChatColor.YELLOW + "Het spel begint!"
        );
        MessageUtils.broadcastSound(Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 0.8f);

        clearAllMobs();
        startHostActionBarTask();
        startFrozenActionBarTask();
    }

    private void clearAllMobs() {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity instanceof Player) continue;
                if (entity instanceof LivingEntity) {
                    entity.remove();
                }
            }
        }
    }

    public void endGame() {
        state = GameState.ENDED;
        frozen = false;
        transitioning = false;
        votes.clear();
        setAllFrozen(false);
        removeVotingBossBar();
        stopHostActionBarTask();
        stopFrozenActionBarTask();
        plugin.getPlayerManager().restoreAll();
        plugin.getDiscordBot().unmuteAll();
        plugin.getDiscordBot().shutdown();

        MessageUtils.broadcastTitle(
                ChatColor.RED + "" + ChatColor.BOLD + "SPEL VOORBIJ",
                ChatColor.GRAY + "Tot de volgende keer!"
        );
        MessageUtils.broadcastSound(Sound.ENTITY_WITHER_DEATH, 0.8f, 1.2f);
        broadcast(ChatColor.RED + "Het spel is beëindigd.");
        plugin.getPlayerManager().clearPlayers();
        state = GameState.LOBBY;
    }

    public void setFrozen(boolean freeze) {
        this.frozen = freeze;
        setAllFrozen(freeze);
        if (freeze) {
            broadcast(ChatColor.AQUA + "❄ Alle spelers zijn bevroren.");
        } else {
            broadcast(ChatColor.AQUA + "✔ Alle spelers zijn ontbevroren.");
        }
    }

    private void setAllFrozen(boolean freeze) {
        for (WWPlayer wwPlayer : plugin.getPlayerManager().getAllPlayers()) {
            if (hostUUID != null && wwPlayer.getUuid().equals(hostUUID)) continue;
            wwPlayer.setFrozen(freeze);
        }
    }

    public void startNight() {
        if (transitioning) return;
        transitioning = true;

        List<WWPlayer> missingHouse = new ArrayList<>();
        for (WWPlayer p : plugin.getPlayerManager().getAlivePlayers()) {
            Location house = p.getHouse() != null ? p.getHouse() : plugin.getConfigManager().getHouse(p.getName());
            if (house == null) missingHouse.add(p);
        }
        if (!missingHouse.isEmpty()) {
            StringBuilder names = new StringBuilder();
            for (WWPlayer p : missingHouse) names.append(p.getName()).append(", ");
            notifyHost(ChatColor.RED + "⚠ Geen huisje ingesteld voor: " + names.substring(0, names.length() - 2));
        }

        broadcast(ChatColor.DARK_PURPLE + "De nacht nadert...");

        for (int i = 5; i >= 1; i--) {
            final int count = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                String bar = ChatColor.DARK_PURPLE + "" + ChatColor.BOLD + "🌙 Nacht valt in "
                        + ChatColor.LIGHT_PURPLE + ChatColor.BOLD + count
                        + ChatColor.DARK_PURPLE + ChatColor.BOLD + " seconde" + (count != 1 ? "n" : "") + "...";
                for (WWPlayer wwPlayer : plugin.getPlayerManager().getAlivePlayers()) {
                    Player bp = Bukkit.getPlayer(wwPlayer.getUuid());
                    if (bp != null) {
                        MessageUtils.sendActionBar(bp, bar);
                        MessageUtils.sendSound(bp, Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f + (5 - count) * 0.08f);
                    }
                }
                notifyHost(ChatColor.DARK_PURPLE + "Nacht in " + count + "...");
            }, (long)(5 - i) * 20L);
        }

        Bukkit.getScheduler().runTaskLater(plugin, this::executeNight, 5 * 20L);
    }

    private void executeNight() {
        state = GameState.NIGHT;
        transitioning = false;
        roundNumber++;

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.getWorld().setTime(18000L);
            break;
        }

        MessageUtils.broadcastTitle(
                ChatColor.DARK_PURPLE + "" + ChatColor.BOLD + "🌙 NACHT",
                ChatColor.GRAY + "Ga naar je huisje..."
        );
        MessageUtils.broadcastSound(Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.6f, 0.7f);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (WWPlayer wwPlayer : plugin.getPlayerManager().getAlivePlayers()) {
                Player player = Bukkit.getPlayer(wwPlayer.getUuid());
                if (player == null) continue;
                player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 30, 1, false, false));
                Location house = wwPlayer.getHouse() != null
                        ? wwPlayer.getHouse()
                        : plugin.getConfigManager().getHouse(wwPlayer.getName());
                if (house != null) {
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        player.teleport(house);
                        player.sendMessage(ChatColor.DARK_PURPLE + "Je bent naar je huisje geteleporteerd.");
                    }, 15L);
                } else {
                    player.sendMessage(ChatColor.RED + "⚠ Geen huisje ingesteld!");
                }
            }
        }, 5L);

        plugin.getDiscordBot().muteAll(true);
        broadcast(ChatColor.DARK_PURPLE + "" + ChatColor.BOLD + "═══════════ 🌙 NACHT ═══════════");

        Bukkit.getScheduler().runTaskLater(plugin, () ->
            plugin.getRoleManager().sendNightInstructions(), 30L);
    }

    public void startGame() {
        List<WWPlayer> players = new ArrayList<>(plugin.getPlayerManager().getAlivePlayers());
        players.removeIf(p -> p.getUuid().equals(hostUUID));

        if (players.size() < 3) {
            notifyHost(ChatColor.RED + "Er zijn minimaal 3 spelers nodig om te starten (exclusief host).");
            return;
        }

        Location spawn = plugin.getConfigManager().getSpawn();
        if (spawn != null) {
            for (WWPlayer wwPlayer : plugin.getPlayerManager().getAllPlayers()) {
                Player p = Bukkit.getPlayer(wwPlayer.getUuid());
                if (p != null) p.teleport(spawn);
            }
        }

        plugin.getRoleManager().reset();
        plugin.getRoleManager().distributeRoles(players);

        broadcast(MessageUtils.BORDER);
        broadcast(ChatColor.GOLD + "" + ChatColor.BOLD + "  🎭 ROLLEN WORDEN VERDEELD...");
        broadcast(MessageUtils.BORDER);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.getRoleManager().notifyPlayersOfRoles();
            notifyHost(ChatColor.GREEN + "✔ Rollen verdeeld aan " + players.size() + " spelers. Het spel kan beginnen!");
        }, 40L);
    }

    public void startDay() {
        if (state == GameState.NIGHT) {
            plugin.getRoleManager().resolveNightActions();
        }
        state = GameState.DAY;
        votes.clear();
        removeVotingBossBar();

        MessageUtils.broadcastTitle(
                ChatColor.YELLOW + "" + ChatColor.BOLD + "☀ DAG " + roundNumber,
                ChatColor.GOLD + "Bespreek wie de weerwolf is!"
        );
        MessageUtils.broadcastSound(Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);
        plugin.getDiscordBot().muteAll(false);

        Location spawn = plugin.getConfigManager().getSpawn();
        if (spawn != null) {
            for (WWPlayer wwPlayer : plugin.getPlayerManager().getAlivePlayers()) {
                Player player = Bukkit.getPlayer(wwPlayer.getUuid());
                if (player != null) player.teleport(spawn);
            }
        }

        broadcast(ChatColor.YELLOW + "" + ChatColor.BOLD + "═══════════ ☀ DAG " + roundNumber + " ═══════════");
    }

    public boolean castVote(Player voter, String targetName) {
        if (state != GameState.DAY && state != GameState.VOTING) return false;

        WWPlayer voterWW = plugin.getPlayerManager().getPlayer(voter.getUniqueId());
        if (voterWW == null || !voterWW.isAlive()) {
            voter.sendMessage(ChatColor.RED + "Je kunt niet stemmen als je niet in het spel zit of dood bent.");
            return false;
        }
        if (hostUUID != null && voter.getUniqueId().equals(hostUUID)) {
            voter.sendMessage(ChatColor.RED + "De host kan niet stemmen.");
            return false;
        }
        WWPlayer targetWW = plugin.getPlayerManager().getPlayerByName(targetName);
        if (targetWW == null || !targetWW.isAlive()) {
            voter.sendMessage(ChatColor.RED + "Die speler zit niet in het spel of is al dood.");
            return false;
        }
        if (targetWW.getUuid().equals(voter.getUniqueId())) {
            voter.sendMessage(ChatColor.RED + "Je kunt niet op jezelf stemmen.");
            return false;
        }

        boolean firstVote = votes.isEmpty();
        votes.put(voter.getUniqueId(), targetWW.getUuid());
        state = GameState.VOTING;

        if (firstVote) createVotingBossBar();
        updateVotingBossBar();

        voter.sendMessage(ChatColor.GREEN + "✔ Je stem is anoniem uitgebracht.");
        MessageUtils.sendSound(voter, Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.2f);
        broadcast(ChatColor.GRAY + "🗳 Een stem is uitgebracht. ("
                + ChatColor.YELLOW + votes.size() + ChatColor.GRAY + "/"
                + ChatColor.YELLOW + getEligibleVoterCount() + ChatColor.GRAY + ")");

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
        removeVotingBossBar();

        Map<UUID, Integer> voteCounts = new HashMap<>();
        for (Map.Entry<UUID, UUID> voteEntry : votes.entrySet()) {
            WWPlayer voter = plugin.getPlayerManager().getPlayer(voteEntry.getKey());
            int weight = (voter != null && "burgemeester".equalsIgnoreCase(voter.getRole())) ? 2 : 1;
            voteCounts.merge(voteEntry.getValue(), weight, Integer::sum);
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

        broadcast(MessageUtils.BORDER);
        broadcast(ChatColor.GOLD + "" + ChatColor.BOLD + "         🗳 STEMRESULTATEN");
        broadcast(MessageUtils.BORDER);
        for (Map.Entry<UUID, Integer> entry : voteCounts.entrySet()) {
            WWPlayer p = plugin.getPlayerManager().getPlayer(entry.getKey());
            if (p != null) {
                String bar = buildVoteBar(entry.getValue(), maxVotes);
                broadcast(ChatColor.YELLOW + "  " + p.getName() + " " + bar + " " + ChatColor.WHITE + entry.getValue());
            }
        }
        broadcast(MessageUtils.BORDER);

        if (tie || mostVoted == null) {
            UUID zondebokUUID = plugin.getRoleManager().getZondebokUUID();
            WWPlayer zondebok = zondebokUUID != null ? plugin.getPlayerManager().getPlayer(zondebokUUID) : null;
            if (zondebok != null && zondebok.isAlive()) {
                broadcast(MessageUtils.BORDER);
                MessageUtils.broadcastTitle(
                        ChatColor.GOLD + "" + ChatColor.BOLD + "GELIJKSPEL!",
                        ChatColor.GRAY + "De Zondebok betaalt de prijs..."
                );
                MessageUtils.broadcastSound(Sound.ENTITY_GOAT_SCREAMING_AMBIENT, 1.0f, 0.7f);
                broadcast(ChatColor.GOLD + "Gelijkspel! De \uD83D\uDC10 Zondebok " + ChatColor.WHITE + zondebok.getName()
                        + ChatColor.GOLD + " sterft als vervanging!");
                broadcast(MessageUtils.BORDER);
                votes.clear();
                state = GameState.DAY;
                eliminatePlayer(zondebok);
            } else {
                MessageUtils.broadcastTitle(
                        ChatColor.GOLD + "" + ChatColor.BOLD + "GELIJKSPEL!",
                        ChatColor.GRAY + "Niemand wordt geëlimineerd"
                );
                MessageUtils.broadcastSound(Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
                broadcast(ChatColor.RED + "Gelijkspel! Niemand wordt geëlimineerd.");
                votes.clear();
                state = GameState.DAY;
            }
            return;
        }

        WWPlayer eliminated = plugin.getPlayerManager().getPlayer(mostVoted);
        if (eliminated != null) eliminatePlayer(eliminated);
        votes.clear();
        state = GameState.DAY;
    }

    private String buildVoteBar(int value, int max) {
        int filled = max > 0 ? (int) Math.round((double) value / max * 8) : 0;
        StringBuilder bar = new StringBuilder(ChatColor.DARK_GRAY + "[");
        for (int i = 0; i < 8; i++) {
            bar.append(i < filled ? ChatColor.YELLOW + "█" : ChatColor.DARK_GRAY + "░");
        }
        bar.append(ChatColor.DARK_GRAY + "]");
        return bar.toString();
    }

    public void eliminatePlayer(WWPlayer wwPlayer) {
        if (!wwPlayer.isAlive()) return;

        Role elimRole = Role.fromId(wwPlayer.getRole());
        if (elimRole == Role.DORPSOUDSTE && !wwPlayer.isDorpsoudsteSurvived()) {
            wwPlayer.setDorpsoudsteSurvived(true);
            Player elimPlayer = Bukkit.getPlayer(wwPlayer.getUuid());
            broadcast(MessageUtils.BORDER);
            broadcast(ChatColor.GOLD + "" + ChatColor.BOLD + "  \uD83E\uDDD3 " + wwPlayer.getName()
                    + ChatColor.YELLOW + " overleeft de aanval dankzij zijn wijsheid!");
            broadcast(ChatColor.GRAY + "  De Dorpsoudste schudde het af... maar de volgende aanval is fataal.");
            broadcast(MessageUtils.BORDER);
            if (elimPlayer != null) {
                MessageUtils.sendTitle(elimPlayer,
                        ChatColor.GREEN + "" + ChatColor.BOLD + "\uD83E\uDDD3 OVERLEEFD!",
                        ChatColor.GRAY + "Je bent de Dorpsoudste \u2014 de volgende aanval is fataal!",
                        10, 80, 20
                );
                elimPlayer.sendMessage(ChatColor.GREEN + "\uD83E\uDDD3 Je hebt de aanval overleefd! Maar pas op \u2014 de volgende is fataal.");
                MessageUtils.sendSound(elimPlayer, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 0.5f);
            }
            notifyHost(ChatColor.GOLD + "\uD83E\uDDD3 Dorpsoudste " + ChatColor.WHITE + wwPlayer.getName()
                    + ChatColor.GOLD + " overleefde eerste aanval (schild verbruikt).");
            plugin.getPlayerManager().updatePlayerRoleSidebar(wwPlayer);
            plugin.getPlayerManager().updateHostSidebar();
            return;
        }

        wwPlayer.setAlive(false);
        Player player = Bukkit.getPlayer(wwPlayer.getUuid());

        Role role = Role.fromId(wwPlayer.getRole());
        String roleDisplay = role != null ? role.getEmoji() + " " + role.getDisplayName() : wwPlayer.getRole();

        broadcast(MessageUtils.BORDER);
        broadcast(ChatColor.RED + "" + ChatColor.BOLD + "  💀 " + wwPlayer.getName() + " IS GEËLIMINEERD! "
                + ChatColor.GRAY + "(" + roleDisplay + ChatColor.GRAY + ")");
        broadcast(MessageUtils.BORDER);

        MessageUtils.broadcastTitle(
                ChatColor.RED + "" + ChatColor.BOLD + "💀 " + wwPlayer.getName(),
                ChatColor.GRAY + "was " + roleDisplay
        );
        MessageUtils.broadcastSound(Sound.ENTITY_WITHER_SPAWN, 0.7f, 0.8f);

        if (player != null) {
            MessageUtils.sendTitle(player,
                    ChatColor.DARK_RED + "" + ChatColor.BOLD + "JE BENT DOOD",
                    ChatColor.GRAY + "Je mag het spel nog volgen",
                    10, 80, 20
            );
            player.sendMessage(ChatColor.DARK_RED + "Je bent geëlimineerd. Je kunt het spel volgen als toeschouwer.");
        }

        if (wwPlayer.getDiscordId() != null) {
            plugin.getDiscordBot().mutePlayer(wwPlayer.getDiscordId(), true);
        }

        notifyHost(ChatColor.GOLD + "Geëlimineerd: " + ChatColor.WHITE + wwPlayer.getName()
                + ChatColor.GRAY + " | Rol: " + ChatColor.YELLOW + roleDisplay);

        plugin.getPlayerManager().updatePlayerRoleSidebar(wwPlayer);
        plugin.getPlayerManager().updateHostSidebar();

        if (role == Role.JAGER) {
            plugin.getRoleManager().setPendingHunter(wwPlayer.getUuid());
            if (player != null) {
                player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "🏹 Je bent geëlimineerd maar je hebt nog één schot!");
                player.sendMessage(ChatColor.YELLOW + "Gebruik " + ChatColor.BOLD + "/jager <speler>" + ChatColor.YELLOW + " om je laatste schot te lossen!");
                MessageUtils.sendTitle(player,
                        ChatColor.GOLD + "" + ChatColor.BOLD + "🏹 JAGER!",
                        ChatColor.YELLOW + "Gebruik /jager <speler> voor je laatste schot!",
                        10, 100, 20
                );
            }
            notifyHost(ChatColor.GOLD + "🏹 Jager " + ChatColor.WHITE + wwPlayer.getName() + ChatColor.GOLD + " wacht op zijn schot (/jager).");
        }

        if (wwPlayer.isCoupled()) {
            UUID partnerUUID = wwPlayer.getCoupledWith();
            wwPlayer.setCoupledWith(null);
            WWPlayer partner = plugin.getPlayerManager().getPlayer(partnerUUID);
            if (partner != null && partner.isAlive()) {
                partner.setCoupledWith(null);
                final WWPlayer finalPartner = partner;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    broadcast(ChatColor.LIGHT_PURPLE + "💘 " + wwPlayer.getName()
                            + " stierf... " + finalPartner.getName() + " kon niet zonder hem/haar leven.");
                    eliminatePlayer(finalPartner);
                }, 40L);
            }
        }
    }

    private void createVotingBossBar() {
        int total = getEligibleVoterCount();
        votingBossBar = Bukkit.createBossBar(
                ChatColor.YELLOW + "" + ChatColor.BOLD + "🗳 Stemmen: 0/" + total + " — Stem met /vote <speler>",
                BarColor.YELLOW,
                BarStyle.SEGMENTED_10
        );
        for (WWPlayer p : plugin.getPlayerManager().getAlivePlayers()) {
            Player bp = Bukkit.getPlayer(p.getUuid());
            if (bp != null) votingBossBar.addPlayer(bp);
        }
        votingBossBar.setVisible(true);
    }

    private void updateVotingBossBar() {
        if (votingBossBar == null) return;
        int total = getEligibleVoterCount();
        votingBossBar.setTitle(ChatColor.YELLOW + "" + ChatColor.BOLD + "🗳 Stemmen: "
                + votes.size() + "/" + total);
        votingBossBar.setProgress(total > 0 ? Math.min(1.0, (double) votes.size() / total) : 0.0);
    }

    private void removeVotingBossBar() {
        if (votingBossBar != null) {
            votingBossBar.removeAll();
            votingBossBar = null;
        }
    }

    private void startHostActionBarTask() {
        stopHostActionBarTask();
        hostActionBarTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (hostUUID == null) return;
            Player host = Bukkit.getPlayer(hostUUID);
            if (host == null) return;
            String stateStr = switch (state) {
                case DAY -> ChatColor.GREEN + "" + ChatColor.BOLD + "☀ DAG " + roundNumber;
                case NIGHT -> ChatColor.DARK_PURPLE + "" + ChatColor.BOLD + "🌙 NACHT";
                case VOTING -> ChatColor.YELLOW + "" + ChatColor.BOLD + "🗳 STEMMEN";
                default -> ChatColor.GRAY + "LOBBY";
            };
            int alive = plugin.getPlayerManager().getAlivePlayers().size();
            int total = plugin.getPlayerManager().getAllPlayers().size();
            MessageUtils.sendActionBar(host,
                    ChatColor.DARK_GRAY + "[HOST] " + stateStr
                            + ChatColor.DARK_GRAY + " | " + ChatColor.GREEN + "✔ " + alive
                            + ChatColor.DARK_GRAY + "/" + ChatColor.WHITE + total
                            + ChatColor.DARK_GRAY + " | 🗳 " + ChatColor.YELLOW + votes.size()
                            + ChatColor.DARK_GRAY + "/" + ChatColor.YELLOW + getEligibleVoterCount()
            );
        }, 0L, 20L);
    }

    private void stopHostActionBarTask() {
        if (hostActionBarTask != null) {
            hostActionBarTask.cancel();
            hostActionBarTask = null;
        }
    }

    private void startFrozenActionBarTask() {
        stopFrozenActionBarTask();
        frozenActionBarTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (WWPlayer wwPlayer : plugin.getPlayerManager().getAllPlayers()) {
                if (!wwPlayer.isFrozen()) continue;
                Player p = Bukkit.getPlayer(wwPlayer.getUuid());
                if (p != null) {
                    MessageUtils.sendActionBar(p, ChatColor.AQUA + "" + ChatColor.BOLD + "❄ BEVROREN ❄");
                }
            }
        }, 0L, 15L);
    }

    private void stopFrozenActionBarTask() {
        if (frozenActionBarTask != null) {
            frozenActionBarTask.cancel();
            frozenActionBarTask = null;
        }
    }

    public List<String> getStatusLines(boolean showRoles) {
        List<String> lines = new ArrayList<>();
        lines.add(MessageUtils.BORDER);
        lines.add(ChatColor.GOLD + "" + ChatColor.BOLD + "         🎮 WEERWOLVEN STATUS");
        lines.add(MessageUtils.BORDER);

        String stateLabel = switch (state) {
            case DAY -> ChatColor.GREEN + "☀ DAG " + roundNumber;
            case NIGHT -> ChatColor.DARK_PURPLE + "🌙 NACHT (Ronde " + roundNumber + ")";
            case VOTING -> ChatColor.YELLOW + "🗳 STEMMEN (Ronde " + roundNumber + ")";
            default -> ChatColor.GRAY + "LOBBY";
        };
        lines.add(ChatColor.GRAY + "Fase: " + stateLabel);

        if (state == GameState.VOTING || state == GameState.DAY) {
            lines.add(ChatColor.GRAY + "Stemmen: " + ChatColor.YELLOW + votes.size() + "/" + getEligibleVoterCount());
        }
        lines.add(MessageUtils.BORDER);

        List<WWPlayer> alive = plugin.getPlayerManager().getAlivePlayers();
        List<WWPlayer> dead = plugin.getPlayerManager().getDeadPlayers();

        lines.add(ChatColor.GREEN + "" + ChatColor.BOLD + "✅ LEVEND (" + alive.size() + "):");
        if (alive.isEmpty()) {
            lines.add(ChatColor.GRAY + "  Niemand");
        } else {
            for (WWPlayer p : alive) {
                String role = showRoles ? ChatColor.GRAY + " — " + ChatColor.YELLOW + p.getRole() : "";
                String hostTag = p.getUuid().equals(hostUUID) ? ChatColor.GOLD + " [HOST]" : "";
                lines.add(ChatColor.GREEN + "  • " + ChatColor.WHITE + "[" + p.getColor() + "] " + p.getName() + hostTag + role);
            }
        }

        if (!dead.isEmpty()) {
            lines.add(MessageUtils.BORDER);
            lines.add(ChatColor.RED + "" + ChatColor.BOLD + "💀 DOOD (" + dead.size() + "):");
            for (WWPlayer p : dead) {
                String role = showRoles ? ChatColor.GRAY + " — " + ChatColor.YELLOW + p.getRole() : "";
                lines.add(ChatColor.DARK_RED + "  • " + ChatColor.GRAY + "[" + p.getColor() + "] " + p.getName() + role);
            }
        }

        lines.add(MessageUtils.BORDER);
        return lines;
    }

    public void notifyHost(String message) {
        if (hostUUID == null) return;
        Player host = Bukkit.getPlayer(hostUUID);
        if (host != null) {
            host.sendMessage(ChatColor.DARK_GRAY + "[HOST] " + ChatColor.RESET + message);
        }
    }

    private void broadcast(String message) {
        Bukkit.broadcastMessage(message);
    }

    private void broadcastBordered(String title, String subtitle) {
        Bukkit.broadcastMessage(MessageUtils.BORDER);
        Bukkit.broadcastMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "  " + title);
        Bukkit.broadcastMessage(ChatColor.YELLOW + "  " + subtitle);
        Bukkit.broadcastMessage(MessageUtils.BORDER);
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

    public int getRoundNumber() {
        return roundNumber;
    }

    public Map<UUID, UUID> getVotes() {
        return Collections.unmodifiableMap(votes);
    }
}
