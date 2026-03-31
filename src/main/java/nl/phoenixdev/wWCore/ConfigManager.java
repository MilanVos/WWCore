package nl.phoenixdev.wWCore;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;

public class ConfigManager {

    private final WWCore plugin;

    public ConfigManager(WWCore plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
    }

    public void reload() {
        plugin.reloadConfig();
    }

    private FileConfiguration cfg() {
        return plugin.getConfig();
    }

    public String getDiscordToken() {
        return cfg().getString("discord.token", "");
    }

    public String getGuildId() {
        return cfg().getString("discord.guild-id", "");
    }

    public String getVoiceChannelId() {
        return cfg().getString("discord.voice-channel-id", "");
    }

    public String getHostDiscordId() {
        return cfg().getString("discord.host-discord-id", "");
    }

    public Location getSpawn() {
        if (!cfg().contains("game.spawn.world")) return null;
        String worldName = cfg().getString("game.spawn.world", "world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;
        double x = cfg().getDouble("game.spawn.x");
        double y = cfg().getDouble("game.spawn.y");
        double z = cfg().getDouble("game.spawn.z");
        float yaw = (float) cfg().getDouble("game.spawn.yaw");
        float pitch = (float) cfg().getDouble("game.spawn.pitch");
        return new Location(world, x, y, z, yaw, pitch);
    }

    public void setSpawn(Location location) {
        cfg().set("game.spawn.world", location.getWorld().getName());
        cfg().set("game.spawn.x", location.getX());
        cfg().set("game.spawn.y", location.getY());
        cfg().set("game.spawn.z", location.getZ());
        cfg().set("game.spawn.yaw", (double) location.getYaw());
        cfg().set("game.spawn.pitch", (double) location.getPitch());
        plugin.saveConfig();
    }

    public Location getHouse(String playerName) {
        String path = "houses." + playerName;
        if (!cfg().contains(path + ".world")) return null;
        String worldName = cfg().getString(path + ".world", "world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;
        double x = cfg().getDouble(path + ".x");
        double y = cfg().getDouble(path + ".y");
        double z = cfg().getDouble(path + ".z");
        float yaw = (float) cfg().getDouble(path + ".yaw");
        float pitch = (float) cfg().getDouble(path + ".pitch");
        return new Location(world, x, y, z, yaw, pitch);
    }

    public void setHouse(String playerName, Location location) {
        String path = "houses." + playerName;
        cfg().set(path + ".world", location.getWorld().getName());
        cfg().set(path + ".x", location.getX());
        cfg().set(path + ".y", location.getY());
        cfg().set(path + ".z", location.getZ());
        cfg().set(path + ".yaw", (double) location.getYaw());
        cfg().set(path + ".pitch", (double) location.getPitch());
        plugin.saveConfig();
    }

    public String getRoleInfo(String role) {
        return cfg().getString("roles." + role, "Geen beschrijving beschikbaar.");
    }

    public void setRoleInfo(String role, String description) {
        cfg().set("roles." + role, description);
        plugin.saveConfig();
    }

    public Map<String, String> getAllRoles() {
        Map<String, String> roles = new HashMap<>();
        if (cfg().contains("roles")) {
            for (String key : cfg().getConfigurationSection("roles").getKeys(false)) {
                roles.put(key, cfg().getString("roles." + key));
            }
        }
        return roles;
    }

    public String getDiscordLink(String playerName) {
        return cfg().getString("discord-links." + playerName, null);
    }

    public void setDiscordLink(String playerName, String discordId) {
        cfg().set("discord-links." + playerName, discordId);
        plugin.saveConfig();
    }
}
