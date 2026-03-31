package nl.phoenixdev.wWCore;

import nl.phoenixdev.wWCore.model.GameState;
import nl.phoenixdev.wWCore.model.Role;
import nl.phoenixdev.wWCore.model.WWPlayer;
import nl.phoenixdev.wWCore.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.*;

public class RoleManager {

    private final WWCore plugin;

    private boolean witchHealAvailable = true;
    private boolean witchKillAvailable = true;
    private boolean witchHealedThisNight = false;
    private UUID witchKillTarget = null;
    private UUID bodyguardTarget = null;
    private UUID bodyguardLastTarget = null;
    private boolean amorUsed = false;
    private final Map<UUID, UUID> werewolfVotes = new HashMap<>();
    private UUID hunterPending = null;

    public RoleManager(WWCore plugin) {
        this.plugin = plugin;
    }

    public void reset() {
        witchHealAvailable = true;
        witchKillAvailable = true;
        witchHealedThisNight = false;
        witchKillTarget = null;
        bodyguardTarget = null;
        bodyguardLastTarget = null;
        amorUsed = false;
        werewolfVotes.clear();
        hunterPending = null;
    }

    public void resetNightActions() {
        witchHealedThisNight = false;
        witchKillTarget = null;
        bodyguardLastTarget = bodyguardTarget;
        bodyguardTarget = null;
        werewolfVotes.clear();
    }

    public void distributeRoles(List<WWPlayer> players) {
        int n = players.size();
        List<Role> roles = new ArrayList<>();

        if (n >= 10) {
            roles.add(Role.WEERWOLF);
            roles.add(Role.WEERWOLF);
            roles.add(Role.WEERWOLF);
        } else if (n >= 6) {
            roles.add(Role.WEERWOLF);
            roles.add(Role.WEERWOLF);
        } else {
            roles.add(Role.WEERWOLF);
        }

        if (n >= 4) roles.add(Role.ZIENER);
        if (n >= 5) roles.add(Role.HEKS);
        if (n >= 7) roles.add(Role.JAGER);
        if (n >= 8) roles.add(Role.AMOR);
        if (n >= 9) roles.add(Role.BESCHERMENGEL);
        if (n >= 10) roles.add(Role.BURGEMEESTER);

        while (roles.size() < n) roles.add(Role.DORPELING);

        Collections.shuffle(roles);

        for (int i = 0; i < players.size(); i++) {
            players.get(i).setRole(roles.get(i).getId());
        }
    }

    public void notifyPlayersOfRoles() {
        List<WWPlayer> wolves = new ArrayList<>();
        for (WWPlayer p : plugin.getPlayerManager().getAllPlayers()) {
            Role role = Role.fromId(p.getRole());
            if (role == Role.WEERWOLF) wolves.add(p);
        }

        for (WWPlayer wwPlayer : plugin.getPlayerManager().getAllPlayers()) {
            Player player = Bukkit.getPlayer(wwPlayer.getUuid());
            if (player == null) continue;
            Role role = Role.fromId(wwPlayer.getRole());
            if (role == null) continue;

            sendRoleReveal(player, role);

            if (role == Role.WEERWOLF && wolves.size() > 1) {
                StringBuilder others = new StringBuilder();
                for (WWPlayer wolf : wolves) {
                    if (!wolf.getUuid().equals(wwPlayer.getUuid())) {
                        if (others.length() > 0) others.append(", ");
                        others.append(wolf.getName());
                    }
                }
                player.sendMessage(ChatColor.DARK_RED + "🐺 Jouw medewolven: " + ChatColor.RED + others);
            }

            plugin.getGameManager().notifyHost(
                    role.getEmoji() + " " + ChatColor.WHITE + wwPlayer.getName()
                    + ChatColor.GRAY + " → " + ChatColor.YELLOW + role.getDisplayName()
                    + (wwPlayer.isCoupled() ? ChatColor.LIGHT_PURPLE + " [gekoppeld]" : "")
            );
        }
    }

