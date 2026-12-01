package space.qouve.services;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.behavior.Behaviors;
import space.qouve.config.Messages;
import space.qouve.config.Settings;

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
            start = LocalTime.parse(Settings.griefStart());
            end = LocalTime.parse(Settings.griefEnd());
            zone = ZoneId.of(Settings.griefTimezone());
        } catch (DateTimeException e) {
            plugin.getLogger().severe("Invalid grief-time config: " + e.getMessage());
            return;
        }

        task = plugin.getServer().getGlobalRegionScheduler()
                .runAtFixedRate(plugin, t -> update(), 1L, Settings.griefCheckIntervalTicks());
    }

    public void reload() {
        if (task != null) task.cancel();
        task = null;
        start();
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
        announce(shouldBeActive);
    }

    private void announce(boolean started) {
        plugin.getServer().sendMessage(started
                ? Messages.get("grief-started", Messages.text("end", end))
                : Messages.get("grief-ended"));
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
        boolean changed = !active;
        isOverrided = true;
        setActive(true);
        if (changed && Settings.announceOverrides()) announce(true);
    }
    public void overrideInactive() {
        boolean changed = active;
        isOverrided = true;
        setActive(false);
        if (changed && Settings.announceOverrides()) announce(false);
    }
    public boolean isActive() {
        return active;
    }
    public boolean isOverrided() {
        return isOverrided;
    }
    public void reset() {
        isOverrided = false;
    }
}