package nl.phoenixdev.wWCore.discord;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import nl.phoenixdev.wWCore.WWCore;

public class DiscordListener extends ListenerAdapter {

    private final WWCore plugin;

    public DiscordListener(WWCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
        if (event.getGuild() == null) {
            event.reply("Dit commando werkt alleen in een server.").setEphemeral(true).queue();
            return;
        }

        String hostDiscordId = plugin.getConfigManager().getHostDiscordId();
        boolean isHost = hostDiscordId != null && !hostDiscordId.isEmpty()
                && event.getUser().getId().equals(hostDiscordId);

        switch (event.getName()) {
            case "mute" -> handleMute(event, isHost, true);
            case "unmute" -> handleMute(event, isHost, false);
            case "muteall" -> handleMuteAll(event, isHost, true);
            case "unmuteall" -> handleMuteAll(event, isHost, false);
            default -> event.reply("Onbekend commando.").setEphemeral(true).queue();
        }
    }

    private void handleMute(SlashCommandInteractionEvent event, boolean isHost, boolean mute) {
        if (!isHost) {
            event.reply("Alleen de host kan spelers muten.").setEphemeral(true).queue();
            return;
        }

        String target = event.getOption("speler").getAsString();
        Guild guild = event.getGuild();
        String voiceChannelId = plugin.getConfigManager().getVoiceChannelId();
        VoiceChannel voiceChannel = voiceChannelId != null ? guild.getVoiceChannelById(voiceChannelId) : null;

        if (voiceChannel == null) {
            event.reply("Voice kanaal niet gevonden.").setEphemeral(true).queue();
            return;
        }

        Member targetMember = voiceChannel.getMembers().stream()
                .filter(m -> m.getEffectiveName().equalsIgnoreCase(target)
                        || m.getUser().getName().equalsIgnoreCase(target)
                        || m.getId().equals(target))
                .findFirst()
                .orElse(null);

        if (targetMember == null) {
            event.reply("Speler '" + target + "' niet gevonden in het voice kanaal.").setEphemeral(true).queue();
            return;
        }

        guild.mute(targetMember, mute).queue(
                success -> event.reply(targetMember.getEffectiveName() + (mute ? " is gemute." : " is geunmute.")).setEphemeral(true).queue(),
                err -> event.reply("Fout bij " + (mute ? "muten" : "unmuten") + ": " + err.getMessage()).setEphemeral(true).queue()
        );
    }

    private void handleMuteAll(SlashCommandInteractionEvent event, boolean isHost, boolean mute) {
        if (!isHost) {
            event.reply("Alleen de host kan alle spelers muten.").setEphemeral(true).queue();
            return;
        }

        Guild guild = event.getGuild();
        String voiceChannelId = plugin.getConfigManager().getVoiceChannelId();
        VoiceChannel voiceChannel = voiceChannelId != null ? guild.getVoiceChannelById(voiceChannelId) : null;

        if (voiceChannel == null) {
            event.reply("Voice kanaal niet gevonden.").setEphemeral(true).queue();
            return;
        }

        String hostDiscordId = plugin.getConfigManager().getHostDiscordId();
        int count = 0;
        for (Member member : voiceChannel.getMembers()) {
            if (hostDiscordId != null && member.getId().equals(hostDiscordId)) continue;
            guild.mute(member, mute).queue();
            count++;
        }

        event.reply((mute ? "Alle spelers gemute" : "Alle spelers geunmute") + " (" + count + " leden).").setEphemeral(true).queue();
    }
}
