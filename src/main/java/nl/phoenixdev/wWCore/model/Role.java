package nl.phoenixdev.wWCore.model;

public enum Role {

    WEERWOLF("weerwolf", "Weerwolf", "🐺",
            "Jij bent een weerwolf! Elke nacht stem je samen op een slachtoffer.\n" +
            "Gebruik §e/ww <speler> §7om te stemmen en §e/wwchat <bericht> §7om te overleggen.\n" +
            "Elimineer alle dorpelingen om te winnen!"),

    DORPELING("dorpeling", "Dorpeling", "🏘",
            "Jij bent een gewone dorpeling. Je hebt geen speciale krachten.\n" +
            "Probeer overdag de weerwolven te ontmaskeren en gebruik §e/vote <speler> §7om te stemmen!"),

    ZIENER("ziener", "Ziener", "👁",
            "Jij bent de ziener! Elke nacht kun je de rol van één speler bekijken.\n" +
            "Gebruik §e/ziener <speler> §7om iemands rol te onthullen. Alleen jij ziet het resultaat."),

    HEKS("heks", "Heks", "🧙",
            "Jij bent de heks! Je bezit één genezingsdrankje en één gifdrankje.\n" +
            "Gebruik §e/heks redden §7om het slachtoffer van de weerwolven te redden.\n" +
            "Gebruik §e/heks vergiftigen <speler> §7om iemand te vergiftigen."),

    JAGER("jager", "Jager", "🏹",
            "Jij bent de jager! Als je geëlimineerd wordt, schiet je direct iemand neer.\n" +
            "Gebruik §e/jager <speler> §7direct nadat je bent geëlimineerd."),

    AMOR("amor", "Amor", "💘",
            "Jij bent Amor! De eerste nacht koppel je twee spelers voor altijd.\n" +
            "Als één van hen sterft, sterft de ander ook. Gebruik §e/amor <speler1> <speler2>.\n" +
            "Je kunt jezelf ook koppelen!"),

    BESCHERMENGEL("beschermengel", "Beschermengel", "🛡",
            "Jij bent de beschermengel! Elke nacht bescherm je één speler.\n" +
            "Als de weerwolven die speler aanvallen, overleeft hij/zij het.\n" +
            "Gebruik §e/bescherm <speler>§7. Je kunt niet twee nachten achter elkaar dezelfde speler beschermen."),

    BURGEMEESTER("burgemeester", "Burgemeester", "👑",
            "Jij bent de burgemeester! Jouw stem bij het dagelijkse stemmen telt dubbel.\n" +
            "Gebruik dit voordeel slim om de weerwolven te ontmaskeren!");

    private final String id;
    private final String displayName;
    private final String emoji;
    private final String description;

    Role(String id, String displayName, String emoji, String description) {
        this.id = id;
        this.displayName = displayName;
        this.emoji = emoji;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getDescription() {
        return description;
    }

    public static Role fromId(String id) {
        if (id == null) return null;
        for (Role r : values()) {
            if (r.id.equalsIgnoreCase(id)) return r;
        }
        return null;
    }
}
