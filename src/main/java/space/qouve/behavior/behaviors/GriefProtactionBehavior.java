package space.qouve.behavior.behaviors;

import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.core.Claim;
import space.qouve.core.ClaimPermission;

public class GriefProtactionBehavior extends AbstractBehavior {
    @Override
    public void onBlockBreak(Claim claim, BlockBreakEvent event) {
        if (claim.hasPermission(event.getPlayer().getUniqueId(), ClaimPermission.BLOCK_BREAK) || event.getPlayer().isOp()) return;
        event.setCancelled(true);
    }

    @Override
    public void onBlockPlace(Claim claim, BlockPlaceEvent event) {
        if (claim.hasPermission(event.getPlayer().getUniqueId(), ClaimPermission.BLOCK_PLACE) || event.getPlayer().isOp()) return;
        event.setCancelled(true);
    }
}
