package space.qouve.behavior.behaviors;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.config.Settings;
import space.qouve.core.Claim;
import space.qouve.core.ClaimPermission;
import space.qouve.utils.MathUtil;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class TntProtectionBehavior extends AbstractBehavior {

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        Entity tnt = event.getEntity();
        if (!isTnt(tnt)) return;

        event.blockList().removeIf(block -> claimsAt(block.getLocation()).anyMatch(claim ->
                !isAllowed(claim, tnt)
                        && (!isGriefTime() || ThreadLocalRandom.current().nextDouble() >= Settings.tntGriefBlockChance())));
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Entity tnt = event.getDamager();
        if (!isTnt(tnt)) return;
        if (claimsAt(event.getEntity().getLocation()).allMatch(claim -> isAllowed(claim, tnt))) return;

        if (isGriefTime()) event.setDamage(event.getDamage() * Settings.tntGriefDamageFactor());
        else event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if (!Settings.tntBlockPistons()) return;
        BlockFace move = facing(event.getBlock());
        List<Block> piston = List.of(event.getBlock());

        if (activeClaims().anyMatch(claim -> crossesBorder(claim, event.getBlocks(), move)
                || crossesBorder(claim, piston, move))) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        if (!Settings.tntBlockPistons()) return;
        BlockFace move = facing(event.getBlock()).getOppositeFace();

        if (activeClaims().anyMatch(claim -> crossesBorder(claim, event.getBlocks(), move))) {
            event.setCancelled(true);
        }
    }

    private boolean crossesBorder(Claim claim, List<Block> blocks, BlockFace move) {
        return entersClaim(claim, blocks, move) || exitClaim(claim, blocks, move);
    }

    private boolean isTnt(Entity entity) {
        return entity instanceof TNTPrimed || entity instanceof ExplosiveMinecart;
    }

    private boolean entersClaim(Claim claim, List<Block> blocks, BlockFace move) {
        return blocks.stream().anyMatch(block ->
                !MathUtil.isInClaim(claim, block.getLocation())
                        && MathUtil.isInClaim(claim, block.getRelative(move).getLocation()));
    }

    private boolean exitClaim(Claim claim, List<Block> blocks, BlockFace move) {
        return blocks.stream().anyMatch(block ->
                MathUtil.isInClaim(claim, block.getLocation())
                        && !MathUtil.isInClaim(claim, block.getRelative(move).getLocation()));
    }

    private BlockFace facing(Block piston) {
        return ((Directional) piston.getBlockData()).getFacing();
    }

    private boolean isAllowed(Claim claim, Entity tnt) {
        if (tnt instanceof TNTPrimed primed && primed.getSource() instanceof Player player) {
            return isTrusted(claim, player);
        }
        Location origin = tnt.getOrigin();
        return origin != null && MathUtil.isInClaim(claim, origin);
    }

    private boolean isTrusted(Claim claim, Player player) {
        return claim.hasPermission(player.getUniqueId(), ClaimPermission.TNT)
                || bypasses(player)
                || player.hasPermission("territorymarker.bypass.tnt");
    }
}