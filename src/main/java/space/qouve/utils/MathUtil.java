package space.qouve.utils;

import org.bukkit.Location;
import org.bukkit.World;
import space.qouve.core.Claim;

public class MathUtil {
    public static boolean isInClaim(Claim claim, Location location) {
        return location.getWorld().getName().equals(claim.getWorld())
                && inClaim(claim, location.x(), location.y(), location.z());
    }

    public static boolean isInClaim(Claim claim, World world, double x, double y, double z) {
        return world.getName().equals(claim.getWorld()) && inClaim(claim, x, y, z);
    }

    // formel: max( |x − claimX| , |y − claimY| , |z − claimZ| ) ≤ a
    private static boolean inClaim(Claim claim, double x, double y, double z) {
        double dx = Math.abs(Math.floor(x) - claim.getX());
        double dy = Math.abs(Math.floor(y) - claim.getY());
        double dz = Math.abs(Math.floor(z) - claim.getZ());

        return Math.max(dx, Math.max(dy, dz)) <= claim.getA();
    }


}