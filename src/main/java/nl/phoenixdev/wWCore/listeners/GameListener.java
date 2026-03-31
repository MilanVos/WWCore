package nl.phoenixdev.wWCore.listeners;

import nl.phoenixdev.wWCore.WWCore;
import nl.phoenixdev.wWCore.model.WWPlayer;
import org.bukkit.ChatColor;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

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

    @EventHandler(priority = EventPriority.HIGH)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (!plugin.getGameManager().isActive()) return;
        if (event.getEntityType() == EntityType.PLAYER) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!plugin.getGameManager().isActive()) return;
        if (!(event.getDamager() instanceof Player)) return;
        if (!(event.getEntity() instanceof Player)) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!plugin.getGameManager().isActive()) return;
        if (!(event.getEntity() instanceof Player player)) return;
        WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        if (wwPlayer != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!plugin.getGameManager().isActive()) return;
        WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(event.getPlayer().getUniqueId());
        if (wwPlayer == null) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!plugin.getGameManager().isActive()) return;
        WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(event.getPlayer().getUniqueId());
        if (wwPlayer == null) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (!plugin.getGameManager().isActive()) return;
        if (!(event.getEntity() instanceof Player player)) return;
        WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        if (wwPlayer == null) return;
        event.setCancelled(true);
        player.setFoodLevel(20);
        player.setSaturation(20f);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!plugin.getGameManager().isActive()) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;
        WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        if (wwPlayer == null) return;

        if (event.getSlotType() == InventoryType.SlotType.ARMOR) {
            event.setCancelled(true);
            return;
        }

        ItemStack cursor = event.getCursor();
        ItemStack current = event.getCurrentItem();

        if (plugin.getPlayerManager().isGameArmor(cursor) || plugin.getPlayerManager().isGameArmor(current)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDrop(PlayerDropItemEvent event) {
        if (!plugin.getGameManager().isActive()) return;
        WWPlayer wwPlayer = plugin.getPlayerManager().getPlayer(event.getPlayer().getUniqueId());
        if (wwPlayer == null) return;
        event.setCancelled(true);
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
