package nl.phoenixdev.wWCore.utils;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class MessageUtils {

    public static final String BORDER = ChatColor.DARK_GRAY + ChatColor.STRIKETHROUGH.toString() + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━";

    private MessageUtils() {}

    public static void sendTitle(Player player, String title, String subtitle) {
        player.sendTitle(title, subtitle, 8, 50, 15);
    }

    public static void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
    }

    public static void broadcastTitle(String title, String subtitle) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            sendTitle(p, title, subtitle);
        }
    }

    public static void sendActionBar(Player player, String message) {
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(ChatColor.translateAlternateColorCodes('&', message)));
    }

    public static void broadcastActionBar(String message) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            sendActionBar(p, message);
        }
    }

    public static void sendSound(Player player, Sound sound, float volume, float pitch) {
        player.playSound(player.getLocation(), sound, volume, pitch);
    }

    public static void broadcastSound(Sound sound, float volume, float pitch) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            sendSound(p, sound, volume, pitch);
        }
    }

    public static String header(String emoji, String title) {
        return BORDER + "\n" + ChatColor.GOLD + ChatColor.BOLD + "         " + emoji + " " + title + "\n" + BORDER;
    }

    public static String line(String label, String value) {
        return ChatColor.GRAY + label + ": " + ChatColor.WHITE + value;
    }
}