    private void sendRoleReveal(Player player, Role role) {
        player.sendMessage(MessageUtils.BORDER);
        player.sendMessage(ChatColor.BOLD + "    " + role.getEmoji() + " JOUW ROL: "
                + ChatColor.YELLOW + ChatColor.BOLD + role.getDisplayName().toUpperCase());
        player.sendMessage(MessageUtils.BORDER);
        for (String line : role.getDescription().split("\n")) {
            player.sendMessage(ChatColor.GRAY + ChatColor.translateAlternateColorCodes('§', line));
        }
        player.sendMessage(MessageUtils.BORDER);
        MessageUtils.sendSound(player, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
        MessageUtils.sendTitle(player,
                role.getEmoji() + " " + ChatColor.YELLOW + role.getDisplayName(),
                ChatColor.GRAY + "Bekijk je instructies in de chat",
                10, 60, 20
        );
    }

    public void sendNightInstructions() {
        for (WWPlayer wwPlayer : plugin.getPlayerManager().getAlivePlayers()) {
            Player player = Bukkit.getPlayer(wwPlayer.getUuid());
            if (player == null) continue;
            Role role = Role.fromId(wwPlayer.getRole());
            if (role == null) continue;

            switch (role) {
                case WEERWOLF -> {
                    player.sendMessage(ChatColor.DARK_RED + "🐺 De nacht begint! Overleg met /wwchat en stem met /ww <speler>.");
                    listWolves(player, wwPlayer);
                }
                case ZIENER -> player.sendMessage(ChatColor.LIGHT_PURPLE + "👁 Gebruik /ziener <speler> om iemands rol te bekijken.");
                case HEKS -> {
                    player.sendMessage(ChatColor.GREEN + "🧙 De nacht valt. Jouw drankjes:");
                    player.sendMessage(ChatColor.GREEN + "  Genezingsdrankje: " + (witchHealAvailable ? ChatColor.GREEN + "✔ beschikbaar (/heks redden)" : ChatColor.RED + "✘ gebruikt"));
                    player.sendMessage(ChatColor.GREEN + "  Gifdrankje: " + (witchKillAvailable ? ChatColor.GREEN + "✔ beschikbaar (/heks vergiftigen <speler>)" : ChatColor.RED + "✘ gebruikt"));
                }
                case BESCHERMENGEL -> {
                    String lastProtected = bodyguardLastTarget != null
                            ? plugin.getPlayerManager().getPlayer(bodyguardLastTarget) != null
                                ? plugin.getPlayerManager().getPlayer(bodyguardLastTarget).getName()
                                : "niemand"
                            : "niemand";
                    player.sendMessage(ChatColor.AQUA + "🛡 Gebruik /bescherm <speler> om iemand te beschermen.");
                    if (bodyguardLastTarget != null) {
                        player.sendMessage(ChatColor.AQUA + "  Je kunt " + ChatColor.RED + lastProtected + ChatColor.AQUA + " niet opnieuw beschermen.");
                    }
                }
                case AMOR -> {
                    if (!amorUsed) {
                        player.sendMessage(ChatColor.LIGHT_PURPLE + "💘 Gebruik /amor <speler1> <speler2> om twee mensen te koppelen!");
                    }
                }
                default -> {}
            }
        }
    }

    private void listWolves(Player player, WWPlayer self) {
        List<String> wolfNames = new ArrayList<>();
        for (WWPlayer p : plugin.getPlayerManager().getAlivePlayers()) {
            if (p.getRole() != null && p.getRole().equalsIgnoreCase("weerwolf") && !p.getUuid().equals(self.getUuid())) {
                wolfNames.add(p.getName());
            }
        }
        if (!wolfNames.isEmpty()) {
            player.sendMessage(ChatColor.RED + "🐺 Medewolven: " + String.join(", ", wolfNames));
        }
    }

    public boolean castWerewolfVote(Player voter, String targetName) {
        WWPlayer voterWW = plugin.getPlayerManager().getPlayer(voter.getUniqueId());
        if (voterWW == null || !voterWW.isAlive()) {
            voter.sendMessage(ChatColor.RED + "Je zit niet (meer) in het spel.");
            return false;
        }
        if (!voterWW.getRole().equalsIgnoreCase("weerwolf")) {
            voter.sendMessage(ChatColor.RED + "Alleen weerwolven kunnen dit commando gebruiken.");
            return false;
        }
        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            voter.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts stemmen.");
            return false;
        }
        WWPlayer target = plugin.getPlayerManager().getPlayerByName(targetName);
        if (target == null || !target.isAlive()) {
            voter.sendMessage(ChatColor.RED + "Die speler bestaat niet of is al dood.");
            return false;
        }
        if (target.getRole() != null && target.getRole().equalsIgnoreCase("weerwolf")) {
            voter.sendMessage(ChatColor.RED + "Je kunt niet op een medeweerwolf stemmen.");
            return false;
        }

        werewolfVotes.put(voter.getUniqueId(), target.getUuid());
        voter.sendMessage(ChatColor.DARK_RED + "✔ Je hebt gestemd op " + target.getName() + ".");

        notifyWolves(ChatColor.DARK_GRAY + "[🐺] " + ChatColor.RED + voter.getName()
                + ChatColor.GRAY + " heeft gestemd op " + ChatColor.WHITE + target.getName(), voter.getUniqueId());

        plugin.getGameManager().notifyHost(
                ChatColor.DARK_RED + "🐺 Weerwolfstemmen: " + ChatColor.WHITE + voter.getName()
                + ChatColor.GRAY + " → " + ChatColor.YELLOW + target.getName()
                + ChatColor.GRAY + " (" + getWerewolfVoteSummary() + ")"
        );
        return true;
    }

