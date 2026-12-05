package space.qouve.behavior;

import space.qouve.behavior.behaviors.ClaimBorderVisualBehavior;
import space.qouve.behavior.behaviors.protection.block.*;
import space.qouve.behavior.behaviors.protection.entity.PlayerEntityHitBehavior;
import space.qouve.behavior.behaviors.protection.entity.PlayerEntityInteractBehavior;
import space.qouve.config.Settings;

public enum Behaviors {
    BLOCK_BREAK_BEHAVIOR(new BlockBreakBehavior(),
            "territorymarker.behavior.blockbreak",
            "Block Break Protection",
            "Prevents players without permission from breaking blocks."),
    BLOCK_PLACE_BEHAVIOR(new BlockPlaceBehavior(),
            "territorymarker.behavior.blockplace",
            "Block Place Protection",
            "Prevents players without permission from placing blocks."),
    BLOCK_INTERACT_BEHAVIOR(new BlockInteractBehavior(),
            "territorymarker.behavior.blockinteract",
            "Block Interact Protection",
            "Prevents players without permission from interacting blocks."),
    SLOW_GRIEF_BEHAVIOR(new SlowGriefBehavior(),
            "territorymarker.behavior.slowgrief",
            "Slow Grief",
            "Makes all blocks take equally long to break during grief time."),
    SPAWN_PROTECTION_BEHAVIOR(new SpawnProtectionBehavior(),
            "territorymarker.behavior.spawnprotection",
            "Spawn Protection",
            "Protects the claim from being attacked, also during grief time."),
    TNT_PROTECTION_BEHAVIOR(new TntProtectionBehavior(),
            "territorymarker.behavior.tntprotection",
            "TnT Protection",
            "Makes TnT weak during grief time."),
    CLAIM_BORDER_VISUAL_BEHAVIOR(new ClaimBorderVisualBehavior(),
            "territorymarker.behavior.claimbordervisual",
            "Claim Border",
            "Shows a visual border around the claimed area."),
    PLAYER_ENTITY_HIT_BEHAVIOR(new PlayerEntityHitBehavior(),
            "territorymarker.behavior.playerentityhit",
            "Entity Hit Protection",
            "Prevents players without permission from attacking passive, named or ridden entities."),
    PLAYER_ENTITY_INTERACT_BEHAVIOR(new PlayerEntityInteractBehavior(),
            "territorymarker.behavior.playerentityinteract",
            "Entity Interact Protection",
            "Prevents players without permission from interacting with entitys on your claim.");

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