package space.qouve.core;

import java.util.*;

public class ClaimMember {
    private final UUID user;
    private final Map<ClaimPermission, Boolean> permissions = new EnumMap<>(ClaimPermission.class);
    private final List<Integer> groupIds = new ArrayList<>();

    public ClaimMember(UUID user) {
        this.user = user;
        for (ClaimPermission permission : ClaimPermission.values()) {
            permissions.put(permission, permission.isDefault());
        }
    }

    @SuppressWarnings("unused")
    private ClaimMember() {
        this.user = null;
    }

    public UUID getUser() { return user; }

    public boolean hasPermission(ClaimPermission permission) {
        return permissions.getOrDefault(permission, permission.isDefault());
    }

    public void setPermission(ClaimPermission permission, boolean value) {
        permissions.put(permission, value);
    }

    public List<Integer> getGroupIds() {
        return groupIds == null ? List.of() : List.copyOf(groupIds);
    }

    public void addGroup(int groupId) {
        if (!groupIds.contains(groupId)) groupIds.add(groupId);
    }

    public void removeGroup(int groupId) {
        groupIds.remove(Integer.valueOf(groupId));
    }
}