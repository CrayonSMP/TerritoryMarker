package space.qouve.behavior.behaviors;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.minecart.ExplosiveMinecart;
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

    @Override
    public void onEntityExplode(Claim claim, EntityExplodeEvent event) {
        if (!isTnt(event.getEntity()) || isAllowed(claim, event.getEntity())) return;

        event.blockList().removeIf(block ->
                MathUtil.isInClaim(claim, block.getLocation())
                        && (!isGriefTime() || ThreadLocalRandom.current().nextDouble() >= Settings.tntGriefBlockChance()));
    }

    @Override
    public void onEntityDamageByEntity(Claim claim, EntityDamageByEntityEvent event) {
        if (!isTnt(event.getDamager()) || isAllowed(claim, event.getDamager())) return;

        if (isGriefTime()) event.setDamage(event.getDamage() * Settings.tntGriefDamageFactor());
        else event.setCancelled(true);
    }

    @Override
    public void onPistonExtend(Claim claim, BlockPistonExtendEvent event) {
        BlockFace move = facing(event.getBlock());
        if (entersClaim(claim, event.getBlocks(), move)
                || entersClaim(claim, List.of(event.getBlock()), move) ||
                exitClaim(claim, event.getBlocks(), move)
                || exitClaim(claim, List.of(event.getBlock()), move)) {
            event.setCancelled(true);
        }
    }

    @Override
    public void onPistonRetract(Claim claim, BlockPistonRetractEvent event) {
        if (!Settings.tntBlockPistons()) return;
        BlockFace move = facing(event.getBlock()).getOppositeFace();
        if (entersClaim(claim, event.getBlocks(), move) || exitClaim(claim, event.getBlocks(), move)) {
            event.setCancelled(true);
        }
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