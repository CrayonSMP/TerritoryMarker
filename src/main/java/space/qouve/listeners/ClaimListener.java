package space.qouve.listeners;

import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageAbortEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.core.Claim;
import space.qouve.utils.MathUtil;

import java.util.function.BiConsumer;

public class ClaimListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        dispatch(event.getBlock(), (behavior, claim) -> behavior.onBlockBreak(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        dispatch(event.getBlock(), (behavior, claim) -> behavior.onBlockPlace(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockDamage(BlockDamageEvent event) {
        dispatch(event.getBlock(), (behavior, claim) -> behavior.onBlockDamage(claim, event));
    }

    @EventHandler
    public void onBlockDamageAbort(BlockDamageAbortEvent event) {
        dispatch(event.getBlock(), (behavior, claim) -> behavior.onBlockDamageAbort(claim, event));
    }

    private void dispatch(Block block, BiConsumer<AbstractBehavior, Claim> action) {
        for (Claim claim : TerritoryMarker.claims) {
            if (!MathUtil.isInClaim(claim, block.getLocation())) continue;
            claim.getBehaviors().forEach(behavior -> action.accept(behavior, claim));
        }
    }
}