package space.qouve.behavior;

import space.qouve.behavior.behaviors.BlockManagementBehavior;
import space.qouve.behavior.behaviors.ClaimBorderVisualBehavior;

public enum Behaviors {
    BLOCK_MANAGEMENT(new BlockManagementBehavior()),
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