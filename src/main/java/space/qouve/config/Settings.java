package space.qouve.config;

import net.kyori.adventure.key.Key;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import space.qouve.TerritoryMarker;
import space.qouve.core.Claim;

import java.util.List;
import java.util.Locale;

public final class Settings {
    private Settings() {}

    private static FileConfiguration cfg() {
        return TerritoryMarker.getInstance().getConfig();
    }

    public static String message(String key) {
        return cfg().getString("messages." + key, key);
    }

    public static long autoSaveMinutes() {
        return Math.max(1, cfg().getLong("auto-save-minutes", 5));
    }

    public static String griefStart() {
        return cfg().getString("grief-time.start", "18:00");
    }

    public static String griefEnd() {
        return cfg().getString("grief-time.end", "20:00");
    }

    public static String griefTimezone() {
        return cfg().getString("grief-time.timezone", "Europe/Berlin");
    }

    public static long griefCheckIntervalTicks() {
        return Math.max(1, cfg().getLong("grief-time.check-interval-ticks", 20));
    }

    public static boolean announceOverrides() {
        return cfg().getBoolean("grief-time.announce-overrides", false);
    }

    public static int defaultRadius() {
        return cfg().getInt("claims.default-radius", 17);
    }

    public static int minRadius() {
        return cfg().getInt("claims.min-radius", 1);
    }

    public static int maxRadius() {
        return cfg().getInt("claims.max-radius", 256);
    }

    public static Color defaultColor() {
        String hex = cfg().getString("claims.default-color", "#00E5FF");
        String digits = hex.startsWith("#") ? hex.substring(1) : hex;
        if (!digits.matches("[0-9a-fA-F]{6}")) return Color.fromRGB(Claim.DEFAULT_COLOR);
        return Color.fromRGB(Integer.parseInt(digits, 16));
    }

    public static List<String> defaultBehaviors() {
        return cfg().getStringList("claims.default-behaviors");
    }

    public static String behaviorValue(String behavior, String key, String fallback) {
        return cfg().getString("behaviors." + behavior + "." + key, fallback);
    }

    public static List<String> colorSuggestions() {
        return cfg().getStringList("claims.color-suggestions");
    }

    public static boolean opsBypass() {
        return cfg().getBoolean("protection.ops-bypass", true);
    }

    public static int slowGriefBreakTicks() {
        return Math.max(1, cfg().getInt("slow-grief.break-ticks", 200));
    }

    public static double slowGriefRangeMargin() {
        return cfg().getDouble("slow-grief.range-margin", 1.0);
    }

    public static boolean slowGriefSurvivalOnly() {
        return cfg().getBoolean("slow-grief.survival-only", true);
    }

    public static long slowGriefWatcherIntervalTicks() {
        return Math.max(1, cfg().getLong("slow-grief.watcher-interval-ticks", 20));
    }

    public static Material borderMaterial() {
        Material material = Material.matchMaterial(cfg().getString("border.material", "PAPER"));
        return material != null ? material : Material.PAPER;
    }

    public static Key borderModel() {
        return Key.key(cfg().getString("border.model", "forcefield:forcefield_cube"));
    }

    public static Key borderWeakModel() {
        return Key.key(cfg().getString("border.weak-model", "forcefield:forcefield_cube_weak"));
    }

    public static float borderOffset() {
        return (float) cfg().getDouble("border.offset", 0.01);
    }

    public static float borderMinViewRange() {
        return (float) cfg().getDouble("border.min-view-range", 8.0);
    }

    public static float borderViewRangeDivisor() {
        float divisor = (float) cfg().getDouble("border.view-range-divisor", 8.0);
        return divisor <= 0 ? 8f : divisor;
    }

    public static int borderBlockLight() {
        return Math.clamp(cfg().getInt("border.block-light", 15), 0, 15);
    }

    public static int borderSkyLight() {
        return Math.clamp(cfg().getInt("border.sky-light", 15), 0, 15);
    }

    public static double tntGriefBlockChance() {
        return Math.clamp(cfg().getDouble("tnt-protection.grief-block-chance", 0.15), 0, 1);
    }

    public static double tntGriefDamageFactor() {
        return Math.clamp(cfg().getDouble("tnt-protection.grief-damage-factor", 0.2), 0, 1);
    }

    public static boolean tntBlockPistons() {
        return cfg().getBoolean("tnt-protection.block-pistons", true);
    }
}
