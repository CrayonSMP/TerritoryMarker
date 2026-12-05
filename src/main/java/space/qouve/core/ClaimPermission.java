package space.qouve.core;

// default not set = false.
public enum ClaimPermission {
    BLOCK_BREAK("Block_Break", "Allows/Disallow the user to beak blocks.", true),
    BLOCK_PLACE("Block_Place", "Allows/Disallow the user to place blocks.", true),
    BLOCK_INTERACT("Block Interact", "Allows/Disallow the user to interact blocks.", true),
    TNT("TNT", "Allows/Disallow the user to damage the claim with TNT.", true),
    ENTITY_ATTACK("Entity Attack", "Allows/Disallow the user to damage enitys.", true),
    ENTITY_INTERACT("Entity Attack", "Allows/Disallow the user to damage enitys.", true);

    private final String displayName;
    private final String description;
    private final boolean isDefault;
    ClaimPermission(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
        this.isDefault = false;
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
