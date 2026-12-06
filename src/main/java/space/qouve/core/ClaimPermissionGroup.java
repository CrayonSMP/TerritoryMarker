package space.qouve.core;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;
import org.bukkit.Bukkit;
import space.qouve.TerritoryMarker;

import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

@DatabaseTable(tableName = "claim_permission_groups")
public class ClaimPermissionGroup {

    public static Dao<ClaimPermissionGroup, Integer> dao;

    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(index = true)
    private int claimId;

    @DatabaseField(canBeNull = false)
    private String name;

    @DatabaseField(width = 1024)
    private String permissions = "";

    private transient Set<ClaimPermission> cache;

    public ClaimPermissionGroup() {}

    public ClaimPermissionGroup(int claimId, String name) {
        this.claimId = claimId;
        this.name = name;
    }

    private Set<ClaimPermission> permissionSet() {
        if (cache == null) {
            Set<ClaimPermission> set = EnumSet.noneOf(ClaimPermission.class);
            if (permissions != null && !permissions.isBlank()) {
                for (String s : permissions.split(",")) {
                    try {
                        set.add(ClaimPermission.valueOf(s));
                    } catch (IllegalArgumentException ignored) {
                        System.out.println("Invalid ClaimPermission String: " + s);
                    }
                }
            }
            cache = set;
        }
        return cache;
    }

    public synchronized boolean hasPermission(ClaimPermission permission) {
        return permissionSet().contains(permission);
    }

    public synchronized void setPermission(ClaimPermission permission, boolean value) {
        Set<ClaimPermission> set = permissionSet();
        if (value) set.add(permission); else set.remove(permission);
        permissions = set.stream().map(Enum::name).collect(Collectors.joining(","));
    }

    public synchronized Set<ClaimPermission> getPermissions() {
        return EnumSet.copyOf(permissionSet());
    }

    public void sync() {
        if (dao == null) return;
        TerritoryMarker.getInstance().database()
                .run("sync permission group #" + id, () -> dao.update(this));
    }

    public int getId() { return id; }
    public int getClaimId() { return claimId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}