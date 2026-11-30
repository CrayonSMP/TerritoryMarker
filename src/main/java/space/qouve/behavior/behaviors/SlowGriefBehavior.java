package space.qouve.behavior.behaviors;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageAbortEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.core.Claim;
import space.qouve.core.ClaimPermission;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SlowGriefBehavior extends AbstractBehavior {

    private static final int BREAK_TICKS = 200;
    private static final float TARGET_SPEED = 1f / BREAK_TICKS;

    private final Map<UUID, ScheduledTask> tasks = new HashMap<>();

    @Override
    public void onBlockDamage(Claim claim, BlockDamageEvent event) {
        Player player = event.getPlayer();
        stop(player);

        if (!isGriefTime()) return;
        if (claim.hasPermission(player.getUniqueId(), ClaimPermission.BLOCK_BREAK) || player.isOp()) return;

        Block block = event.getBlock();
        if (!apply(player, block)) return;

        if (event.getInstaBreak()) event.setCancelled(true);

        ScheduledTask task = player.getScheduler().runAtFixedRate(
                TerritoryMarker.getInstance(),
                t -> update(player, block),
                () -> tasks.remove(player.getUniqueId()),
                1L, 1L);
        if (task != null) tasks.put(player.getUniqueId(), task);
    }

    @Override
    public void onBlockDamageAbort(Claim claim, BlockDamageAbortEvent event) {
        stop(event.getPlayer());
    }

    @Override
    public void onBlockBreak(Claim claim, BlockBreakEvent event) {
        stop(event.getPlayer());
    }

    @Override
    public void onGriefEnd() {
        for (UUID uuid : List.copyOf(tasks.keySet())) {
            Player player = TerritoryMarker.getInstance().getServer().getPlayer(uuid);
            if (player != null) stop(player);
        }
        tasks.clear();
    }

    private void update(Player player, Block block) {
        if (block.getType().isAir() || !block.equals(player.getTargetBlockExact(8))) {
            stop(player);
            return;
        }
        if (Math.abs(block.getBreakSpeed(player) - TARGET_SPEED) > TARGET_SPEED * 0.01f) {
            apply(player, block);
        }
    }

    private boolean apply(Player player, Block block) {
        AttributeInstance attribute = player.getAttribute(Attribute.BLOCK_BREAK_SPEED);
        if (attribute == null) return false;

        attribute.removeModifier(key());
        float speed = block.getBreakSpeed(player);
        if (speed <= 0 || !Float.isFinite(speed)) return false;

        attribute.addTransientModifier(new AttributeModifier(
                key(),
                TARGET_SPEED / speed - 1,
                AttributeModifier.Operation.MULTIPLY_SCALAR_1,
                EquipmentSlotGroup.ANY));
        return true;
    }

    private void stop(Player player) {
        ScheduledTask task = tasks.remove(player.getUniqueId());
        if (task != null) task.cancel();

        AttributeInstance attribute = player.getAttribute(Attribute.BLOCK_BREAK_SPEED);
        if (attribute != null) attribute.removeModifier(key());
    }

    private NamespacedKey key() {
        return new NamespacedKey(TerritoryMarker.getInstance(), "slow_grief");
    }
}