package space.qouve.services;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.Behaviors;
import space.qouve.core.Claim;
import space.qouve.utils.MathUtil;

import java.util.List;
import java.util.Optional;

public final class ClaimService {
    private ClaimService() {}

    public static void createClaim(Player owner, Location loc) {
        createClaim(owner, loc, 17);
    }

    public static void createClaim(Player owner, Location loc, int radius) {
        Claim claim = new Claim(owner.getUniqueId(), loc.getWorld().getName(),
                loc.getBlockX(), loc.getBlockY(), loc.getBlockZ(), radius);

        claim.addBehavior(Behaviors.BLOCK_BREAK);
        claim.addBehavior(Behaviors.BLOCK_PLACE);
        claim.addBehavior(Behaviors.SLOW_GRIEF);
        claim.addBehavior(Behaviors.CLAIM_BORDER_VISUAL);

        TerritoryMarker.claims.add(claim);
        claim.getBehaviors().forEach(behavior -> {
            behavior.onBehaviorEnable(claim);
        });
    }

    public void delete(Claim claim) {
        TerritoryMarker.getInstance().database()
                .run("delete claim #" + claim.getId(), () -> Claim.dao.delete(claim));
    }

    public static Optional<Claim> findById(String input) {
        try {
            int id = Integer.parseInt(input);
            return TerritoryMarker.claims.stream()
                    .filter(claim -> claim.getId() == id)
                    .findFirst();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    public static List<Claim> findAt(Location location) {
        return TerritoryMarker.claims.stream()
                .filter(claim -> MathUtil.isInClaim(claim, location))
                .toList();
    }

    public static List<String> ids() {
        return TerritoryMarker.claims.stream()
                .map(claim -> String.valueOf(claim.getId()))
                .toList();
    }
}