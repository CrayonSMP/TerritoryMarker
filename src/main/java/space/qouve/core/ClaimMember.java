package space.qouve.core;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public class ClaimMember {
    private final UUID user;
    private final Map<ClaimPermission, Boolean> permissions = new EnumMap<>(ClaimPermission.class);

    public ClaimMember(UUID user) {
        this.user = user;
        for (ClaimPermission permission : ClaimPermission.values()) {
            permissions.put(permission, permission.isDefault());
        }
    }

    public UUID getUser() { return user; }

    public boolean hasPermission(ClaimPermission permission) {
        return permissions.getOrDefault(permission, false);
    }

    public void setPermission(ClaimPermission permission, boolean value) {
        permissions.put(permission, value);
    }
}