    public boolean setSeerCheck(Player seer, String targetName) {
        WWPlayer seerWW = plugin.getPlayerManager().getPlayer(seer.getUniqueId());
        if (seerWW == null || !seerWW.isAlive() || !seerWW.getRole().equalsIgnoreCase("ziener")) {
            seer.sendMessage(ChatColor.RED + "Alleen de ziener kan dit commando gebruiken.");
            return false;
        }
        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            seer.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts de ziener gebruiken.");
            return false;
        }
        WWPlayer target = plugin.getPlayerManager().getPlayerByName(targetName);
        if (target == null || !target.isAlive()) {
            seer.sendMessage(ChatColor.RED + "Die speler bestaat niet of is al dood.");
            return false;
        }
        if (target.getUuid().equals(seer.getUniqueId())) {
            seer.sendMessage(ChatColor.RED + "Je kunt jezelf niet bekijken.");
            return false;
        }

        Role role = Role.fromId(target.getRole());
        String roleDisplay = role != null ? role.getEmoji() + " " + role.getDisplayName() : target.getRole();
        boolean isWolf = role == Role.WEERWOLF;

        seer.sendMessage(MessageUtils.BORDER);
        seer.sendMessage(ChatColor.LIGHT_PURPLE + "👁 Zienerresultaat voor " + ChatColor.WHITE + target.getName() + ChatColor.LIGHT_PURPLE + ":");
        seer.sendMessage((isWolf ? ChatColor.RED : ChatColor.GREEN) + "  → " + roleDisplay);
        seer.sendMessage(MessageUtils.BORDER);
        MessageUtils.sendSound(seer, Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, isWolf ? 0.5f : 1.5f);

