package space.qouve.behavior;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Listener;
import space.qouve.TerritoryMarker;
import space.qouve.config.Messages;
import space.qouve.config.Settings;
import space.qouve.core.Claim;
import space.qouve.core.ClaimPermission;
import space.qouve.services.ClaimService;

import java.util.stream.Stream;

public abstract class AbstractBehavior implements Listener {
    private static volatile boolean griefTime = false;
    private static ClaimService claimService;

    public static void setGriefTime(boolean value) { griefTime = value; }
    protected boolean isGriefTime() { return griefTime; }
    public static void setClaimService(ClaimService value) { claimService = value; }
    protected ClaimService getClaimService() { return claimService; }
    protected boolean bypasses(Player player) { return Settings.opsBypass() && player.isOp(); }

    protected boolean isActiveIn(Claim claim) { return claim.getBehaviors().contains(this); }

    protected Stream<Claim> activeClaims() {
        return TerritoryMarker.claims.stream().filter(this::isActiveIn);
    }

    protected Stream<Claim> claimsAt(Location location) {
        return getClaimService().findAt(location).stream().filter(this::isActiveIn);
    }



    protected void protect(Cancellable event, Player player, Location location, ClaimPermission permission) {
        if (bypasses(player)) return;
        if (claimsAt(location).allMatch(claim -> claim.hasPermission(player.getUniqueId(), permission))) return;

        event.setCancelled(true);
        Messages.send(player, "claim-interaction-denied");
    }

    public int priority() { return 0; }

    public void onBehaviorEnable(Claim claim) {}
    public void onBehaviorDisable(Claim claim) {}
    public void onClaimChange(Claim claim) {}
    public void onConfigReload() {}

    public void onGriefStart() {}
    public void onGriefEnd() {}
}
