package space.qouve.behavior.behaviors.protection.block;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.core.ClaimPermission;

public class BlockBreakBehavior extends AbstractBehavior {

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (isGriefTime()) return;
        protect(event, event.getPlayer(), event.getBlock().getLocation(), ClaimPermission.BLOCK_BREAK);
    }

    @EventHandler
    public void onPlayerBucketFillEvent(PlayerBucketFillEvent event) {
        if (isGriefTime()) return;
        protect(event, event.getPlayer(), event.getBlock().getLocation(), ClaimPermission.BLOCK_BREAK);
    }
}
