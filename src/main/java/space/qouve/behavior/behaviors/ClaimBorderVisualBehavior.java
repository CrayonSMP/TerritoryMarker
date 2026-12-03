package space.qouve.behavior.behaviors;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.DyedItemColor;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.config.Settings;
import space.qouve.core.Claim;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ClaimBorderVisualBehavior extends AbstractBehavior {
    private final Set<Claim> enabled = ConcurrentHashMap.newKeySet();
    private final Map<Claim, ItemDisplay> displays = new ConcurrentHashMap<>();

    private volatile boolean weak = isGriefTime();

    @Override
    public void onBehaviorEnable(Claim claim) {
        enabled.add(claim);
        ensureSpawned(claim);
    }

    @Override
    public void onConfigReload() {
        new ArrayList<>(enabled).forEach(this::onClaimChange);
    }

    @Override
    public void onClaimChange(Claim claim) {
        onBehaviorDisable(claim);
        onBehaviorEnable(claim);
    }

    @Override
    public void onBehaviorDisable(Claim claim) {
        enabled.remove(claim);
        ItemDisplay display = displays.remove(claim);
        if (display != null) remove(display);
    }

    @EventHandler
    public void onChunkLoad(PlayerChunkLoadEvent event) {
        Chunk chunk = event.getChunk();
        for (Claim claim : enabled) {
            if (claim.getX() >> 4 == chunk.getX() && claim.getZ() >> 4 == chunk.getZ()
                    && claim.getWorld().equals(chunk.getWorld().getName())) {
                ensureSpawned(claim);
            }
        }
    }

    @Override
    public void onGriefStart() {
        setWeak(true);
    }

    @Override
    public void onGriefEnd() {
        setWeak(false);
    }

    private void setWeak(boolean value) {
        this.weak = value;
        for (Map.Entry<Claim, ItemDisplay> entry : displays.entrySet()) {
            refreshItem(entry.getKey(), entry.getValue());
        }
    }

    private void refreshItem(Claim claim, ItemDisplay display) {
        display.getScheduler().run(TerritoryMarker.getInstance(), task -> {
            if (display.isValid()) {
                display.setItemStack(createCubeItem(claim.getColor(), weak));
            }
        }, null);
    }

    private void ensureSpawned(Claim claim) {
        World world = Bukkit.getWorld(claim.getWorld());
        if (world == null) return;

        int chunkX = claim.getX() >> 4;
        int chunkZ = claim.getZ() >> 4;

        Bukkit.getRegionScheduler().run(TerritoryMarker.getInstance(), world, chunkX, chunkZ, task -> {
            if (!enabled.contains(claim)) return;
            if (!world.isChunkLoaded(chunkX, chunkZ)) return;

            ItemDisplay existing = displays.get(claim);
            if (existing != null && existing.isValid()) return;

            displays.put(claim, spawnCube(claim, world));
        });
    }

    private ItemDisplay spawnCube(Claim claim, World world) {
        float offset = Settings.borderOffset();
        float size = 2 * claim.getA() + 1 + 2 * offset;

        Location spawnLoc = new Location(world,
                claim.getX() + 0.5,
                claim.getY() + 0.5 - size / 2.0,
                claim.getZ() + 0.5);

        return world.spawn(spawnLoc, ItemDisplay.class, entity -> {
            entity.setItemStack(createCubeItem(claim.getColor(), weak));
            entity.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            entity.setBillboard(Display.Billboard.FIXED);
            entity.setBrightness(new Display.Brightness(
                    Settings.borderBlockLight(), Settings.borderSkyLight()));
            entity.setTransformation(new Transformation(
                    new Vector3f(0f, size / 2f, 0f),
                    new Quaternionf(),
                    new Vector3f(size, size, size),
                    new Quaternionf()));
            entity.setDisplayWidth(size);
            entity.setDisplayHeight(size);
            entity.setViewRange(Math.max(Settings.borderMinViewRange(),
                    size / Settings.borderViewRangeDivisor()));
            entity.setPersistent(false);
        });
    }

    private void remove(ItemDisplay display) {
        display.getScheduler().run(TerritoryMarker.getInstance(), task -> {
            if (display.isValid()) display.remove();
        }, null);
    }

    private static ItemStack createCubeItem(Color color, boolean weak) {
        ItemStack item = ItemStack.of(Settings.borderMaterial());
        item.setData(DataComponentTypes.ITEM_MODEL, weak ? Settings.borderWeakModel() : Settings.borderModel());
        item.setData(DataComponentTypes.DYED_COLOR, DyedItemColor.dyedItemColor(color));
        return item;
    }
}