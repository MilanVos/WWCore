package nl.phoenixdev.wWCore.model;

import org.bukkit.Location;

import java.util.UUID;

public class WWPlayer {

    private final UUID uuid;
    private final String name;
    private String color;
    private String role;
    private Location house;
    private boolean alive;
    private boolean frozen;
    private String discordId;
    private UUID coupledWith;
    private boolean dorpsoudsteSurvived = false;

    public WWPlayer(UUID uuid, String name, String color, String role) {
        this.uuid = uuid;
        this.name = name;
        this.color = color;
        this.role = role;
        this.alive = true;
        this.frozen = false;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Location getHouse() {
        return house;
    }

    public void setHouse(Location house) {
        this.house = house;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    public String getDiscordId() {
        return discordId;
    }

    public void setDiscordId(String discordId) {
        this.discordId = discordId;
    }

    public UUID getCoupledWith() {
        return coupledWith;
    }

    public void setCoupledWith(UUID coupledWith) {
        this.coupledWith = coupledWith;
    }

    public boolean isCoupled() {
        return coupledWith != null;
    }

    public boolean isDorpsoudsteSurvived() { return dorpsoudsteSurvived; }
    public void setDorpsoudsteSurvived(boolean dorpsoudsteSurvived) { this.dorpsoudsteSurvived = dorpsoudsteSurvived; }
}
