package space.qouve.behavior.behaviors;

import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.config.Messages;
import space.qouve.core.Claim;
import space.qouve.core.ClaimPermission;

public class GriefProtactionBehavior extends AbstractBehavior {
    @Override
    public void onBlockBreak(Claim claim, BlockBreakEvent event) {
        if (claim.hasPermission(event.getPlayer().getUniqueId(), ClaimPermission.BLOCK_BREAK) || bypasses(event.getPlayer())) return;
        event.setCancelled(true);
        Messages.send(event.getPlayer(), "claim-interaction-denied");
    }

    @Override
    public void onBlockPlace(Claim claim, BlockPlaceEvent event) {
        if (claim.hasPermission(event.getPlayer().getUniqueId(), ClaimPermission.BLOCK_PLACE) || bypasses(event.getPlayer())) return;
        event.setCancelled(true);
        Messages.send(event.getPlayer(), "claim-interaction-denied");
    }
}
