package nl.phoenixdev.wWCore.model;

public enum Role {

    WEERWOLF("weerwolf", "Weerwolf", "\uD83D\uDC3A", "SLECHT",
            "Jij bent een weerwolf! Elke nacht stem je samen met je medeweerwolven op een slachtoffer.\n" +
            "Gebruik \u00a7e/ww <speler> \u00a77om te stemmen en \u00a7e/wwchat <bericht> \u00a77om te overleggen.\n" +
            "Jullie winnen als de weerwolven de burgers in aantal evenaren of overtreffen!"),

    ALPHA("alpha", "Alpha Wolf", "\uD83D\uDC3A\u2605", "SLECHT",
            "Jij bent de Alpha Wolf! Je bent de leider van het wolvenpak.\n" +
            "Je kunt elke nacht TWEE spelers aanvallen: stem met \u00a7e/ww <speler> \u00a77(normaal wolfsstem) en gebruik daarna \u00a7e/alpha <speler> \u00a77voor een extra aanval.\n" +
            "Overleg met je wolven via \u00a7e/wwchat\u00a77. De Alpha wint als het wolvenpak wint!"),

    BESMETTELIJKE_WEERWOLF("besmettelijke_weerwolf", "Besmettelijke Wolf", "\uD83E\uDDA0", "SLECHT",
            "Jij bent de Besmettelijke Wolf! Je kunt \u00e9\u00e9n keer per spel een speler BESMETTEN in plaats van doden.\n" +
            "Gebruik \u00a7e/besmetten <speler> \u00a77in de nacht om die speler heimelijk in een weerwolf te veranderen.\n" +
            "Gebruik \u00a7e/ww <speler> \u00a77voor de normale wolfsstem en \u00a7e/wwchat \u00a77om te overleggen."),

    BURGER("burger", "Burger", "\uD83C\uDFD8", "GOED",
            "Jij bent een gewone burger van Wakkerdam. Je hebt geen speciale krachten.\n" +
            "Luister overdag goed naar de discussie, ontmasker de weerwolven en stem ze weg met \u00a7e/vote <speler>\u00a77!"),

    ZIENER("ziener", "Ziener", "\uD83D\uDC41", "GOED",
            "Jij bent de ziener! Elke nacht kun je de exacte rol van \u00e9\u00e9n speler bekijken.\n" +
            "Gebruik \u00a7e/ziener <speler> \u00a77voor jouw visioen. Alleen jij ziet het resultaat.\n" +
            "Deel jouw informatie slim \u2014 verklap niet te snel dat je ziener bent!"),

    HEKS("heks", "Heks", "\uD83E\uDDD9", "GOED",
            "Jij bent de heks! Je bezit \u00e9\u00e9n levensdrankje en \u00e9\u00e9n gifdrankje.\n" +
            "Gebruik \u00a7e/heks redden \u00a77om het slachtoffer van de weerwolven die nacht te redden.\n" +
            "Gebruik \u00a7e/heks vergiftigen <speler> \u00a77om iemand te vergiftigen.\n" +
            "Beide drankjes mogen in \u00e9\u00e9n nacht gebruikt worden!"),

    JAGER("jager", "Jager", "\uD83C\uDFF9", "GOED",
            "Jij bent de jager! Als je ge\u00eblimineerd wordt, schiet je direct iemand neer.\n" +
            "Gebruik \u00a7e/jager <speler> \u00a77om je doelwit te registreren (kan op elk moment, ook overdag).\n" +
            "Je kunt je keuze wijzigen zolang je nog leeft. Kies wijs!"),

    ONSCHULDIG_MEISJE("onschuldig_meisje", "Onschuldig Meisje", "\uD83D\uDC67", "GOED",
            "Jij bent het Onschuldig Meisje! Je mag 's nachts gluren naar de weerwolven.\n" +
            "Gebruik \u00a7e/glur \u00a77om de huidige wolfsstemmen te bekijken. \u00a7cPAS OP\u00a77: de wolven krijgen een melding dat iemand gluurde!\n" +
            "Als de wolven jou verdenken, kunnen ze jou als slachtoffer kiezen. Gluur met beleid!"),

