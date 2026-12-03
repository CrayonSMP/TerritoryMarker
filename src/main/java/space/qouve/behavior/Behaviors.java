package space.qouve.behavior;

import space.qouve.behavior.behaviors.ClaimBorderVisualBehavior;
import space.qouve.behavior.behaviors.SpawnProtectionBehavior;
import space.qouve.behavior.behaviors.SlowGriefBehavior;
import space.qouve.behavior.behaviors.TntProtectionBehavior;
import space.qouve.behavior.behaviors.blocks.BlockBreakBehavior;
import space.qouve.behavior.behaviors.blocks.BlockPlaceBehavior;
import space.qouve.config.Settings;

public enum Behaviors {
    BLOCK_BREAK(new BlockBreakBehavior(),
            "territorymarker.behavior.blockbreak",
            "Block Break Protection",
            "Prevents players without permission from breaking blocks."),
    BLOCK_PLACE(new BlockPlaceBehavior(),
            "territorymarker.behavior.blockplace",
            "Block Place Protection",
            "Prevents players without permission from placing blocks."),
    SLOW_GRIEF(new SlowGriefBehavior(),
            "territorymarker.behavior.slowgrief",
            "Slow Grief",
            "Makes all blocks take equally long to break during grief time."),
    SPAWN_PROTECTION(new SpawnProtectionBehavior(),
            "territorymarker.behavior.spawnprotection",
            "Spawn Protection",
            "Protects the claim from being attacked, also during grief time."),
    TNT_PROTECTION_BEHAVIOR(new TntProtectionBehavior(),
            "territorymarker.behavior.tntprotection",
            "TnT Protection",
            "Makes TnT weak during grief time and prevents."
            ),
    CLAIM_BORDER_VISUAL(new ClaimBorderVisualBehavior(),
            "territorymarker.behavior.claimbordervisual",
            "Claim Border",
            "Shows a visual border around the claimed area.");

    private final AbstractBehavior behavior;
    private final String defaultPermission;
    private final String defaultDisplayName;
    private final String defaultDescription;

    Behaviors(AbstractBehavior behavior, String permission, String displayName, String description) {
        this.behavior = behavior;
        this.defaultPermission = permission;
        this.defaultDisplayName = displayName;
        this.defaultDescription = description;
    }

    public AbstractBehavior get() { return behavior; }

    public String getPermission() {
        return Settings.behaviorValue(name(), "permission", defaultPermission);
    }

    public String getDisplayName() {
        return Settings.behaviorValue(name(), "display-name", defaultDisplayName);
    }

    public String getDescription() {
        return Settings.behaviorValue(name(), "description", defaultDescription);
    }

    public static Behaviors byName(String name) {
        for (Behaviors entry : values()) {
            if (entry.name().equals(name)) return entry;
        }
        return null;
    }
}