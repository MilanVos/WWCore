package nl.phoenixdev.wWCore.discord;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.requests.GatewayIntent;
import nl.phoenixdev.wWCore.WWCore;

import java.util.List;
import java.util.logging.Level;

public class DiscordBot {

    private final WWCore plugin;
    private JDA jda;
    private boolean running = false;

    public DiscordBot(WWCore plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (running) return;
        String token = plugin.getConfigManager().getDiscordToken();
        if (token == null || token.isEmpty() || token.equals("YOUR_BOT_TOKEN_HERE")) {
            plugin.getLogger().warning("[Discord] Geen bot-token geconfigureerd in config.yml!");
            return;
        }

        try {
            jda = JDABuilder.createDefault(token)
                    .enableIntents(
                            GatewayIntent.GUILD_MEMBERS,
                            GatewayIntent.GUILD_VOICE_STATES
                    )
                    .addEventListeners(new DiscordListener(plugin))
                    .build();
            jda.awaitReady();
            registerSlashCommands();
            running = true;
            plugin.getLogger().info("[Discord] Bot succesvol verbonden als " + jda.getSelfUser().getName());
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "[Discord] Fout bij het starten van de bot: " + e.getMessage(), e);
        }
    }

    public void shutdown() {
        if (!running || jda == null) return;
        jda.shutdown();
        jda = null;
        running = false;
        plugin.getLogger().info("[Discord] Bot afgesloten.");
    }

    private void registerSlashCommands() {
        Guild guild = getGuild();
        if (guild == null) return;

        guild.updateCommands().addCommands(
                Commands.slash("mute", "Mute een specifieke speler in het voice kanaal")
                        .addOption(OptionType.STRING, "speler", "De Discord gebruikersnaam of ID van de speler", true),
                Commands.slash("unmute", "Unmute een specifieke speler in het voice kanaal")
                        .addOption(OptionType.STRING, "speler", "De Discord gebruikersnaam of ID van de speler", true),
                Commands.slash("muteall", "Mute alle spelers in het voice kanaal behalve de host"),
                Commands.slash("unmuteall", "Unmute alle spelers in het voice kanaal")
        ).queue(
                cmds -> plugin.getLogger().info("[Discord] Slash commands geregistreerd."),
                err -> plugin.getLogger().warning("[Discord] Fout bij registreren slash commands: " + err.getMessage())
        );
    }

    public void mutePlayer(String discordUserId, boolean mute) {
        if (!running || jda == null) return;
        Guild guild = getGuild();
        if (guild == null) return;

        guild.retrieveMemberById(discordUserId).queue(
                member -> {
                    if (member.getVoiceState() != null && member.getVoiceState().inAudioChannel()) {
                        guild.mute(member, mute).queue(
                                success -> plugin.getLogger().info("[Discord] " + member.getEffectiveName() + (mute ? " gemute." : " geunmute.")),
                                err -> plugin.getLogger().warning("[Discord] Kon speler niet muten: " + err.getMessage())
                        );
                    }
                },
                err -> plugin.getLogger().warning("[Discord] Kon lid niet ophalen voor ID " + discordUserId + ": " + err.getMessage())
        );
    }

    public void muteAll(boolean mute) {
        if (!running || jda == null) return;
        VoiceChannel voiceChannel = getVoiceChannel();
        if (voiceChannel == null) return;

        String hostDiscordId = plugin.getConfigManager().getHostDiscordId();

        List<Member> members = voiceChannel.getMembers();
        for (Member member : members) {
            if (hostDiscordId != null && !hostDiscordId.isEmpty()
                    && member.getId().equals(hostDiscordId)) continue;
            guild().mute(member, mute).queue(
                    null,
                    err -> plugin.getLogger().warning("[Discord] Kon " + member.getEffectiveName() + " niet " + (mute ? "muten" : "unmuten") + ": " + err.getMessage())
            );
        }
        plugin.getLogger().info("[Discord] Alle spelers " + (mute ? "gemute" : "geunmute") + " in voice channel.");
    }

    public void unmuteAll() {
        muteAll(false);
    }

    public void mutePlayerByName(String name, boolean mute) {
        if (!running || jda == null) return;
        VoiceChannel voiceChannel = getVoiceChannel();
        if (voiceChannel == null) return;

        voiceChannel.getMembers().stream()
                .filter(m -> m.getEffectiveName().equalsIgnoreCase(name)
                        || m.getUser().getName().equalsIgnoreCase(name)
                        || m.getId().equals(name))
                .findFirst()
                .ifPresentOrElse(
                        member -> guild().mute(member, mute).queue(),
                        () -> plugin.getLogger().warning("[Discord] Kon Discord lid '" + name + "' niet vinden in voice channel.")
                );
    }

    private Guild guild() {
        return getGuild();
    }

    private Guild getGuild() {
        if (jda == null) return null;
        String guildId = plugin.getConfigManager().getGuildId();
        if (guildId == null || guildId.isEmpty() || guildId.equals("YOUR_GUILD_ID_HERE")) {
            plugin.getLogger().warning("[Discord] Geen guild-id geconfigureerd.");
            return null;
        }
        return jda.getGuildById(guildId);
    }

    private VoiceChannel getVoiceChannel() {
        if (jda == null) return null;
        String channelId = plugin.getConfigManager().getVoiceChannelId();
        if (channelId == null || channelId.isEmpty() || channelId.equals("YOUR_VOICE_CHANNEL_ID_HERE")) {
            plugin.getLogger().warning("[Discord] Geen voice-channel-id geconfigureerd.");
            return null;
        }
        return jda.getVoiceChannelById(channelId);
    }

    public boolean isRunning() {
        return running;
    }

    public JDA getJda() {
        return jda;
    }
}