    BESCHERMENGEL("beschermengel", "Beschermengel", "\uD83D\uDEE1", "GOED",
            "Jij bent de beschermengel! Je kunt een speler maximaal \u00a7e3 keer \u00a77in totaal beschermen.\n" +
            "Gebruik \u00a7e/bescherm <speler> \u00a77. Je kunt niet twee nachten achter elkaar dezelfde speler beschermen.\n" +
            "De beschermengel beschermt alleen tegen de weerwolven \u2014 niet tegen de heks of andere krachten."),

    BURGEMEESTER("burgemeester", "Burgemeester", "\uD83D\uDC51", "GOED",
            "Jij bent de burgemeester! Jouw stem bij het dagelijkse stemmen telt dubbel.\n" +
            "Als de stemmen staken bij de lynchstemming, geeft jouw stem de doorslag.\n" +
            "Gebruik dit voordeel slim \u2014 de weerwolven zullen proberen jou als eerste te elimineren!"),

    CUPIDO("cupido", "Cupido", "\uD83D\uDC98", "NEUTRAAL",
            "Jij bent Cupido! In de eerste nacht koppel je jezelf aan \u00e9\u00e9n andere speler.\n" +
            "Jullie worden geliefden: als \u00e9\u00e9n van jullie sterft, sterft de ander ook aan liefdesverdriet.\n" +
            "Gebruik \u00a7e/cupido <speler> \u00a77in de eerste nacht. Jullie winnen alleen als jullie als laatste overblijven!"),

    DIEF("dief", "Dief", "\uD83D\uDCB0", "NEUTRAAL",
            "Jij bent de Dief! In de eerste nacht kun je van rol wisselen met een kaart uit het midden.\n" +
            "Gebruik \u00a7e/dief \u00a77om de twee middenkaarten te bekijken.\n" +
            "Gebruik \u00a7e/dief <rol> \u00a77om een van die rollen aan te nemen. Of doe niets en blijf Dief!"),

    ZONDEBOK("zondebok", "Zondebok", "\uD83D\uDC10", "NEUTRAAL",
            "Jij bent de Zondebok! Bij een gelijkspel in de dagelijkse stemming ben jij het slachtoffer.\n" +
            "Normaal overleedt de stemming als nieamnd een meerderheid haalt \u2014 maar jij sterft dan automatisch.\n" +
            "Speel slim om de aandacht van jezelf af te houden. Jij hebt geen speciale nachtactie."),

    DORPSOUDSTE("dorpsoudste", "Dorpsoudste", "\uD83E\uDDD3", "GOED",
            "Jij bent de Dorpsoudste! Je bent zo wijs en taai dat je de eerste aanval van de weerwolven overleeft.\n" +
            "De \u00e9\u00e9rste keer dat de wolven jou kiezen word je niet gedood \u2014 je schudt het af!\n" +
            "Bij de tweede aanval ben je wel verslagen. Gebruik je extra leven om de gemeenschap te dienen.");

    public enum Team { GOED, SLECHT, NEUTRAAL }

    private final String id;
    private final String displayName;
    private final String emoji;
    private final String team;
    private final String description;

    Role(String id, String displayName, String emoji, String team, String description) {
        this.id = id;
        this.displayName = displayName;
        this.emoji = emoji;
        this.team = team;
        this.description = description;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getEmoji() { return emoji; }
    public String getTeam() { return team; }
    public String getDescription() { return description; }

    public boolean isWolfTeam() {
        return this == WEERWOLF || this == ALPHA || this == BESMETTELIJKE_WEERWOLF;
    }

    public Team getTeamEnum() {
        return switch (team) {
            case "SLECHT" -> Team.SLECHT;
            case "NEUTRAAL" -> Team.NEUTRAAL;
            default -> Team.GOED;
        };
    }

    public static Role fromId(String id) {
        if (id == null) return null;
        for (Role r : values()) {
            if (r.id.equalsIgnoreCase(id)) return r;
        }
        return null;
    }
}
