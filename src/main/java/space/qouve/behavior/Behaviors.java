package space.qouve.behavior;

import space.qouve.behavior.behaviors.ClaimBorderVisualBehavior;
import space.qouve.behavior.behaviors.SlowGriefBehavior;
import space.qouve.behavior.behaviors.blocks.BlockBreakBehavior;
import space.qouve.behavior.behaviors.blocks.BlockPlaceBehavior;

public enum Behaviors {
    BLOCK_BREAK(new BlockBreakBehavior()),
    BLOCK_PLACE(new BlockPlaceBehavior()),
    SLOW_GRIEF(new SlowGriefBehavior()),
    CLAIM_BORDER_VISUAL(new ClaimBorderVisualBehavior());

    private final AbstractBehavior behavior;

    Behaviors(AbstractBehavior behavior) {
        this.behavior = behavior;
    }

    public AbstractBehavior get() { return behavior; }

    public static Behaviors byName(String name) {
        for (Behaviors entry : values()) {
            if (entry.name().equals(name)) return entry;
        }
        return null;
    }
}