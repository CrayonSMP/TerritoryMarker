package space.qouve.core;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;
import org.bukkit.Color;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.behavior.Behaviors;

import java.lang.reflect.Type;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@DatabaseTable(tableName = "claims")
public class Claim {

    public static final int DEFAULT_COLOR = 0x00E5FF;

    public static Dao<Claim, Integer> dao;

    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(canBeNull = false)
    private UUID owner;

    @DatabaseField(canBeNull = false)
    private String world;

    @DatabaseField
    private int x;
    @DatabaseField
    private int y;
    @DatabaseField
    private int z;

    @DatabaseField
    private int a;

    @DatabaseField
    private int color = DEFAULT_COLOR;

    public Claim() {}

    public Claim(UUID owner, String world, int x, int y, int z, int a) {
        this.owner = owner;
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.a = a;
    }

    public void sync() {
        if (dao == null) return;
        TerritoryMarker.getInstance().database()
                .run("sync claim #" + id, () -> dao.update(this));
    }

    public int getId() { return id; }

    public UUID getOwner() { return owner; }
    public void setOwner(UUID owner) { this.owner = owner; }

    public String getWorld() { return world; }
    public void setWorld(String world) { this.world = world; }

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public int getZ() { return z; }
    public void setZ(int z) { this.z = z; }

    public int getA() { return a; }
    public void setA(int a) { this.a = a; }

    public Color getColor() { return Color.fromRGB(color); }
    public void setColor(Color color) { this.color = color.asRGB(); }

    // ------------------------------------------------------------------
    // Behaviors
    // ------------------------------------------------------------------

    @DatabaseField(width = 1024)
    private String behaviors = "";          // z.B. "BLOCK_MANAGEMENT,GRIEF_MINING"

    private transient List<AbstractBehavior> behaviorCache;

    public synchronized List<AbstractBehavior> getBehaviors() {
        if (behaviorCache == null) {
            behaviorCache = getBehaviorNames().stream()
                    .map(Behaviors::byName)
                    .filter(Objects::nonNull)
                    .map(Behaviors::get)
                    .sorted(Comparator.comparingInt(AbstractBehavior::priority))
                    .toList();
        }
        return behaviorCache;
    }

    public synchronized void addBehavior(Behaviors behavior) {
        Set<String> names = getBehaviorNames();
        if (names.add(behavior.name())) setBehaviorNames(names);
    }

    public synchronized void removeBehavior(Behaviors behavior) {
        Set<String> names = getBehaviorNames();
        if (names.remove(behavior.name())) setBehaviorNames(names);
    }

    private Set<String> getBehaviorNames() {
        if (behaviors == null || behaviors.isBlank()) return new LinkedHashSet<>();
        return new LinkedHashSet<>(Arrays.asList(behaviors.split(",")));
    }

    private void setBehaviorNames(Set<String> names) {
        behaviors = String.join(",", names);
        behaviorCache = null;
    }

    // ------------------------------------------------------------------
    // Members
    // ------------------------------------------------------------------

    private static final Gson GSON = new Gson();
    private static final Type MEMBER_LIST = new TypeToken<List<ClaimMember>>() {}.getType();

    @DatabaseField(dataType = DataType.LONG_STRING)
    private String members = "[]";

    private transient Map<UUID, ClaimMember> memberCache;

    private Map<UUID, ClaimMember> memberMap() {
        if (memberCache == null) {
            memberCache = new LinkedHashMap<>();
            List<ClaimMember> list = members == null ? null : GSON.fromJson(members, MEMBER_LIST);
            if (list != null) list.forEach(m -> memberCache.put(m.getUser(), m));
        }
        return memberCache;
    }

    public synchronized void addMember(UUID user) {
        memberMap().putIfAbsent(user, new ClaimMember(user));
        saveMembers();
    }

    public synchronized void removeMember(UUID user) {
        memberMap().remove(user);
        saveMembers();
    }

    public synchronized void setPermission(UUID user, ClaimPermission permission, boolean value) {
        ClaimMember member = memberMap().get(user);
        if (member == null) return;
        member.setPermission(permission, value);
        saveMembers();
    }

    public synchronized void addMemberToGroup(UUID user, int groupId) {
        ClaimMember member = memberMap().get(user);
        if (member == null || !groups.containsKey(groupId)) return;
        member.addGroup(groupId);
        saveMembers();
    }

    public synchronized void removeMemberFromGroup(UUID user, int groupId) {
        ClaimMember member = memberMap().get(user);
        if (member == null) return;
        member.removeGroup(groupId);
        saveMembers();
    }

    public synchronized boolean hasPermission(UUID user, ClaimPermission permission) {
        if (owner.equals(user)) return true;
        ClaimMember member = memberMap().get(user);
        if (member == null) return false;

        if (member.hasPermission(permission)) return true;

        for (int gid : member.getGroupIds()) {
            ClaimPermissionGroup g = groups.get(gid);
            if (g != null && g.hasPermission(permission)) return true;
        }
        return false;
    }

    private void saveMembers() {
        members = GSON.toJson(new ArrayList<>(memberMap().values()), MEMBER_LIST);
    }

    public synchronized List<ClaimMember> getMembers() {
        return List.copyOf(memberMap().values());
    }

    // ------------------------------------------------------------------
    // Permission-Gruppen
    // ------------------------------------------------------------------

    private final transient Map<Integer, ClaimPermissionGroup> groups = new ConcurrentHashMap<>();

    public void loadGroups() {
        if (ClaimPermissionGroup.dao == null) return;
        try {
            List<ClaimPermissionGroup> list = ClaimPermissionGroup.dao.queryForEq("claimId", id);
            groups.clear();
            for (ClaimPermissionGroup g : list) groups.put(g.getId(), g);
        } catch (SQLException e) {
            throw new RuntimeException("Could not load permission groups for claim #" + id, e);
        }
    }

    public List<ClaimPermissionGroup> getGroups() {
        return List.copyOf(groups.values());
    }

    public ClaimPermissionGroup getGroup(int groupId) {
        return groups.get(groupId);
    }

    public ClaimPermissionGroup getGroupByName(String name) {
        for (ClaimPermissionGroup g : groups.values()) {
            if (g.getName().equalsIgnoreCase(name)) return g;
        }
        return null;
    }

    public void createGroup(String name) {
        if (ClaimPermissionGroup.dao == null) return;
        ClaimPermissionGroup group = new ClaimPermissionGroup(id, name);
        TerritoryMarker.getInstance().database().run("create group " + name, () -> {
            ClaimPermissionGroup.dao.create(group);
            groups.put(group.getId(), group);
        });
    }

    public synchronized void deleteGroup(int groupId) {
        ClaimPermissionGroup removed = groups.remove(groupId);
        if (removed == null) return;

        memberMap().values().forEach(m -> m.removeGroup(groupId));
        saveMembers();
        sync();

        if (ClaimPermissionGroup.dao == null) return;
        TerritoryMarker.getInstance().database()
                .run("delete group #" + groupId, () -> ClaimPermissionGroup.dao.deleteById(groupId));
    }

    public void setGroupPermission(int groupId, ClaimPermission permission, boolean value) {
        ClaimPermissionGroup group = groups.get(groupId);
        if (group == null) return;
        group.setPermission(permission, value);
        group.sync();
    }
}