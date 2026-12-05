package space.qouve.behavior.behaviors.protection.block;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.util.RayTraceResult;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.config.Settings;
import space.qouve.core.Claim;
import space.qouve.core.ClaimPermission;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SlowGriefBehavior extends AbstractBehavior {

    private final Set<Claim> claims = ConcurrentHashMap.newKeySet();
    private final Map<UUID, ScheduledTask> tasks = new ConcurrentHashMap<>();
    private ScheduledTask watcher;

    @Override
    public void onBehaviorEnable(Claim claim) {
        claims.add(claim);
        startWatcher();
    }

    @Override
    public void onBehaviorDisable(Claim claim) {
        claims.remove(claim);
    }

    @Override
    public void onConfigReload() {
        synchronized (this) {
            if (watcher != null) watcher.cancel();
            watcher = null;
        }
        if (!claims.isEmpty()) startWatcher();
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockDamage(BlockDamageEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        if (!isProtected(player, block) || !apply(player, block)) return;
        if (event.getInstaBreak()) event.setCancelled(true);
    }

    private synchronized void startWatcher() {
        if (watcher != null && !watcher.isCancelled()) return;

        TerritoryMarker plugin = TerritoryMarker.getInstance();
        watcher = Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, global -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                UUID uuid = player.getUniqueId();
                tasks.computeIfAbsent(uuid, id -> player.getScheduler().runAtFixedRate(
                        plugin,
                        t -> update(player),
                        () -> tasks.remove(id),
                        1L, 1L));
            }
        }, 1L, Settings.slowGriefWatcherIntervalTicks());
    }

    private void update(Player player) {
        Block block = getTarget(player);
        if (block == null || !isProtected(player, block) || !apply(player, block)) {
            reset(player);
        }
    }

    private Block getTarget(Player player) {
        if (!isGriefTime()) return null;
        if (Settings.slowGriefSurvivalOnly() && player.getGameMode() != GameMode.SURVIVAL) return null;

        AttributeInstance reach = player.getAttribute(Attribute.BLOCK_INTERACTION_RANGE);
        double range = (reach != null ? reach.getValue() : 4.5) + Settings.slowGriefRangeMargin();

        Location eye = player.getEyeLocation();
        if (claims.stream().noneMatch(claim -> isNear(claim, eye, range))) return null;

        RayTraceResult result = player.rayTraceBlocks(range);
        return result != null ? result.getHitBlock() : null;
    }

    private boolean isProtected(Player player, Block block) {
        if (!isGriefTime() || bypasses(player)) return false;

        UUID uuid = player.getUniqueId();
        return claims.stream().anyMatch(claim -> contains(claim, block)
                && !claim.hasPermission(uuid, ClaimPermission.BLOCK_BREAK));
    }

    private static boolean contains(Claim claim, Block block) {
        int a = claim.getA();
        return block.getWorld().getName().equals(claim.getWorld())
                && Math.abs(block.getX() - claim.getX()) <= a
                && Math.abs(block.getY() - claim.getY()) <= a
                && Math.abs(block.getZ() - claim.getZ()) <= a;
    }

    private static boolean isNear(Claim claim, Location eye, double range) {
        double max = claim.getA() + 0.5 + range;
        return eye.getWorld().getName().equals(claim.getWorld())
                && Math.abs(eye.getX() - (claim.getX() + 0.5)) <= max
                && Math.abs(eye.getY() - (claim.getY() + 0.5)) <= max
                && Math.abs(eye.getZ() - (claim.getZ() + 0.5)) <= max;
    }

    private boolean apply(Player player, Block block) {
        AttributeInstance attribute = player.getAttribute(Attribute.BLOCK_BREAK_SPEED);
        if (attribute == null) return false;

        NamespacedKey key = key();
        AttributeModifier old = attribute.getModifier(key);
        double oldFactor = old == null ? 1 : 1 + old.getAmount();

        double baseSpeed = block.getBreakSpeed(player) / oldFactor;
        if (baseSpeed <= 0 || !Double.isFinite(baseSpeed)) return false;

        double factor = (1f / Settings.slowGriefBreakTicks()) / baseSpeed;
        if (old != null && Math.abs(factor / oldFactor - 1) < 0.01) return true;

        attribute.removeModifier(key);
        attribute.addTransientModifier(new AttributeModifier(
                key,
                factor - 1,
                AttributeModifier.Operation.MULTIPLY_SCALAR_1,
                EquipmentSlotGroup.ANY));
        return true;
    }

    private void reset(Player player) {
        AttributeInstance attribute = player.getAttribute(Attribute.BLOCK_BREAK_SPEED);
        if (attribute == null) return;

        NamespacedKey key = key();
        if (attribute.getModifier(key) != null) attribute.removeModifier(key);
    }

    private NamespacedKey key() {
        return new NamespacedKey(TerritoryMarker.getInstance(), "slow_grief");
    }
}