package space.qouve.behavior;

import space.qouve.behavior.behaviors.ClaimBorderVisualBehavior;
import space.qouve.behavior.behaviors.GriefProtactionBehavior;
import space.qouve.behavior.behaviors.SlowGriefBehavior;
import space.qouve.behavior.behaviors.blocks.BlockBreakBehavior;
import space.qouve.behavior.behaviors.blocks.BlockPlaceBehavior;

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
    GRIEF_PROTECTION(new GriefProtactionBehavior(),
            "territorymarker.behavior.griefprotection",
            "Grief Protection",
            "Protects the claim from being attacked during grief time."),
    CLAIM_BORDER_VISUAL(new ClaimBorderVisualBehavior(),
            "territorymarker.behavior.claimbordervisual",
            "Claim Border",
            "Shows a visual border around the claimed area.");

    private final AbstractBehavior behavior;
    private final String permission;
    private final String displayName;
    private final String description;

    Behaviors(AbstractBehavior behavior, String permission, String displayName, String description) {
        this.behavior = behavior;
        this.permission = permission;
        this.displayName = displayName;
        this.description = description;
    }

    public AbstractBehavior get() { return behavior; }
    public String getPermission() { return permission; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }

    public static Behaviors byName(String name) {
        for (Behaviors entry : values()) {
            if (entry.name().equals(name)) return entry;
        }
        return null;
    }
}