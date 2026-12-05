package space.qouve.behavior.behaviors.protection.block;

import org.bukkit.block.BlockState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.core.ClaimPermission;

public class SpawnProtectionBehavior extends AbstractBehavior {

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        protect(event, event.getPlayer(), event.getBlock().getLocation(), ClaimPermission.BLOCK_BREAK);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        protect(event, event.getPlayer(), event.getBlock().getLocation(), ClaimPermission.BLOCK_PLACE);

        if (event instanceof BlockMultiPlaceEvent multi) {
            for (BlockState state : multi.getReplacedBlockStates()) {
                if (event.isCancelled()) return;
                protect(event, event.getPlayer(), state.getLocation(), ClaimPermission.BLOCK_PLACE);
            }
        }
    }
}
