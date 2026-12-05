package space.qouve.behavior.behaviors.protection.entity;

import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.core.ClaimPermission;

public class PlayerEntityHitBehavior extends AbstractBehavior {

    @EventHandler
    public void onPlayerHit(PrePlayerAttackEntityEvent event) {
        if (isGriefTime()) return;

        Entity attacked = event.getAttacked();

        if (attacked instanceof Player) return;

        boolean isProtectedEntity = !(attacked instanceof Enemy)
                || attacked.getVehicle() instanceof Vehicle
                || attacked.customName() != null;

        if (isProtectedEntity) {
            protect(event, event.getPlayer(), attacked.getLocation(), ClaimPermission.ENTITY_ATTACK);
        }
    }
}

