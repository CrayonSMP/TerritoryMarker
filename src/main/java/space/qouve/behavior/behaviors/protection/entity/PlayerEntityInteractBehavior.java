package space.qouve.behavior.behaviors.protection.entity;

import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerBucketEntityEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.core.ClaimPermission;

public class PlayerEntityInteractBehavior extends AbstractBehavior {
    @EventHandler
    public void onInteract(PlayerInteractEntityEvent event) {
        if (isGriefTime()) return;
        protect(event, event.getPlayer(), event.getRightClicked().getLocation(), ClaimPermission.ENTITY_INTERACT);
    }

    @EventHandler
    public void onBucketEntityEvent(PlayerBucketEntityEvent event) {
        if (isGriefTime()) return;

        protect(event, event.getPlayer(), event.getEntity().getLocation(), ClaimPermission.ENTITY_INTERACT);
    }
}
