package space.qouve.behavior;

import org.bukkit.entity.Player;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.VehicleDamageEvent;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import org.bukkit.event.world.StructureGrowEvent;
import space.qouve.config.Settings;
import space.qouve.core.Claim;

public abstract class AbstractBehavior {
    private static volatile boolean griefTime = false;

    public static void setGriefTime(boolean value) { griefTime = value; }
    protected boolean isGriefTime() { return griefTime; }
    protected boolean bypasses(Player player) { return Settings.opsBypass() && player.isOp(); }

    public int priority() { return 0; }

    public void onBehaviorEnable(Claim claim) {}
    public void onBehaviorDisable(Claim claim) {}
    public void onClaimChange(Claim claim) {}
    public void onConfigReload() {}

    public void onChunkLoad(Claim claim, Player player) {}
    public void onChunkUnload(Claim claim, Player player) {}

    // Events start

    // Blöcke durch Spieler
    public void onBlockBreak(Claim claim, BlockBreakEvent event) {}
    public void onBlockPlace(Claim claim, BlockPlaceEvent event) {}
    public void onBlockDamage(Claim claim, BlockDamageEvent event) {}
    public void onBlockDamageAbort(Claim claim, BlockDamageAbortEvent event) {}
    public void onPlayerInteract(Claim claim, PlayerInteractEvent event) {}
    public void onBucketEmpty(Claim claim, PlayerBucketEmptyEvent event) {}
    public void onBucketFill(Claim claim, PlayerBucketFillEvent event) {}
    public void onSignChange(Claim claim, SignChangeEvent event) {}
    public void onTakeLecternBook(Claim claim, PlayerTakeLecternBookEvent event) {}
    public void onBlockFertilize(Claim claim, BlockFertilizeEvent event) {}

    // Umgebung
    public void onEntityExplode(Claim claim, EntityExplodeEvent event) {}
    public void onBlockExplode(Claim claim, BlockExplodeEvent event) {}
    public void onBlockIgnite(Claim claim, BlockIgniteEvent event) {}
    public void onBlockBurn(Claim claim, BlockBurnEvent event) {}
    public void onBlockSpread(Claim claim, BlockSpreadEvent event) {}
    public void onLiquidFlow(Claim claim, BlockFromToEvent event) {}
    public void onPistonExtend(Claim claim, BlockPistonExtendEvent event) {}
    public void onPistonRetract(Claim claim, BlockPistonRetractEvent event) {}
    public void onBlockDispense(Claim claim, BlockDispenseEvent event) {}
    public void onStructureGrow(Claim claim, StructureGrowEvent event) {}
    public void onInventoryMoveItem(Claim claim, InventoryMoveItemEvent event) {}

    // Entities
    public void onEntityDamageByEntity(Claim claim, EntityDamageByEntityEvent event) {}
    public void onInteractEntity(Claim claim, PlayerInteractEntityEvent event) {}
    public void onInteractAtEntity(Claim claim, PlayerInteractAtEntityEvent event) {}
    public void onArmorStandManipulate(Claim claim, PlayerArmorStandManipulateEvent event) {}
    public void onEntityChangeBlock(Claim claim, EntityChangeBlockEvent event) {}
    public void onEntityPlace(Claim claim, EntityPlaceEvent event) {}
    public void onHangingPlace(Claim claim, HangingPlaceEvent event) {}
    public void onHangingBreak(Claim claim, HangingBreakEvent event) {}
    public void onVehicleDamage(Claim claim, VehicleDamageEvent event) {}
    public void onVehicleDestroy(Claim claim, VehicleDestroyEvent event) {}
    public void onProjectileHit(Claim claim, ProjectileHitEvent event) {}
    public void onCreatureSpawn(Claim claim, CreatureSpawnEvent event) {}
    public void onShearEntity(Claim claim, PlayerShearEntityEvent event) {}
    public void onLeashEntity(Claim claim, PlayerLeashEntityEvent event) {}
    public void onBucketEntity(Claim claim, PlayerBucketEntityEvent event) {}

    // Items
    public void onItemDrop(Claim claim, PlayerDropItemEvent event) {}
    public void onItemPickup(Claim claim, EntityPickupItemEvent event) {}
    // Events End

    public void onGriefStart() {}
    public void onGriefEnd() {}
}