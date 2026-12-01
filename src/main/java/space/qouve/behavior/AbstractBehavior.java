package space.qouve.behavior;

import org.bukkit.entity.Player;
import space.qouve.config.Settings;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageAbortEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockPlaceEvent;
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
    public void onBlockBreak(Claim claim, BlockBreakEvent event) {}
    public void onBlockPlace(Claim claim, BlockPlaceEvent event) {}
    public void onBlockDamage(Claim claim, BlockDamageEvent event) {}
    public void onBlockDamageAbort(Claim claim, BlockDamageAbortEvent event) {}
    // Events End

    public void onGriefStart() {}
    public void onGriefEnd() {}
}