        plugin.getGameManager().notifyHost(
                ChatColor.LIGHT_PURPLE + "👁 Ziener bekijkt " + ChatColor.WHITE + target.getName()
                + ChatColor.GRAY + " → " + (isWolf ? ChatColor.RED : ChatColor.GREEN) + roleDisplay
        );
        return true;
    }

    public boolean witchHeal(Player witch) {
        WWPlayer witchWW = plugin.getPlayerManager().getPlayer(witch.getUniqueId());
        if (witchWW == null || !witchWW.isAlive() || !witchWW.getRole().equalsIgnoreCase("heks")) {
            witch.sendMessage(ChatColor.RED + "Alleen de heks kan dit commando gebruiken.");
            return false;
        }
        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            witch.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts drankjes gebruiken.");
            return false;
        }
        if (!witchHealAvailable) {
            witch.sendMessage(ChatColor.RED + "Je genezingsdrankje is al op.");
            return false;
        }
        if (witchHealedThisNight) {
            witch.sendMessage(ChatColor.RED + "Je hebt al genezen vanavond.");
            return false;
        }

        witchHealAvailable = false;
        witchHealedThisNight = true;
        witch.sendMessage(ChatColor.GREEN + "✔ Je hebt het genezingsdrankje gebruikt. Het slachtoffer van vanavond wordt gered.");
        plugin.getGameManager().notifyHost(ChatColor.GREEN + "🧙 Heks gebruikt genezingsdrankje.");
        return true;
    }

    public boolean witchKill(Player witch, String targetName) {
        WWPlayer witchWW = plugin.getPlayerManager().getPlayer(witch.getUniqueId());
        if (witchWW == null || !witchWW.isAlive() || !witchWW.getRole().equalsIgnoreCase("heks")) {
            witch.sendMessage(ChatColor.RED + "Alleen de heks kan dit commando gebruiken.");
            return false;
        }
        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            witch.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts drankjes gebruiken.");
            return false;
        }
        if (!witchKillAvailable) {
            witch.sendMessage(ChatColor.RED + "Je gifdrankje is al op.");
            return false;
        }

        WWPlayer target = plugin.getPlayerManager().getPlayerByName(targetName);
        if (target == null || !target.isAlive()) {
            witch.sendMessage(ChatColor.RED + "Die speler bestaat niet of is al dood.");
            return false;
        }

        witchKillAvailable = false;
        witchKillTarget = target.getUuid();
        witch.sendMessage(ChatColor.DARK_GREEN + "✔ Je hebt het gifdrankje gebruikt op " + target.getName() + ".");
        plugin.getGameManager().notifyHost(ChatColor.DARK_GREEN + "🧙 Heks vergiftigt " + ChatColor.WHITE + target.getName());
        return true;
    }

    public boolean setBodyguardProtect(Player guard, String targetName) {
        WWPlayer guardWW = plugin.getPlayerManager().getPlayer(guard.getUniqueId());
        if (guardWW == null || !guardWW.isAlive() || !guardWW.getRole().equalsIgnoreCase("beschermengel")) {
            guard.sendMessage(ChatColor.RED + "Alleen de beschermengel kan dit commando gebruiken.");
            return false;
        }
        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            guard.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts beschermen.");
            return false;
        }

        WWPlayer target = plugin.getPlayerManager().getPlayerByName(targetName);
        if (target == null || !target.isAlive()) {
            guard.sendMessage(ChatColor.RED + "Die speler bestaat niet of is al dood.");
            return false;
        }
        if (target.getUuid().equals(bodyguardLastTarget)) {
            guard.sendMessage(ChatColor.RED + "Je kunt niet twee nachten achter elkaar dezelfde speler beschermen.");
            return false;
        }

        bodyguardTarget = target.getUuid();
        guard.sendMessage(ChatColor.AQUA + "✔ Je beschermt " + target.getName() + " vannacht.");
        plugin.getGameManager().notifyHost(ChatColor.AQUA + "🛡 Beschermengel beschermt " + ChatColor.WHITE + target.getName());
        return true;
    }

    public boolean setAmor(Player amor, String name1, String name2) {
        WWPlayer amorWW = plugin.getPlayerManager().getPlayer(amor.getUniqueId());
        if (amorWW == null || !amorWW.isAlive() || !amorWW.getRole().equalsIgnoreCase("amor")) {
            amor.sendMessage(ChatColor.RED + "Alleen Amor kan dit commando gebruiken.");
            return false;
        }
        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            amor.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts koppelen.");
            return false;
        }
        if (amorUsed) {
            amor.sendMessage(ChatColor.RED + "Je hebt al een koppel gemaakt. Amor werkt maar één keer!");
            return false;
        }

        WWPlayer p1 = plugin.getPlayerManager().getPlayerByName(name1);
        WWPlayer p2 = plugin.getPlayerManager().getPlayerByName(name2);
        if (p1 == null || p2 == null) {
            amor.sendMessage(ChatColor.RED + "Eén of beide spelers bestaan niet in het spel.");
            return false;
        }
        if (p1.getUuid().equals(p2.getUuid())) {
            amor.sendMessage(ChatColor.RED + "Je kunt iemand niet met zichzelf koppelen.");
            return false;
        }

        p1.setCoupledWith(p2.getUuid());
        p2.setCoupledWith(p1.getUuid());
        amorUsed = true;

        Player bp1 = Bukkit.getPlayer(p1.getUuid());
        Player bp2 = Bukkit.getPlayer(p2.getUuid());
        if (bp1 != null) {
            bp1.sendMessage(ChatColor.LIGHT_PURPLE + "💘 Amor heeft jou gekoppeld met " + ChatColor.WHITE + p2.getName() + ChatColor.LIGHT_PURPLE + ". Als zij sterft, sterf jij ook.");
            MessageUtils.sendSound(bp1, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.8f);
        }
        if (bp2 != null) {
            bp2.sendMessage(ChatColor.LIGHT_PURPLE + "💘 Amor heeft jou gekoppeld met " + ChatColor.WHITE + p1.getName() + ChatColor.LIGHT_PURPLE + ". Als hij/zij sterft, sterf jij ook.");
            MessageUtils.sendSound(bp2, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.8f);
        }
        amor.sendMessage(ChatColor.LIGHT_PURPLE + "✔ Je hebt " + p1.getName() + " en " + p2.getName() + " voor altijd gekoppeld!");
        plugin.getGameManager().notifyHost(ChatColor.LIGHT_PURPLE + "💘 Amor koppelt " + ChatColor.WHITE + p1.getName() + ChatColor.GRAY + " + " + ChatColor.WHITE + p2.getName());
        return true;
    }

    public boolean triggerHunterShot(Player hunter, String targetName) {
        if (hunterPending == null || !hunterPending.equals(hunter.getUniqueId())) {
            hunter.sendMessage(ChatColor.RED + "Je kunt dit commando nu niet gebruiken.");
            return false;
        }

        WWPlayer target = plugin.getPlayerManager().getPlayerByName(targetName);
        if (target == null || !target.isAlive()) {
            hunter.sendMessage(ChatColor.RED + "Die speler bestaat niet of is al dood.");
            return false;
        }

        hunterPending = null;
        Bukkit.broadcastMessage(MessageUtils.BORDER);
        Bukkit.broadcastMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "  🏹 " + hunter.getName()
                + ChatColor.YELLOW + " schiet " + ChatColor.WHITE + target.getName()
                + ChatColor.YELLOW + " neer met zijn laatste kracht!");
        Bukkit.broadcastMessage(MessageUtils.BORDER);
        MessageUtils.broadcastSound(Sound.ENTITY_ARROW_HIT_PLAYER, 1.0f, 0.8f);

        plugin.getGameManager().eliminatePlayer(target);
        plugin.getGameManager().notifyHost(ChatColor.GOLD + "🏹 Jager schiet " + ChatColor.WHITE + target.getName());
        return true;
    }

    public void setPendingHunter(UUID hunterUUID) {
        this.hunterPending = hunterUUID;
    }

    public UUID getHunterPending() {
        return hunterPending;
    }

    public void resolveNightActions() {
        UUID werewolfVictim = resolveWerewolfVotes();

        plugin.getGameManager().notifyHost(ChatColor.GOLD + "" + ChatColor.BOLD + "=== NACHT RESOLUTIE ===");

        if (werewolfVictim != null) {
            boolean protected_ = werewolfVictim.equals(bodyguardTarget);
            boolean healed = witchHealedThisNight;

            if (protected_) {
                plugin.getGameManager().notifyHost(ChatColor.AQUA + "🛡 " + getName(werewolfVictim) + " werd beschermd door de beschermengel!");
            } else if (healed) {
                plugin.getGameManager().notifyHost(ChatColor.GREEN + "🧙 " + getName(werewolfVictim) + " werd gered door de heks!");
                notifyWolvesAll(ChatColor.DARK_RED + "🐺 Jullie slachtoffer werd vannacht gered...");
            } else {
                WWPlayer victim = plugin.getPlayerManager().getPlayer(werewolfVictim);
                if (victim != null) {
                    plugin.getGameManager().notifyHost(ChatColor.RED + "🐺 Weerwolfslachtoffer: " + ChatColor.WHITE + victim.getName());
                    plugin.getGameManager().eliminatePlayer(victim);
                }
            }
        } else {
            plugin.getGameManager().notifyHost(ChatColor.GRAY + "🐺 Weerwolven konden geen slachtoffer kiezen (gelijkspel of geen stem).");
        }

        if (witchKillTarget != null) {
            WWPlayer poisoned = plugin.getPlayerManager().getPlayer(witchKillTarget);
            if (poisoned != null && poisoned.isAlive()) {
                plugin.getGameManager().notifyHost(ChatColor.DARK_GREEN + "🧙 Heks gifslachtoffer: " + ChatColor.WHITE + poisoned.getName());
                plugin.getGameManager().eliminatePlayer(poisoned);
            }
        }

        resetNightActions();
    }

    private UUID resolveWerewolfVotes() {
        if (werewolfVotes.isEmpty()) return null;

        Map<UUID, Integer> counts = new HashMap<>();
        for (UUID target : werewolfVotes.values()) {
            counts.merge(target, 1, Integer::sum);
        }

        UUID mostVoted = null;
        int max = 0;
        boolean tie = false;

        for (Map.Entry<UUID, Integer> e : counts.entrySet()) {
            if (e.getValue() > max) {
                max = e.getValue();
                mostVoted = e.getKey();
                tie = false;
            } else if (e.getValue() == max) {
                tie = true;
            }
        }

        return tie ? null : mostVoted;
    }

    private String getName(UUID uuid) {
        WWPlayer p = plugin.getPlayerManager().getPlayer(uuid);
        return p != null ? p.getName() : "Onbekend";
    }

    private String getWerewolfVoteSummary() {
        Map<String, Integer> summary = new LinkedHashMap<>();
        for (UUID voted : werewolfVotes.values()) {
            WWPlayer p = plugin.getPlayerManager().getPlayer(voted);
            if (p != null) summary.merge(p.getName(), 1, Integer::sum);
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : summary.entrySet()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(e.getKey()).append(":").append(e.getValue());
        }
        return sb.toString();
    }

    private void notifyWolves(String message, UUID excludeUUID) {
        for (WWPlayer p : plugin.getPlayerManager().getAlivePlayers()) {
            if (p.getRole() == null || !p.getRole().equalsIgnoreCase("weerwolf")) continue;
            if (p.getUuid().equals(excludeUUID)) continue;
            Player bp = Bukkit.getPlayer(p.getUuid());
            if (bp != null) bp.sendMessage(message);
        }
    }

    private void notifyWolvesAll(String message) {
        for (WWPlayer p : plugin.getPlayerManager().getAllPlayers()) {
            if (p.getRole() == null || !p.getRole().equalsIgnoreCase("weerwolf")) continue;
            Player bp = Bukkit.getPlayer(p.getUuid());
            if (bp != null) bp.sendMessage(message);
        }
    }

    public boolean isWitchHealAvailable() {
        return witchHealAvailable;
    }

    public boolean isWitchKillAvailable() {
        return witchKillAvailable;
    }

    public boolean isAmorUsed() {
        return amorUsed;
    }

    public Map<UUID, UUID> getWerewolfVotes() {
        return Collections.unmodifiableMap(werewolfVotes);
    }
}
