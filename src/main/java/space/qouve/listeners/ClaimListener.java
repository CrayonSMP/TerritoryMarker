package space.qouve.listeners;

import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import io.papermc.paper.event.packet.PlayerChunkUnloadEvent;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.VehicleDamageEvent;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import org.bukkit.event.world.StructureGrowEvent;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.core.Claim;
import space.qouve.utils.MathUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class ClaimListener implements Listener {

    // ---------- Blöcke durch Spieler ----------

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        dispatch(event.getBlock(), (b, claim) -> b.onBlockBreak(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        dispatch(event.getBlock(), (b, claim) -> b.onBlockPlace(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockDamage(BlockDamageEvent event) {
        dispatch(event.getBlock(), (b, claim) -> b.onBlockDamage(claim, event));
    }

    @EventHandler
    public void onBlockDamageAbort(BlockDamageAbortEvent event) {
        dispatch(event.getBlock(), (b, claim) -> b.onBlockDamageAbort(claim, event));
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || event.useInteractedBlock() == Event.Result.DENY) return;
        dispatch(List.of(block.getLocation(), block.getRelative(event.getBlockFace()).getLocation()),
                (b, claim) -> b.onPlayerInteract(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        dispatch(event.getBlock(), (b, claim) -> b.onBucketEmpty(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBucketFill(PlayerBucketFillEvent event) {
        dispatch(event.getBlock(), (b, claim) -> b.onBucketFill(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onSignChange(SignChangeEvent event) {
        dispatch(event.getBlock(), (b, claim) -> b.onSignChange(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onTakeLecternBook(PlayerTakeLecternBookEvent event) {
        dispatch(event.getLectern().getLocation(), (b, claim) -> b.onTakeLecternBook(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockFertilize(BlockFertilizeEvent event) {
        List<Location> locations = stateLocations(event.getBlocks());
        locations.add(event.getBlock().getLocation());
        dispatch(locations, (b, claim) -> b.onBlockFertilize(claim, event));
    }

    // ---------- Umgebung ----------

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        List<Location> locations = blockLocations(event.blockList());
        locations.add(event.getLocation());
        dispatch(locations, (b, claim) -> b.onEntityExplode(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        List<Location> locations = blockLocations(event.blockList());
        locations.add(event.getBlock().getLocation());
        dispatch(locations, (b, claim) -> b.onBlockExplode(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockIgnite(BlockIgniteEvent event) {
        dispatch(event.getBlock(), (b, claim) -> b.onBlockIgnite(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBurn(BlockBurnEvent event) {
        dispatch(event.getBlock(), (b, claim) -> b.onBlockBurn(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockSpread(BlockSpreadEvent event) {
        dispatch(List.of(event.getSource().getLocation(), event.getBlock().getLocation()),
                (b, claim) -> b.onBlockSpread(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onLiquidFlow(BlockFromToEvent event) {
        dispatch(List.of(event.getBlock().getLocation(), event.getToBlock().getLocation()),
                (b, claim) -> b.onLiquidFlow(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        BlockFace direction = event.getDirection();
        List<Location> locations = blockLocations(event.getBlocks());
        event.getBlocks().forEach(block -> locations.add(block.getRelative(direction).getLocation()));
        locations.add(event.getBlock().getLocation());
        locations.add(event.getBlock().getRelative(direction).getLocation());
        dispatch(locations, (b, claim) -> b.onPistonExtend(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        BlockFace direction = event.getDirection();
        List<Location> locations = blockLocations(event.getBlocks());
        event.getBlocks().forEach(block -> {
            locations.add(block.getRelative(direction).getLocation());
            locations.add(block.getRelative(direction.getOppositeFace()).getLocation());
        });
        locations.add(event.getBlock().getLocation());
        dispatch(locations, (b, claim) -> b.onPistonRetract(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockDispense(BlockDispenseEvent event) {
        Block block = event.getBlock();
        List<Location> locations = new ArrayList<>();
        locations.add(block.getLocation());
        if (block.getBlockData() instanceof org.bukkit.block.data.Directional directional) {
            locations.add(block.getRelative(directional.getFacing()).getLocation());
        }
        dispatch(locations, (b, claim) -> b.onBlockDispense(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onStructureGrow(StructureGrowEvent event) {
        List<Location> locations = stateLocations(event.getBlocks());
        locations.add(event.getLocation());
        dispatch(locations, (b, claim) -> b.onStructureGrow(claim, event));
    }

    // Feuert bei Hoppern sehr oft
    @EventHandler(ignoreCancelled = true)
    public void onInventoryMoveItem(InventoryMoveItemEvent event) {
        List<Location> locations = new ArrayList<>(2);
        Location source = event.getSource().getLocation();
        Location destination = event.getDestination().getLocation();
        if (source != null) locations.add(source);
        if (destination != null) locations.add(destination);
        dispatch(locations, (b, claim) -> b.onInventoryMoveItem(claim, event));
    }

    // ---------- Entities ----------

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        dispatch(event.getEntity().getLocation(), (b, claim) -> b.onEntityDamageByEntity(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        dispatch(event.getRightClicked().getLocation(), (b, claim) -> b.onInteractEntity(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteractAtEntity(PlayerInteractAtEntityEvent event) {
        dispatch(event.getRightClicked().getLocation(), (b, claim) -> b.onInteractAtEntity(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
        dispatch(event.getRightClicked().getLocation(), (b, claim) -> b.onArmorStandManipulate(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        dispatch(event.getBlock(), (b, claim) -> b.onEntityChangeBlock(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityPlace(EntityPlaceEvent event) {
        dispatch(event.getEntity().getLocation(), (b, claim) -> b.onEntityPlace(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onHangingPlace(HangingPlaceEvent event) {
        dispatch(event.getEntity().getLocation(), (b, claim) -> b.onHangingPlace(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onHangingBreak(HangingBreakEvent event) {
        dispatch(event.getEntity().getLocation(), (b, claim) -> b.onHangingBreak(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onVehicleDamage(VehicleDamageEvent event) {
        dispatch(event.getVehicle().getLocation(), (b, claim) -> b.onVehicleDamage(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onVehicleDestroy(VehicleDestroyEvent event) {
        dispatch(event.getVehicle().getLocation(), (b, claim) -> b.onVehicleDestroy(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent event) {
        Location location;
        if (event.getHitBlock() != null) location = event.getHitBlock().getLocation();
        else if (event.getHitEntity() != null) location = event.getHitEntity().getLocation();
        else location = event.getEntity().getLocation();
        dispatch(location, (b, claim) -> b.onProjectileHit(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        dispatch(event.getLocation(), (b, claim) -> b.onCreatureSpawn(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onShearEntity(PlayerShearEntityEvent event) {
        dispatch(event.getEntity().getLocation(), (b, claim) -> b.onShearEntity(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onLeashEntity(PlayerLeashEntityEvent event) {
        dispatch(event.getEntity().getLocation(), (b, claim) -> b.onLeashEntity(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBucketEntity(PlayerBucketEntityEvent event) {
        dispatch(event.getEntity().getLocation(), (b, claim) -> b.onBucketEntity(claim, event));
    }

    // ---------- Items ----------

    @EventHandler(ignoreCancelled = true)
    public void onItemDrop(PlayerDropItemEvent event) {
        dispatch(event.getItemDrop().getLocation(), (b, claim) -> b.onItemDrop(claim, event));
    }

    @EventHandler(ignoreCancelled = true)
    public void onItemPickup(EntityPickupItemEvent event) {
        dispatch(event.getItem().getLocation(), (b, claim) -> b.onItemPickup(claim, event));
    }

    // ---------- Chunks ----------

    @EventHandler
    public void onChunkLoad(PlayerChunkLoadEvent event) {
        dispatchChunk(event.getChunk(), (b, claim) -> b.onChunkLoad(claim, event.getPlayer()));
    }

    @EventHandler
    public void onChunkUnload(PlayerChunkUnloadEvent event) {
        dispatchChunk(event.getChunk(), (b, claim) -> b.onChunkUnload(claim, event.getPlayer()));
    }

    // ---------- Dispatch ----------

    private void dispatch(Block block, BiConsumer<AbstractBehavior, Claim> action) {
        dispatch(block.getLocation(), action);
    }

    private void dispatch(Location location, BiConsumer<AbstractBehavior, Claim> action) {
        dispatch(List.of(location), action);
    }

    private void dispatch(List<Location> locations, BiConsumer<AbstractBehavior, Claim> action) {
        for (Claim claim : TerritoryMarker.claims) {
            if (locations.stream().noneMatch(location -> MathUtil.isInClaim(claim, location))) continue;
            claim.getBehaviors().forEach(behavior -> action.accept(behavior, claim));
        }
    }

    private void dispatchChunk(Chunk chunk, BiConsumer<AbstractBehavior, Claim> action) {
        for (Claim claim : TerritoryMarker.claims) {
            if (claim.getX() >> 4 != chunk.getX() || claim.getZ() >> 4 != chunk.getZ()) continue;
            if (!claim.getWorld().equals(chunk.getWorld().getName())) continue;
            claim.getBehaviors().forEach(behavior -> action.accept(behavior, claim));
        }
    }

    private static List<Location> blockLocations(List<Block> blocks) {
        List<Location> locations = new ArrayList<>(blocks.size() + 2);
        blocks.forEach(block -> locations.add(block.getLocation()));
        return locations;
    }

    private static List<Location> stateLocations(List<BlockState> states) {
        List<Location> locations = new ArrayList<>(states.size() + 1);
        states.forEach(state -> locations.add(state.getLocation()));
        return locations;
    }
}