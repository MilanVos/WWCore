package nl.phoenixdev.wWCore.commands;

import nl.phoenixdev.wWCore.WWCore;
import nl.phoenixdev.wWCore.model.Role;
import nl.phoenixdev.wWCore.model.WWPlayer;
import nl.phoenixdev.wWCore.utils.MessageUtils;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class HelpCommand implements CommandExecutor, TabCompleter {

    private final WWCore plugin;

    public HelpCommand(WWCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length >= 1) {
            switch (args[0].toLowerCase()) {
                case "rollen" -> showRoles(sender);
                case "regels" -> showRules(sender);
                case "commands" -> showCommands(sender);
                default -> showMain(sender);
            }
        } else {
            showMain(sender);
        }
        return true;
    }

    private void showMain(CommandSender sender) {
        sender.sendMessage(MessageUtils.BORDER);
        sender.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "        🐺 WEERWOLVEN VAN WAKKERDAM");
        sender.sendMessage(MessageUtils.BORDER);
        sender.sendMessage(ChatColor.YELLOW + "  Een sociaal deductie-spel voor 4–15 spelers.");
        sender.sendMessage("");
        sender.sendMessage(ChatColor.WHITE + "" + ChatColor.BOLD + "  📖 HOE WERKT HET?");
        sender.sendMessage(ChatColor.GRAY + "  Het dorp wordt elke nacht geteisterd door weerwolven.");
        sender.sendMessage(ChatColor.GRAY + "  Overdag stemmen de burgers wie ze elimineren —");
        sender.sendMessage(ChatColor.GRAY + "  's nachts kiezen de weerwolven hun slachtoffer.");
        sender.sendMessage("");
        sender.sendMessage(ChatColor.WHITE + "" + ChatColor.BOLD + "  🔄 SPELVERLOOP");
        sender.sendMessage(ChatColor.AQUA   + "  ☀ DAG "   + ChatColor.GRAY + "→ Discussie + stemmen (/vote)");
        sender.sendMessage(ChatColor.DARK_PURPLE + "  🌙 NACHT " + ChatColor.GRAY + "→ Speciale rollen worden actief");
        sender.sendMessage(ChatColor.RED    + "  💀 ELIMINATIE " + ChatColor.GRAY + "→ Rol wordt onthuld");
        sender.sendMessage("");
        sender.sendMessage(ChatColor.WHITE + "" + ChatColor.BOLD + "  🏆 WIN-CONDITIE");
        sender.sendMessage(ChatColor.GREEN + "  Burgers: " + ChatColor.GRAY + "elimineer alle weerwolven via de lynchstemming.");
        sender.sendMessage(ChatColor.RED   + "  Weerwolven: " + ChatColor.GRAY + "evenaart of overtreft het aantal burgers.");
        sender.sendMessage("");
        sender.sendMessage(ChatColor.DARK_GRAY + "  /help rollen   " + ChatColor.GRAY + "→ Alle beschikbare rollen");
        sender.sendMessage(ChatColor.DARK_GRAY + "  /help regels   " + ChatColor.GRAY + "→ Spelregels");
        sender.sendMessage(ChatColor.DARK_GRAY + "  /help commands " + ChatColor.GRAY + "→ Commando-overzicht");

        if (sender instanceof Player player && plugin.getGameManager().isActive()) {
            WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());
            if (wwPlayer != null) {
                Role role = Role.fromId(wwPlayer.getRole());
                sender.sendMessage("");
                sender.sendMessage(ChatColor.GOLD + "  Jouw rol: " + ChatColor.YELLOW + ChatColor.BOLD
                        + (role != null ? role.getEmoji() + " " + role.getDisplayName() : wwPlayer.getRole())
                        + ChatColor.GRAY + " — /mijnrol voor meer info");
            }
        }

        sender.sendMessage(MessageUtils.BORDER);
    }

    private void showRoles(CommandSender sender) {
        sender.sendMessage(MessageUtils.BORDER);
        sender.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "           🎭 ROLLEN OVERZICHT");
        sender.sendMessage(MessageUtils.BORDER);

        sender.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "  \u2694 SLECHT TEAM");
        role(sender, Role.WEERWOLF,             "Kiest elke nacht een slachtoffer. Wint als wolven burgers evenaren.");
        role(sender, Role.ALPHA,                "Als WEERWOLF + extra aanval per nacht via /alpha <speler>.");
        role(sender, Role.BESMETTELIJKE_WEERWOLF, "Kan \u00e9\u00e9nmalig iemand infecteren (weerwolf worden) i.p.v. doden.");
        sender.sendMessage("");
        sender.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "  \uD83C\uDFD8 GOED TEAM");
        role(sender, Role.BURGER,         "Geen speciale kracht. Ontmasker de wolven overdag!");
        role(sender, Role.ZIENER,         "Ziet elke nacht de exacte rol van \u00e9\u00e9n speler.");
        role(sender, Role.HEKS,           "1x levensdrankje + 1x gifdrankje. Goede alliantie.");
        role(sender, Role.JAGER,          "Schiet iemand neer bij eliminatie. Pre-registreer doelwit met /jager!");
        role(sender, Role.ONSCHULDIG_MEISJE, "Kan 's nachts gluren naar wolven (/glur). Risico: wolven krijgen melding!");
        role(sender, Role.BESCHERMENGEL,  "Beschermt max. 3x een speler 's nachts. Niet 2 nachten dezelfde.");
        role(sender, Role.BURGEMEESTER,   "Stem telt dubbel. Doorslag bij gelijkspel.");
        role(sender, Role.DORPSOUDSTE,    "Overleeft de eerste wolfaanval automatisch.");
        sender.sendMessage("");
        sender.sendMessage(ChatColor.YELLOW + "" + ChatColor.BOLD + "  \u25CA NEUTRAAL TEAM");
        role(sender, Role.CUPIDO,   "Koppelt zichzelf aan \u00e9\u00e9n speler. Sterft \u00e9\u00e9n, sterft de ander ook.");
        role(sender, Role.DIEF,     "Eerste nacht: wisselt optioneel van rol via middenkaart (/dief).");
        role(sender, Role.ZONDEBOK, "Sterft automatisch bij gelijkspel in de dagelijkse stemming.");
        sender.sendMessage("");
        sender.sendMessage(ChatColor.DARK_GRAY + "  /mijnrol " + ChatColor.GRAY + "\u2192 Bekijk jouw eigen rol in detail");
        sender.sendMessage(MessageUtils.BORDER);
    }

    private void showRules(CommandSender sender) {
        sender.sendMessage(MessageUtils.BORDER);
        sender.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "            📜 SPELREGELS");
        sender.sendMessage(MessageUtils.BORDER);
        sender.sendMessage(ChatColor.YELLOW + "  1. " + ChatColor.GRAY + "Iedereen krijgt een geheime rol via de scoreboard.");
        sender.sendMessage(ChatColor.YELLOW + "  2. " + ChatColor.GRAY + "Overdag discussieer je vrijuit in de chat.");
        sender.sendMessage(ChatColor.YELLOW + "  3. " + ChatColor.GRAY + "Gebruik /vote om overdag anoniem te stemmen.");
        sender.sendMessage(ChatColor.YELLOW + "  4. " + ChatColor.GRAY + "'s Nachts mag je alleen praten via je rol-command.");
        sender.sendMessage(ChatColor.YELLOW + "  5. " + ChatColor.GRAY + "Weerwolven overleggen via /wwchat (alleen 's nachts).");
        sender.sendMessage(ChatColor.YELLOW + "  6. " + ChatColor.GRAY + "Geëlimineerde spelers mogen niet meepraten.");
        sender.sendMessage(ChatColor.YELLOW + "  7. " + ChatColor.GRAY + "Je mag liegen over je rol — dat is deel van het spel.");
        sender.sendMessage(ChatColor.YELLOW + "  8. " + ChatColor.GRAY + "De host leidt het spel en heeft altijd het laatste woord.");
        sender.sendMessage(MessageUtils.BORDER);
    }

    private void showCommands(CommandSender sender) {
        sender.sendMessage(MessageUtils.BORDER);
        sender.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "          ⌨ COMMANDO OVERZICHT");
        sender.sendMessage(MessageUtils.BORDER);
        sender.sendMessage(ChatColor.WHITE + "" + ChatColor.BOLD + "  📋 IEDEREEN");
        cmd(sender, "/vote <speler>",   "Stem overdag anoniem op iemand");
        cmd(sender, "/mijnrol",         "Bekijk jouw eigen rol en instructies");
        cmd(sender, "/help",            "Dit helpscherm");
        sender.sendMessage("");
        sender.sendMessage(ChatColor.WHITE + "" + ChatColor.BOLD + "  🌙 NACHT-COMMANDS (alleen jouw rol)");
        cmd(sender, "/ww <speler>",                  "Weerwolf/Alpha/Besmettelijk: stem op slachtoffer");
        cmd(sender, "/wwchat <bericht>",             "Weerwolf: overleg met medewolven");
        cmd(sender, "/alpha <speler>",               "Alpha Wolf: extra aanval naast normale wolfsstem");
        cmd(sender, "/besmetten <speler>",           "Besmettelijke Wolf: infect iemand (eenmalig)");
        cmd(sender, "/ziener <speler>",              "Ziener: bekijk iemands exacte rol");
        cmd(sender, "/heks redden",                  "Heks: red het weerwolfslachtoffer");
        cmd(sender, "/heks vergiftigen <speler>",    "Heks: vergiftig iemand");
        cmd(sender, "/glur",                         "Onschuldig Meisje: gluur naar de wolfsstemmen (risico!)");
        cmd(sender, "/bescherm <speler>",            "Beschermengel: bescherm iemand (max 3x)");
        cmd(sender, "/cupido <speler>",              "Cupido: koppel jezelf aan iemand (eenmalig)");
        cmd(sender, "/dief [rol]",                   "Dief: bekijk/pak een middenkaart (eerste nacht)");
        cmd(sender, "/jager <speler>",               "Jager: registreer doelwit (schiet bij eliminatie)");

        if (sender.hasPermission("wwcore.host")) {
            sender.sendMessage("");
            sender.sendMessage(ChatColor.WHITE + "" + ChatColor.BOLD + "  👑 HOST");
            cmd(sender, "/host create",            "Start een nieuw spel");
            cmd(sender, "/host start",             "Verdeel rollen automatisch");
            cmd(sender, "/host freeze",            "Bevries/ontbevrijs alle spelers");
            cmd(sender, "/host nacht",             "Start de nacht (5s countdown)");
            cmd(sender, "/host dag",               "Start de dag (lost nachtacties op)");
            cmd(sender, "/host eliminate <sp>",    "Elimineer een speler handmatig");
            cmd(sender, "/host status",            "Spelstatus zonder rollen");
            cmd(sender, "/host list",              "Spelstatus met rollen");
            cmd(sender, "/host end",               "Beëindig het spel");
            cmd(sender, "/addplayer <sp> <kleur>", "Voeg een speler toe");
            cmd(sender, "/mijnrol <speler>",       "Bekijk iemands rol");
        }

        sender.sendMessage(MessageUtils.BORDER);
    }

    private void role(CommandSender sender, Role role, String shortDesc) {
        sender.sendMessage(ChatColor.GREEN + "  " + role.getEmoji() + " " + ChatColor.WHITE + role.getDisplayName()
                + " " + ChatColor.GRAY + "— " + shortDesc);
    }

    private void cmd(CommandSender sender, String command, String description) {
        sender.sendMessage(ChatColor.YELLOW + "  " + command + " " + ChatColor.GRAY + "— " + description);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("rollen", "regels", "commands").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
