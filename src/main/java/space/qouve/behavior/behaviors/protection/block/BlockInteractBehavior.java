package space.qouve.behavior.behaviors.protection.block;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.core.ClaimPermission;

public class BlockInteractBehavior extends AbstractBehavior {

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBlockInteraction(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (isGriefTime()) return;

        protect(event, event.getPlayer(), event.getClickedBlock().getLocation(), ClaimPermission.BLOCK_INTERACT);
    }
}
