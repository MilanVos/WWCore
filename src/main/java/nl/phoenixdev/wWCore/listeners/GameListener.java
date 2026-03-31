package nl.phoenixdev.wWCore.listeners;

import nl.phoenixdev.wWCore.WWCore;
import nl.phoenixdev.wWCore.model.WWPlayer;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class GameListener implements Listener {

    private final WWCore plugin;

    public GameListener(WWCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerMove(PlayerMoveEvent event) {
        if (!plugin.getGameManager().isActive()) return;
        Player player = event.getPlayer();
        WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        if (wwPlayer == null || !wwPlayer.isFrozen()) return;

        if (event.getFrom().getBlockX() != event.getTo().getBlockX()
                || event.getFrom().getBlockY() != event.getTo().getBlockY()
                || event.getFrom().getBlockZ() != event.getTo().getBlockZ()) {
            event.setTo(event.getFrom());
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!plugin.getGameManager().isActive()) return;
        if (!(event.getEntity() instanceof Player player)) return;
        WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        if (wwPlayer != null && !wwPlayer.isAlive()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (!plugin.getGameManager().isActive()) return;
        Player player = event.getPlayer();
        WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        if (wwPlayer != null && wwPlayer.isAlive()) {
            plugin.getGameManager().notifyHost(player.getName() + " heeft het spel verlaten!");
            wwPlayer.setAlive(false);
            if (wwPlayer.getDiscordId() != null) {
                plugin.getDiscordBot().mutePlayer(wwPlayer.getDiscordId(), true);
            }
        }
        if (player.getUniqueId().equals(plugin.getGameManager().getHostUUID())) {
            plugin.getServer().broadcastMessage(ChatColor.RED + "De host heeft het spel verlaten. Het spel is beëindigd.");
            plugin.getGameManager().endGame();
        }
    }
}
