package space.qouve.services;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.Behaviors;
import space.qouve.config.Settings;
import space.qouve.core.Claim;
import space.qouve.utils.MathUtil;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

public final class ClaimService {
    private ClaimService() {}

    public static void createClaim(Player owner, Location loc, Consumer<Claim> onCreated) {
        createClaim(owner, loc, Settings.defaultRadius(), onCreated);
    }

    public static void createClaim(Player owner, Location loc, int radius, Consumer<Claim> onCreated) {
        Claim claim = new Claim(owner.getUniqueId(), loc.getWorld().getName(),
                loc.getBlockX(), loc.getBlockY(), loc.getBlockZ(), radius);

        claim.setColor(Settings.defaultColor());
        for (String name : Settings.defaultBehaviors()) {
            Behaviors behavior = Behaviors.byName(name.toUpperCase(Locale.ROOT));
            if (behavior != null) claim.addBehavior(behavior);
        }

        TerritoryMarker.claims.add(claim);
        TerritoryMarker.getInstance().database()
                .run("created claim", () -> onCreated.accept(claim));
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