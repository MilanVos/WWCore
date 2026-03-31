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
    private int bodyguardUsesLeft = 3;
    private boolean cupidoUsed = false;
    private final Map<UUID, UUID> werewolfVotes = new HashMap<>();
    private UUID hunterPending = null;
    private UUID hunterPreRegistered = null;
    private UUID alphaExtraTarget = null;
    private UUID besmetteTarget = null;
    private boolean besmetteUsed = false;
    private List<Role> diefCenterCards = new ArrayList<>();
    private boolean diefUsed = false;
    private UUID zondebokUUID = null;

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
        bodyguardUsesLeft = 3;
        cupidoUsed = false;
        werewolfVotes.clear();
        hunterPending = null;
        hunterPreRegistered = null;
        alphaExtraTarget = null;
        besmetteTarget = null;
        besmetteUsed = false;
        diefCenterCards.clear();
        diefUsed = false;
        zondebokUUID = null;
    }

    public void resetNightActions() {
        witchHealedThisNight = false;
        witchKillTarget = null;
        bodyguardLastTarget = bodyguardTarget;
        bodyguardTarget = null;
        werewolfVotes.clear();
        alphaExtraTarget = null;
    }

    public void distributeRoles(List<WWPlayer> players) {
        int n = players.size();
        List<Role> pool = new ArrayList<>();

        if (n >= 12) {
            pool.add(Role.WEERWOLF);
            pool.add(Role.WEERWOLF);
            pool.add(Role.ALPHA);
            pool.add(Role.BESMETTELIJKE_WEERWOLF);
        } else if (n >= 10) {
            pool.add(Role.WEERWOLF);
            pool.add(Role.WEERWOLF);
            pool.add(Role.ALPHA);
        } else if (n >= 6) {
            pool.add(Role.WEERWOLF);
            pool.add(Role.WEERWOLF);
        } else {
            pool.add(Role.WEERWOLF);
        }

        if (n >= 4) pool.add(Role.ZIENER);
        if (n >= 5) pool.add(Role.HEKS);
        if (n >= 6) pool.add(Role.ONSCHULDIG_MEISJE);
        if (n >= 7) pool.add(Role.DORPSOUDSTE);
        if (n >= 7) pool.add(Role.JAGER);
        if (n >= 8) pool.add(Role.CUPIDO);
        if (n >= 8) pool.add(Role.DIEF);
        if (n >= 9) pool.add(Role.ZONDEBOK);
        if (n >= 9) pool.add(Role.BESCHERMENGEL);
        if (n >= 10) pool.add(Role.BURGEMEESTER);

        while (pool.size() < n + 2) pool.add(Role.BURGER);

        Collections.shuffle(pool);

        List<Role> centerCards = new ArrayList<>();
        boolean hasDief = false;
        for (Role r : pool) {
            if (r == Role.DIEF) { hasDief = true; break; }
        }

        if (hasDief) {
            List<Role> shuffled = new ArrayList<>(pool);
            Collections.shuffle(shuffled);
            List<Role> assigned = new ArrayList<>();
            for (Role r : shuffled) {
                if (assigned.size() < n) {
                    assigned.add(r);
                } else {
                    centerCards.add(r);
                }
            }
            diefCenterCards = centerCards.size() >= 2
                    ? centerCards.subList(0, 2)
                    : centerCards;
            for (int i = 0; i < players.size(); i++) {
                players.get(i).setRole(assigned.get(i).getId());
            }
        } else {
            for (int i = 0; i < players.size(); i++) {
                players.get(i).setRole(pool.get(i).getId());
            }
        }

        zondebokUUID = null;
        for (WWPlayer p : players) {
            if ("zondebok".equalsIgnoreCase(p.getRole())) {
                zondebokUUID = p.getUuid();
                break;
            }
        }
    }

    public void notifyPlayersOfRoles() {
        List<WWPlayer> wolves = new ArrayList<>();
        for (WWPlayer p : plugin.getPlayerManager().getAllPlayers()) {
            Role role = Role.fromId(p.getRole());
            if (role != null && role.isWolfTeam()) wolves.add(p);
        }

        for (WWPlayer wwPlayer : plugin.getPlayerManager().getAllPlayers()) {
            Player player = Bukkit.getPlayer(wwPlayer.getUuid());
            if (player == null) continue;
            Role role = Role.fromId(wwPlayer.getRole());
            if (role == null) continue;

            sendRoleReveal(player, role);

            if (role.isWolfTeam() && wolves.size() > 1) {
                StringBuilder others = new StringBuilder();
                for (WWPlayer wolf : wolves) {
                    if (!wolf.getUuid().equals(wwPlayer.getUuid())) {
                        if (others.length() > 0) others.append(", ");
                        others.append(wolf.getName()).append(" (").append(Role.fromId(wolf.getRole()) != null
                                ? Role.fromId(wolf.getRole()).getDisplayName() : wolf.getRole()).append(")");
                    }
                }
                player.sendMessage(ChatColor.DARK_RED + "\uD83D\uDC3A Jouw medewolven: " + ChatColor.RED + others);
            }

            plugin.getGameManager().notifyHost(
                    role.getEmoji() + " " + ChatColor.WHITE + wwPlayer.getName()
                    + ChatColor.GRAY + " \u2192 " + ChatColor.YELLOW + role.getDisplayName()
                    + (wwPlayer.isCoupled() ? ChatColor.LIGHT_PURPLE + " [gekoppeld]" : "")
            );
        }

        plugin.getPlayerManager().updateAllRoleSidebars();
    }

    private void sendRoleReveal(Player player, Role role) {
        player.sendMessage(MessageUtils.BORDER);
        player.sendMessage(ChatColor.BOLD + "    " + role.getEmoji() + " JOUW ROL: "
                + ChatColor.YELLOW + ChatColor.BOLD + role.getDisplayName().toUpperCase());
        player.sendMessage(MessageUtils.BORDER);
        for (String line : role.getDescription().split("\n")) {
            player.sendMessage(ChatColor.GRAY + ChatColor.translateAlternateColorCodes('\u00a7', line));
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
                    player.sendMessage(ChatColor.DARK_RED + "\uD83D\uDC3A De nacht begint! Overleg met /wwchat en stem met /ww <speler>.");
                    listWolves(player, wwPlayer);
                }
                case ALPHA -> {
                    player.sendMessage(ChatColor.DARK_RED + "\uD83D\uDC3A\u2605 Alpha Wolf! Stem met /ww <speler> en kies een extra slachtoffer met /alpha <speler>.");
                    listWolves(player, wwPlayer);
                }
                case BESMETTELIJKE_WEERWOLF -> {
                    player.sendMessage(ChatColor.DARK_RED + "\uD83E\uDDA0 Besmettelijke Wolf! Stem met /ww <speler> of bemet iemand met /besmetten <speler>.");
                    if (besmetteUsed) {
                        player.sendMessage(ChatColor.GRAY + "  Je besmetting is al gebruikt. Stem normaal met /ww.");
                    }
                    listWolves(player, wwPlayer);
                }
                case BURGER -> player.sendMessage(
                        ChatColor.GRAY + "\uD83C\uDFD8 Jij kunt vannacht niets doen. Wacht tot overdag om te stemmen met " + ChatColor.WHITE + "/vote" + ChatColor.GRAY + ".");
                case ZIENER -> player.sendMessage(
                        ChatColor.LIGHT_PURPLE + "\uD83D\uDC41 Gebruik " + ChatColor.WHITE + "/ziener <speler>" + ChatColor.LIGHT_PURPLE + " om iemands exacte rol te bekijken.");
                case HEKS -> {
                    player.sendMessage(ChatColor.GREEN + "\uD83E\uDDD9 De nacht valt. Jouw drankjes:");
                    player.sendMessage("  " + (witchHealAvailable
                            ? ChatColor.GREEN + "\u2714 Levensdrankje beschikbaar " + ChatColor.WHITE + "(/heks redden)" + ChatColor.GRAY + " \u2014 redt wie de wolven doden"
                            : ChatColor.RED + "\u2718 Levensdrankje al gebruikt"));
                    player.sendMessage("  " + (witchKillAvailable
                            ? ChatColor.GREEN + "\u2714 Gifdrankje beschikbaar " + ChatColor.WHITE + "(/heks vergiftigen <speler>)"
                            : ChatColor.RED + "\u2718 Gifdrankje al gebruikt"));
                    if (!witchHealAvailable && !witchKillAvailable)
                        player.sendMessage(ChatColor.GRAY + "  Je hebt geen drankjes meer. Slaap lekker.");
                }
                case JAGER -> {
                    player.sendMessage(ChatColor.GOLD + "\uD83C\uDFF9 Jij kunt vannacht niets doen. Jouw kracht activeert als je ge\u00eblimineerd wordt.");
                    if (hunterPreRegistered != null) {
                        WWPlayer pre = plugin.getPlayerManager().getPlayer(hunterPreRegistered);
                        if (pre != null) player.sendMessage(ChatColor.GOLD + "  Jouw geregistreerd doelwit: " + ChatColor.WHITE + pre.getName());
                    } else {
                        player.sendMessage(ChatColor.YELLOW + "  Tip: Gebruik nu al " + ChatColor.WHITE + "/jager <speler>" + ChatColor.YELLOW + " om je doelwit vast te leggen.");
                    }
                }
                case ONSCHULDIG_MEISJE -> player.sendMessage(
                        ChatColor.YELLOW + "\uD83D\uDC67 Je kunt gluren naar de wolven met " + ChatColor.WHITE + "/glur"
                        + ChatColor.YELLOW + ". Pas op: de wolven krijgen een melding!");
                case CUPIDO -> {
                    if (!cupidoUsed) {
                        player.sendMessage(ChatColor.LIGHT_PURPLE + "\uD83D\uDC98 Gebruik " + ChatColor.WHITE + "/cupido <speler>"
                                + ChatColor.LIGHT_PURPLE + " om jezelf voor altijd aan iemand te koppelen!");
                    } else {
                        player.sendMessage(ChatColor.LIGHT_PURPLE + "\uD83D\uDC98 Je hebt al een koppel gemaakt. Vannacht kun je niets doen.");
                        if (wwPlayer.getCoupledWith() != null) {
                            WWPlayer lover = plugin.getPlayerManager().getPlayer(wwPlayer.getCoupledWith());
                            if (lover != null) player.sendMessage(ChatColor.LIGHT_PURPLE + "  Je geliefde: " + ChatColor.WHITE + lover.getName());
                        }
                    }
                }
                case DIEF -> {
                    if (!diefUsed && !diefCenterCards.isEmpty()) {
                        player.sendMessage(ChatColor.GOLD + "\uD83D\uDCB0 Gebruik " + ChatColor.WHITE + "/dief"
                                + ChatColor.GOLD + " om de middenkaarten te bekijken en optioneel te wisselen.");
                    } else if (diefUsed) {
                        player.sendMessage(ChatColor.GRAY + "\uD83D\uDCB0 Je hebt al geruild. Jij bent nu je nieuwe rol.");
                    } else {
                        player.sendMessage(ChatColor.GRAY + "\uD83D\uDCB0 Dief: geen middenkaarten beschikbaar. Jij blijft Dief.");
                    }
                }
                case BESCHERMENGEL -> {
                    if (bodyguardUsesLeft <= 0) {
                        player.sendMessage(ChatColor.AQUA + "\uD83D\uDEE1 Je hebt al 3 keer beschermd. Je krachten zijn op.");
                    } else {
                        player.sendMessage(ChatColor.AQUA + "\uD83D\uDEE1 Gebruik " + ChatColor.WHITE + "/bescherm <speler>"
                                + ChatColor.AQUA + " om iemand te beschermen. Resterend: " + ChatColor.WHITE + bodyguardUsesLeft + "x");
                        if (bodyguardLastTarget != null) {
                            WWPlayer last = plugin.getPlayerManager().getPlayer(bodyguardLastTarget);
                            String lastName = last != null ? last.getName() : "onbekend";
                            player.sendMessage(ChatColor.RED + "  \u2718 Je kunt " + lastName + " niet opnieuw beschermen.");
                        }
                    }
                }
                case BURGEMEESTER -> player.sendMessage(
                        ChatColor.GOLD + "\uD83D\uDC51 Jij kunt vannacht niets doen. Jouw stem telt morgen dubbel bij " + ChatColor.WHITE + "/vote" + ChatColor.GOLD + ".");
                case ZONDEBOK -> player.sendMessage(
                        ChatColor.GRAY + "\uD83D\uDC10 Zondebok: Jij kunt vannacht niets doen. Wacht en hoop dat niemand gelijkspel gooit...");
                case DORPSOUDSTE -> {
                    String survivedMsg = wwPlayer.isDorpsoudsteSurvived()
                            ? ChatColor.RED + "  Je hebt al \u00e9\u00e9n aanval overleefd. De volgende is fataal!"
                            : ChatColor.GREEN + "  Je hebt nog je schild van \u00e9\u00e9n aanval!";
                    player.sendMessage(ChatColor.GRAY + "\uD83E\uDDD3 Dorpsoudste: Jij kunt vannacht niets doen.");
                    player.sendMessage(survivedMsg);
                }
            }
        }
    }

    private void listWolves(Player player, WWPlayer self) {
        List<String> wolfNames = new ArrayList<>();
        for (WWPlayer p : plugin.getPlayerManager().getAlivePlayers()) {
            Role r = Role.fromId(p.getRole());
            if (r != null && r.isWolfTeam() && !p.getUuid().equals(self.getUuid())) {
                wolfNames.add(p.getName() + " (" + r.getDisplayName() + ")");
            }
        }
        if (!wolfNames.isEmpty()) {
            player.sendMessage(ChatColor.RED + "\uD83D\uDC3A Medewolven: " + String.join(", ", wolfNames));
        }
    }

    public boolean castWerewolfVote(Player voter, String targetName) {
        WWPlayer voterWW = plugin.getPlayerManager().getPlayer(voter.getUniqueId());
        if (voterWW == null || !voterWW.isAlive()) {
            voter.sendMessage(ChatColor.RED + "Je zit niet (meer) in het spel.");
            return false;
        }
        Role voterRole = Role.fromId(voterWW.getRole());
        if (voterRole == null || !voterRole.isWolfTeam()) {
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
        Role targetRole = Role.fromId(target.getRole());
        if (targetRole != null && targetRole.isWolfTeam()) {
            voter.sendMessage(ChatColor.RED + "Je kunt niet op een medeweerwolf stemmen.");
            return false;
        }

        werewolfVotes.put(voter.getUniqueId(), target.getUuid());
        voter.sendMessage(ChatColor.DARK_RED + "\u2714 Je hebt gestemd op " + target.getName() + ".");

        notifyWolves(ChatColor.DARK_GRAY + "[\uD83D\uDC3A] " + ChatColor.RED + voter.getName()
                + ChatColor.GRAY + " heeft gestemd op " + ChatColor.WHITE + target.getName(), voter.getUniqueId());

        plugin.getGameManager().notifyHost(
                ChatColor.DARK_RED + "\uD83D\uDC3A Weerwolfstemmen: " + ChatColor.WHITE + voter.getName()
                + ChatColor.GRAY + " \u2192 " + ChatColor.YELLOW + target.getName()
                + ChatColor.GRAY + " (" + getWerewolfVoteSummary() + ")"
        );
        return true;
    }

    public boolean setAlphaTarget(Player alpha, String targetName) {
        WWPlayer alphaWW = plugin.getPlayerManager().getPlayer(alpha.getUniqueId());
        if (alphaWW == null || !alphaWW.isAlive() || !alphaWW.getRole().equalsIgnoreCase("alpha")) {
            alpha.sendMessage(ChatColor.RED + "Alleen de Alpha Wolf kan dit commando gebruiken.");
            return false;
        }
        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            alpha.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts een extra aanval doen.");
            return false;
        }

        WWPlayer target = plugin.getPlayerManager().getPlayerByName(targetName);
        if (target == null || !target.isAlive()) {
            alpha.sendMessage(ChatColor.RED + "Die speler bestaat niet of is al dood.");
            return false;
        }
        Role targetRole = Role.fromId(target.getRole());
        if (targetRole != null && targetRole.isWolfTeam()) {
            alpha.sendMessage(ChatColor.RED + "Je kunt geen medeweerwolf aanvallen.");
            return false;
        }

        alphaExtraTarget = target.getUuid();
        alpha.sendMessage(ChatColor.RED + "\u2605 Extra aanval geregistreerd op " + ChatColor.WHITE + target.getName() + ChatColor.RED + ".");
        notifyWolves(ChatColor.DARK_RED + "[\u2605 Alpha] Extra aanval op: " + ChatColor.WHITE + target.getName(), alpha.getUniqueId());
        plugin.getGameManager().notifyHost(ChatColor.RED + "\u2605 Alpha extra aanval: " + ChatColor.WHITE + target.getName());
        return true;
    }

    public boolean setBesmetting(Player wolf, String targetName) {
        WWPlayer wolfWW = plugin.getPlayerManager().getPlayer(wolf.getUniqueId());
        if (wolfWW == null || !wolfWW.isAlive() || !wolfWW.getRole().equalsIgnoreCase("besmettelijke_weerwolf")) {
            wolf.sendMessage(ChatColor.RED + "Alleen de Besmettelijke Wolf kan dit commando gebruiken.");
            return false;
        }
        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            wolf.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts besmetten.");
            return false;
        }
        if (besmetteUsed) {
            wolf.sendMessage(ChatColor.RED + "Je besmetting is al gebruikt. Je kunt nog normaal stemmen met /ww.");
            return false;
        }

        WWPlayer target = plugin.getPlayerManager().getPlayerByName(targetName);
        if (target == null || !target.isAlive()) {
            wolf.sendMessage(ChatColor.RED + "Die speler bestaat niet of is al dood.");
            return false;
        }
        Role targetRole = Role.fromId(target.getRole());
        if (targetRole != null && targetRole.isWolfTeam()) {
            wolf.sendMessage(ChatColor.RED + "Je kunt geen medeweerwolf besmetten.");
            return false;
        }

        besmetteTarget = target.getUuid();
        wolf.sendMessage(ChatColor.DARK_RED + "\uD83E\uDDA0 Je hebt " + target.getName() + " gemarkeerd voor besmetting. De infectie wordt vannacht verwerkt.");
        notifyWolves(ChatColor.DARK_RED + "[\uD83E\uDDA0 Besmetting] " + ChatColor.WHITE + target.getName() + ChatColor.DARK_RED + " wordt vannacht besmet!", wolf.getUniqueId());
        plugin.getGameManager().notifyHost(ChatColor.RED + "\uD83E\uDDA0 Besmettelijke Wolf besmet: " + ChatColor.WHITE + target.getName());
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
        boolean isWolf = role != null && role.isWolfTeam();

        seer.sendMessage(MessageUtils.BORDER);
        seer.sendMessage(ChatColor.LIGHT_PURPLE + "\uD83D\uDC41 Zienerresultaat voor " + ChatColor.WHITE + target.getName() + ChatColor.LIGHT_PURPLE + ":");
        seer.sendMessage((isWolf ? ChatColor.RED : ChatColor.GREEN) + "  \u2192 " + roleDisplay);
        seer.sendMessage(MessageUtils.BORDER);
        MessageUtils.sendSound(seer, Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, isWolf ? 0.5f : 1.5f);

        plugin.getGameManager().notifyHost(
                ChatColor.LIGHT_PURPLE + "\uD83D\uDC41 Ziener bekijkt " + ChatColor.WHITE + target.getName()
                + ChatColor.GRAY + " \u2192 " + (isWolf ? ChatColor.RED : ChatColor.GREEN) + roleDisplay
        );
        return true;
    }

    public boolean onschuldigMeisjeGlur(Player meisje) {
        WWPlayer meisjeWW = plugin.getPlayerManager().getPlayer(meisje.getUniqueId());
        if (meisjeWW == null || !meisjeWW.isAlive() || !meisjeWW.getRole().equalsIgnoreCase("onschuldig_meisje")) {
            meisje.sendMessage(ChatColor.RED + "Alleen het Onschuldig Meisje kan dit commando gebruiken.");
            return false;
        }
        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            meisje.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts gluren.");
            return false;
        }

        meisje.sendMessage(MessageUtils.BORDER);
        meisje.sendMessage(ChatColor.YELLOW + "\uD83D\uDC67 Je gluurde naar de wolven...");

        String summary = getWerewolfVoteSummary();
        if (summary.isEmpty()) {
            meisje.sendMessage(ChatColor.GRAY + "  De wolven hebben nog niet gestemd.");
        } else {
            meisje.sendMessage(ChatColor.GRAY + "  Huidige wolfsstemmen: " + ChatColor.WHITE + summary);
        }

        if (besmetteTarget != null) {
            WWPlayer bTarget = plugin.getPlayerManager().getPlayer(besmetteTarget);
            if (bTarget != null) {
                meisje.sendMessage(ChatColor.DARK_RED + "  \u26A0 Iemand wordt besmet! (maar je weet niet wie besmet...)");
            }
        }

        meisje.sendMessage(MessageUtils.BORDER);
        MessageUtils.sendSound(meisje, Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 0.8f);

        notifyWolvesAll(ChatColor.DARK_RED + "\uD83D\uDC41 \u26A0 Iemand gluurde naar jullie! Pas op \u2014 het Onschuldig Meisje loert misschien mee...");
        plugin.getGameManager().notifyHost(ChatColor.YELLOW + "\uD83D\uDC67 Onschuldig Meisje gluurde naar de wolven!");
        return true;
    }

    public boolean showDiefCards(Player dief) {
        WWPlayer diefWW = plugin.getPlayerManager().getPlayer(dief.getUniqueId());
        if (diefWW == null || !diefWW.isAlive() || !diefWW.getRole().equalsIgnoreCase("dief")) {
            dief.sendMessage(ChatColor.RED + "Alleen de Dief kan dit commando gebruiken.");
            return false;
        }
        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            dief.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts de middenkaarten bekijken.");
            return false;
        }
        if (diefCenterCards.isEmpty()) {
            dief.sendMessage(ChatColor.RED + "Er zijn geen middenkaarten beschikbaar.");
            return false;
        }

        dief.sendMessage(MessageUtils.BORDER);
        dief.sendMessage(ChatColor.GOLD + "\uD83D\uDCB0 Middenkaarten:");
        for (int i = 0; i < diefCenterCards.size(); i++) {
            Role r = diefCenterCards.get(i);
            dief.sendMessage(ChatColor.YELLOW + "  " + (i + 1) + ". " + r.getEmoji() + " " + r.getDisplayName() + " " + ChatColor.GRAY + "(/dief " + r.getId() + ")");
        }
        dief.sendMessage(ChatColor.GRAY + "Gebruik /dief <rol> om te wisselen, of doe niets om Dief te blijven.");
        dief.sendMessage(MessageUtils.BORDER);
        return true;
    }

    public boolean pickDiefRole(Player dief, String roleId) {
        WWPlayer diefWW = plugin.getPlayerManager().getPlayer(dief.getUniqueId());
        if (diefWW == null || !diefWW.isAlive() || !diefWW.getRole().equalsIgnoreCase("dief")) {
            dief.sendMessage(ChatColor.RED + "Alleen de Dief kan dit commando gebruiken.");
            return false;
        }
        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            dief.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts wisselen.");
            return false;
        }
        if (diefUsed) {
            dief.sendMessage(ChatColor.RED + "Je hebt al gewisseld.");
            return false;
        }

        Role chosen = null;
        for (Role r : diefCenterCards) {
            if (r.getId().equalsIgnoreCase(roleId)) { chosen = r; break; }
        }
        if (chosen == null) {
            dief.sendMessage(ChatColor.RED + "Die rol is niet beschikbaar als middenkaart. Gebruik /dief om de kaarten te bekijken.");
            return false;
        }

        diefWW.setRole(chosen.getId());
        diefUsed = true;

        dief.sendMessage(MessageUtils.BORDER);
        dief.sendMessage(ChatColor.GOLD + "\uD83D\uDCB0 Je hebt gewisseld naar: " + chosen.getEmoji() + " " + ChatColor.YELLOW + chosen.getDisplayName() + ChatColor.GOLD + "!");
        sendRoleReveal(dief, chosen);
        dief.sendMessage(MessageUtils.BORDER);

        plugin.getPlayerManager().updatePlayerRoleSidebar(diefWW);
        plugin.getGameManager().notifyHost(ChatColor.GOLD + "\uD83D\uDCB0 Dief pakt rol: " + ChatColor.WHITE + chosen.getDisplayName());

        if (chosen.isWolfTeam()) {
            List<WWPlayer> allWolves = new ArrayList<>();
            for (WWPlayer p : plugin.getPlayerManager().getAlivePlayers()) {
                Role r = Role.fromId(p.getRole());
                if (r != null && r.isWolfTeam()) allWolves.add(p);
            }
            for (WWPlayer wolf : allWolves) {
                if (wolf.getUuid().equals(dief.getUniqueId())) continue;
                Player bp = Bukkit.getPlayer(wolf.getUuid());
                if (bp != null) bp.sendMessage(ChatColor.DARK_RED + "\uD83E\uDDA0 Een nieuwe wolf is toegetreden: " + ChatColor.WHITE + diefWW.getName());
            }
            dief.sendMessage(ChatColor.DARK_RED + "\uD83D\uDC3A De andere wolven zijn ge\u00efnformeerd dat jij bij hen hoort.");
            listWolves(dief, diefWW);
        }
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
            witch.sendMessage(ChatColor.RED + "Je levensdrankje is al op.");
            return false;
        }
        if (witchHealedThisNight) {
            witch.sendMessage(ChatColor.RED + "Je hebt al genezen vanavond.");
            return false;
        }

        witchHealAvailable = false;
        witchHealedThisNight = true;
        witch.sendMessage(ChatColor.GREEN + "\u2714 Je hebt het levensdrankje gebruikt. Het slachtoffer van de weerwolven wordt vannacht gered.");
        plugin.getGameManager().notifyHost(ChatColor.GREEN + "\uD83E\uDDD9 Heks gebruikt levensdrankje.");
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
        witch.sendMessage(ChatColor.DARK_GREEN + "\u2714 Je hebt het gifdrankje gebruikt op " + target.getName() + ".");
        plugin.getGameManager().notifyHost(ChatColor.DARK_GREEN + "\uD83E\uDDD9 Heks vergiftigt " + ChatColor.WHITE + target.getName());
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
        if (bodyguardUsesLeft <= 0) {
            guard.sendMessage(ChatColor.RED + "Je hebt al 3 keer beschermd \u2014 je krachten zijn op.");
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
        bodyguardUsesLeft--;
        guard.sendMessage(ChatColor.AQUA + "\u2714 Je beschermt " + target.getName() + " vannacht. Resterend: " + bodyguardUsesLeft + "x");
        plugin.getGameManager().notifyHost(ChatColor.AQUA + "\uD83D\uDEE1 Beschermengel beschermt " + ChatColor.WHITE + target.getName()
                + ChatColor.GRAY + " (" + bodyguardUsesLeft + "x resterend)");
        return true;
    }

    public boolean setCupido(Player cupido, String targetName) {
        WWPlayer cupidoWW = plugin.getPlayerManager().getPlayer(cupido.getUniqueId());
        if (cupidoWW == null || !cupidoWW.isAlive() || !cupidoWW.getRole().equalsIgnoreCase("cupido")) {
            cupido.sendMessage(ChatColor.RED + "Alleen Cupido kan dit commando gebruiken.");
            return false;
        }
        if (plugin.getGameManager().getState() != GameState.NIGHT) {
            cupido.sendMessage(ChatColor.RED + "Je kunt alleen 's nachts koppelen.");
            return false;
        }
        if (cupidoUsed) {
            cupido.sendMessage(ChatColor.RED + "Je hebt al een koppel gemaakt. Cupido werkt maar \u00e9\u00e9n keer!");
            return false;
        }

        WWPlayer target = plugin.getPlayerManager().getPlayerByName(targetName);
        if (target == null || !target.isAlive()) {
            cupido.sendMessage(ChatColor.RED + "Die speler bestaat niet of is al dood.");
            return false;
        }
        if (target.getUuid().equals(cupido.getUniqueId())) {
            cupido.sendMessage(ChatColor.RED + "Je kunt jezelf niet koppelen.");
            return false;
        }

        cupidoWW.setCoupledWith(target.getUuid());
        target.setCoupledWith(cupido.getUniqueId());
        cupidoUsed = true;

        Player bTarget = Bukkit.getPlayer(target.getUuid());
        cupido.sendMessage(ChatColor.LIGHT_PURPLE + "\uD83D\uDC98 Jij en " + target.getName() + " zijn nu voor altijd gekoppeld!");
        cupido.sendMessage(ChatColor.LIGHT_PURPLE + "Als \u00e9\u00e9n van jullie sterft, sterft de ander ook.");
        if (bTarget != null) {
            bTarget.sendMessage(ChatColor.LIGHT_PURPLE + "\uD83D\uDC98 Cupido heeft jou gekoppeld met " + ChatColor.WHITE + cupidoWW.getName() + ChatColor.LIGHT_PURPLE + "!");
            bTarget.sendMessage(ChatColor.LIGHT_PURPLE + "Als \u00e9\u00e9n van jullie sterft, sterft de ander ook aan liefdesverdriet.");
            MessageUtils.sendSound(bTarget, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.8f);
        }
        MessageUtils.sendSound(cupido, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.8f);

        plugin.getGameManager().notifyHost(ChatColor.LIGHT_PURPLE + "\uD83D\uDC98 Cupido koppelt zichzelf ("
                + ChatColor.WHITE + cupidoWW.getName() + ChatColor.LIGHT_PURPLE + ") met "
                + ChatColor.WHITE + target.getName());

        plugin.getPlayerManager().updatePlayerRoleSidebar(cupidoWW);
        plugin.getPlayerManager().updatePlayerRoleSidebar(target);
        return true;
    }

    public boolean registerHunterTarget(Player hunter, String targetName) {
        WWPlayer hunterWW = plugin.getPlayerManager().getPlayer(hunter.getUniqueId());
        if (hunterWW == null || !hunterWW.getRole().equalsIgnoreCase("jager")) {
            hunter.sendMessage(ChatColor.RED + "Alleen de jager kan dit commando gebruiken.");
            return false;
        }
        if (!hunterWW.isAlive()) {
            if (hunterPending != null && hunterPending.equals(hunter.getUniqueId())) {
                return triggerHunterShot(hunter, targetName);
            }
            hunter.sendMessage(ChatColor.RED + "Je kunt dit nu niet gebruiken.");
            return false;
        }

        WWPlayer target = plugin.getPlayerManager().getPlayerByName(targetName);
        if (target == null) {
            hunter.sendMessage(ChatColor.RED + "Die speler bestaat niet.");
            return false;
        }

        hunterPreRegistered = target.getUuid();
        hunter.sendMessage(ChatColor.GOLD + "\uD83C\uDFF9 Doelwit geregistreerd: " + ChatColor.WHITE + target.getName()
                + ChatColor.GOLD + ". Je kunt dit op elk moment wijzigen.");
        plugin.getGameManager().notifyHost(ChatColor.GOLD + "\uD83C\uDFF9 Jager heeft doelwit geregistreerd: "
                + ChatColor.WHITE + target.getName());
        return true;
    }

    public boolean triggerHunterShot(Player hunter, String targetName) {
        if (hunterPending == null || !hunterPending.equals(hunter.getUniqueId())) {
            if (targetName != null) {
                hunter.sendMessage(ChatColor.RED + "Je kunt dit commando nu niet gebruiken.");
            }
            return false;
        }

        WWPlayer target = null;
        if (targetName != null) {
            target = plugin.getPlayerManager().getPlayerByName(targetName);
        } else if (hunterPreRegistered != null) {
            target = plugin.getPlayerManager().getPlayer(hunterPreRegistered);
        }

        if (target == null || !target.isAlive()) {
            if (hunterPreRegistered != null) {
                target = plugin.getPlayerManager().getPlayer(hunterPreRegistered);
            }
            if (target == null || !target.isAlive()) {
                hunter.sendMessage(ChatColor.GOLD + "\uD83C\uDFF9 Je schoot in de lucht. Jouw schot had geen effect.");
                hunterPending = null;
                return true;
            }
        }

        hunterPending = null;
        hunterPreRegistered = null;
        Bukkit.broadcastMessage(MessageUtils.BORDER);
        Bukkit.broadcastMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "  \uD83C\uDFF9 " + hunter.getName()
                + ChatColor.YELLOW + " schiet " + ChatColor.WHITE + target.getName()
                + ChatColor.YELLOW + " neer met zijn laatste kracht!");
        Bukkit.broadcastMessage(MessageUtils.BORDER);
        MessageUtils.broadcastSound(Sound.ENTITY_ARROW_HIT_PLAYER, 1.0f, 0.8f);

        plugin.getGameManager().eliminatePlayer(target);
        plugin.getGameManager().notifyHost(ChatColor.GOLD + "\uD83C\uDFF9 Jager schiet " + ChatColor.WHITE + target.getName());
        return true;
    }

    public void setPendingHunter(UUID hunterUUID) {
        this.hunterPending = hunterUUID;
        if (hunterPreRegistered != null) {
            WWPlayer pre = plugin.getPlayerManager().getPlayer(hunterPreRegistered);
            if (pre != null && pre.isAlive()) {
                Player hunterPlayer = Bukkit.getPlayer(hunterUUID);
                if (hunterPlayer != null) {
                    triggerHunterShot(hunterPlayer, null);
                }
            }
        }
    }

    public UUID getHunterPending() {
        return hunterPending;
    }

    public void resolveNightActions() {
        UUID werewolfVictim = resolveWerewolfVotes();

        plugin.getGameManager().notifyHost(ChatColor.GOLD + "" + ChatColor.BOLD + "=== NACHT RESOLUTIE ===");

        if (besmetteTarget != null && besmetteUsed == false) {
            UUID bTarget = besmetteTarget;
            besmetteTarget = null;
            besmetteUsed = true;
            WWPlayer infected = plugin.getPlayerManager().getPlayer(bTarget);
            if (infected != null && infected.isAlive()) {
                String oldRole = infected.getRole();
                infected.setRole("weerwolf");
                plugin.getPlayerManager().updatePlayerRoleSidebar(infected);

                Player infectedPlayer = Bukkit.getPlayer(infected.getUuid());
                if (infectedPlayer != null) {
                    infectedPlayer.sendMessage(MessageUtils.BORDER);
                    infectedPlayer.sendMessage(ChatColor.DARK_RED + "" + ChatColor.BOLD + "\uD83E\uDDA0 JE BENT BESMET!");
                    infectedPlayer.sendMessage(ChatColor.RED + "Je bent nu een Weerwolf! Overleg met /wwchat en stem met /ww <speler>.");
                    List<String> wolfNames = new ArrayList<>();
                    for (WWPlayer p : plugin.getPlayerManager().getAlivePlayers()) {
                        Role r = Role.fromId(p.getRole());
                        if (r != null && r.isWolfTeam() && !p.getUuid().equals(infected.getUuid())) wolfNames.add(p.getName());
                    }
                    if (!wolfNames.isEmpty()) infectedPlayer.sendMessage(ChatColor.RED + "Jouw medewolven: " + String.join(", ", wolfNames));
                    infectedPlayer.sendMessage(MessageUtils.BORDER);
                    MessageUtils.sendSound(infectedPlayer, Sound.ENTITY_WITHER_SPAWN, 0.5f, 0.5f);
                }
                notifyWolvesAll(ChatColor.DARK_RED + "\uD83E\uDDA0 " + infected.getName() + " is besmet en hoort nu bij het wolvenpak!");
                plugin.getGameManager().notifyHost(ChatColor.RED + "\uD83E\uDDA0 Besmet: " + ChatColor.WHITE + infected.getName()
                        + ChatColor.GRAY + " (was: " + oldRole + ")");

                if (werewolfVictim != null && werewolfVictim.equals(bTarget)) {
                    werewolfVictim = null;
                }
            }
        }

        if (werewolfVictim != null) {
            boolean protected_ = werewolfVictim.equals(bodyguardTarget);
            boolean healed = witchHealedThisNight;

            if (protected_) {
                plugin.getGameManager().notifyHost(ChatColor.AQUA + "\uD83D\uDEE1 " + getName(werewolfVictim) + " werd beschermd door de beschermengel!");
                notifyWolvesAll(ChatColor.DARK_RED + "\uD83D\uDC3A Jullie slachtoffer werd vannacht beschermd...");
            } else if (healed) {
                plugin.getGameManager().notifyHost(ChatColor.GREEN + "\uD83E\uDDD9 " + getName(werewolfVictim) + " werd gered door de heks!");
                notifyWolvesAll(ChatColor.DARK_RED + "\uD83D\uDC3A Jullie slachtoffer werd vannacht gered...");
            } else {
                WWPlayer victim = plugin.getPlayerManager().getPlayer(werewolfVictim);
                if (victim != null) {
                    plugin.getGameManager().notifyHost(ChatColor.RED + "\uD83D\uDC3A Weerwolfslachtoffer: " + ChatColor.WHITE + victim.getName());
                    plugin.getGameManager().eliminatePlayer(victim);
                }
            }
        } else {
            plugin.getGameManager().notifyHost(ChatColor.GRAY + "\uD83D\uDC3A Weerwolven konden geen slachtoffer kiezen (gelijkspel of geen stem).");
        }

        if (alphaExtraTarget != null) {
            WWPlayer alphaVictim = plugin.getPlayerManager().getPlayer(alphaExtraTarget);
            if (alphaVictim != null && alphaVictim.isAlive()) {
                plugin.getGameManager().notifyHost(ChatColor.RED + "\u2605 Alpha extra aanval: " + ChatColor.WHITE + alphaVictim.getName());
                Bukkit.broadcastMessage(ChatColor.DARK_RED + "" + ChatColor.BOLD + "  \u2605 De Alpha Wolf sloeg een extra slachtoffer!");
                plugin.getGameManager().eliminatePlayer(alphaVictim);
            }
            alphaExtraTarget = null;
        }

        if (witchKillTarget != null) {
            WWPlayer poisoned = plugin.getPlayerManager().getPlayer(witchKillTarget);
            if (poisoned != null && poisoned.isAlive()) {
                plugin.getGameManager().notifyHost(ChatColor.DARK_GREEN + "\uD83E\uDDD9 Heks gifslachtoffer: " + ChatColor.WHITE + poisoned.getName());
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
            Role r = Role.fromId(p.getRole());
            if (r == null || !r.isWolfTeam()) continue;
            if (p.getUuid().equals(excludeUUID)) continue;
            Player bp = Bukkit.getPlayer(p.getUuid());
            if (bp != null) bp.sendMessage(message);
        }
    }

    private void notifyWolvesAll(String message) {
        for (WWPlayer p : plugin.getPlayerManager().getAllPlayers()) {
            Role r = Role.fromId(p.getRole());
            if (r == null || !r.isWolfTeam()) continue;
            Player bp = Bukkit.getPlayer(p.getUuid());
            if (bp != null) bp.sendMessage(message);
        }
    }

    public UUID getZondebokUUID() { return zondebokUUID; }
    public List<Role> getDiefCenterCards() { return Collections.unmodifiableList(diefCenterCards); }
    public boolean isWitchHealAvailable() { return witchHealAvailable; }
    public boolean isWitchKillAvailable() { return witchKillAvailable; }
    public boolean isCupidoUsed() { return cupidoUsed; }
    public int getBodyguardUsesLeft() { return bodyguardUsesLeft; }
    public boolean isBesmetteUsed() { return besmetteUsed; }

    public Map<UUID, UUID> getWerewolfVotes() {
        return Collections.unmodifiableMap(werewolfVotes);
    }
}
