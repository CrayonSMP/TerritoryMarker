package space.qouve.core;

public enum ClaimPermission {
    BLOCK_BREAK("Block Break", "Allows/Disallows the user to break blocks.", true),
    BLOCK_PLACE("Block Place", "Allows/Disallows the user to place blocks.", true),
    BLOCK_INTERACT("Block Interact", "Allows/Disallows the user to interact with blocks.", true),
    TNT("TNT", "Allows/Disallows the user to damage the claim with TNT.", true),
    ENTITY_ATTACK("Entity Attack", "Allows/Disallows the user to damage entities.", true),
    ENTITY_INTERACT("Entity Interact", "Allows/Disallows the user to interact with entities.", true);

    private final String displayName;
    private final String description;
    private final boolean isDefault;

    ClaimPermission(String displayName, String description) {
        this(displayName, description, false);
    }

    ClaimPermission(String displayName, String description, boolean isDefault) {
        this.displayName = displayName;
        this.description = description;
        this.isDefault = isDefault;
    }

    public boolean isDefault() { return isDefault; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
}