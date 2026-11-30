package space.qouve.services;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.behavior.Behaviors;

import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.ZoneId;

public class GriefTimeScheduler {

    private final TerritoryMarker plugin;
    private LocalTime start;
    private LocalTime end;
    private ZoneId zone;
    private boolean active = false;
    private ScheduledTask task;
    private boolean isOverrided = false;

    public GriefTimeScheduler(TerritoryMarker plugin) {
        this.plugin = plugin;
    }

    public void start() {
        try {
            start = LocalTime.parse(plugin.getConfig().getString("grief-time.start", "18:00"));
            end = LocalTime.parse(plugin.getConfig().getString("grief-time.end", "20:00"));
            zone = ZoneId.of(plugin.getConfig().getString("grief-time.timezone", "Europe/Berlin"));
        } catch (DateTimeException e) {
            plugin.getLogger().severe("Invalid grief-time config: " + e.getMessage());
            return;
        }

        task = plugin.getServer().getGlobalRegionScheduler()
                .runAtFixedRate(plugin, t -> update(), 1L, 20L);
    }

    public void stop() {
        if (task != null) task.cancel();
        if (active) setActive(false);
    }

    private void update() {
        boolean shouldBeActive = isInWindow(LocalTime.now(zone));
        if (shouldBeActive == active) return;
        if (isOverrided) return;

        setActive(shouldBeActive);
        plugin.getServer().sendMessage(shouldBeActive
                ? Component.text("Grief time has started! It ends at " + end + ".", NamedTextColor.RED)
                : Component.text("Grief time is over.", NamedTextColor.GREEN));
    }

    private boolean isInWindow(LocalTime now) {
        if (start.isBefore(end)) {
            return !now.isBefore(start) && now.isBefore(end);
        }
        if (start.isAfter(end)) {
            return !now.isBefore(start) || now.isBefore(end);
        }
        return false;
    }

    private void setActive(boolean value) {
        active = value;
        AbstractBehavior.setGriefTime(value);

        for (Behaviors entry : Behaviors.values()) {
            if (value) entry.get().onGriefStart();
            else entry.get().onGriefEnd();
        }
    }

    public void overrideActive() {
        isOverrided = true;
        setActive(true);
    }
    public void overrideInactive() {
        isOverrided = true;
        setActive(false);
    }
    public void reset() {
        isOverrided = false;
    }
}