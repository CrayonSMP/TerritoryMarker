package space.qouve.behavior.behaviors;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.util.Vector3f;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import io.github.retrooper.packetevents.util.SpigotReflectionUtil;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.DyedItemColor;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.core.Claim;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ClaimBorderVisualBehavior extends AbstractBehavior {
    private static final Key MODEL_KEY = Key.key("forcefield", "forcefield_cube");
    private static final Key MODEL_KEY_WEAK = Key.key("forcefield", "forcefield_cube_weak");
    private static final int FULL_BRIGHT = (15 << 4) | (15 << 20);
    private static final byte DISPLAY_FIXED = 8;
    private static final float OFFSET = 0.01f;
    private static final int META_ITEM = 23;

    private final Map<Claim, Integer> borders = new ConcurrentHashMap<>();
    private final Map<Claim, Set<UUID>> viewers = new ConcurrentHashMap<>();

    private volatile boolean weak = isGriefTime();

    @Override
    public void onBehaviorEnable(Claim claim) {
        borders.computeIfAbsent(claim, c -> SpigotReflectionUtil.generateEntityId());

        long chunkKey = Chunk.getChunkKey(claim.getX() >> 4, claim.getZ() >> 4);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.getScheduler().run(TerritoryMarker.getInstance(), task -> {
                if (player.getWorld().getName().equals(claim.getWorld())
                        && player.isChunkSent(chunkKey)) {
                    show(claim, player);
                }
            }, null);
        }
    }

    @Override
    public void onClaimChange(Claim claim) {
        onBehaviorDisable(claim);
        onBehaviorEnable(claim);
    }

    @Override
    public void onBehaviorDisable(Claim claim) {
        viewers.remove(claim);
        Integer entityId = borders.remove(claim);
        if (entityId == null) return;
        Bukkit.getOnlinePlayers().forEach(player -> destroy(player, entityId));
    }

    @Override
    public void onChunkLoad(Claim claim, Player player) {
        show(claim, player);
    }

    @Override
    public void onChunkUnload(Claim claim, Player player) {
        Integer entityId = borders.get(claim);
        if (entityId != null) destroy(player, entityId);
        Set<UUID> set = viewers.get(claim);
        if (set != null) set.remove(player.getUniqueId());
    }

    @Override
    public void onGriefStart() {
        setWeak(true);
    }

    @Override
    public void onGriefEnd() {
        setWeak(false);
    }

    private void setWeak(boolean value) {
        this.weak = value;

        for (Map.Entry<Claim, Integer> border : borders.entrySet()) {
            Claim claim = border.getKey();
            int entityId = border.getValue();
            Set<UUID> set = viewers.get(claim);
            if (set == null) continue;

            set.removeIf(uuid -> {
                Player player = Bukkit.getPlayer(uuid);
                if (player == null || !player.isOnline()) return true;
                refreshItem(claim, player, entityId);
                return false;
            });
        }
    }

    private void show(Claim claim, Player player) {
        Integer entityId = borders.get(claim);
        if (entityId == null) return;

        int a = claim.getA();
        float size = 2 * a + 1 + 2 * OFFSET;
        var packets = PacketEvents.getAPI().getPlayerManager();

        packets.sendPacket(player, new WrapperPlayServerSpawnEntity(
                entityId, Optional.of(UUID.randomUUID()), EntityTypes.ITEM_DISPLAY,
                new Vector3d(claim.getX() + 0.5, claim.getY() - a - OFFSET, claim.getZ() + 0.5),
                0f, 0f, 0f, 0, Optional.empty()));

        List<EntityData<?>> data = List.of(
                new EntityData<>(11, EntityDataTypes.VECTOR3F, new Vector3f(0f, size / 2f, 0f)),
                new EntityData<>(12, EntityDataTypes.VECTOR3F, new Vector3f(size, size, size)),
                new EntityData<>(16, EntityDataTypes.INT, FULL_BRIGHT),
                new EntityData<>(17, EntityDataTypes.FLOAT, Math.max(8f, size / 8f)), // Sichtweite
                new EntityData<>(20, EntityDataTypes.FLOAT, size), // Culling-Breite
                new EntityData<>(21, EntityDataTypes.FLOAT, size), // Culling-Höhe
                itemData(claim),
                new EntityData<>(24, EntityDataTypes.BYTE, DISPLAY_FIXED));

        packets.sendPacket(player, new WrapperPlayServerEntityMetadata(entityId, data));

        viewers.computeIfAbsent(claim, c -> ConcurrentHashMap.newKeySet()).add(player.getUniqueId());
    }

    private void refreshItem(Claim claim, Player player, int entityId) {
        PacketEvents.getAPI().getPlayerManager().sendPacket(player,
                new WrapperPlayServerEntityMetadata(entityId, List.of(itemData(claim))));
    }

    private EntityData<?> itemData(Claim claim) {
        return new EntityData<>(META_ITEM, EntityDataTypes.ITEMSTACK,
                SpigotConversionUtil.fromBukkitItemStack(createCubeItem(claim.getColor(), weak)));
    }

    private static ItemStack createCubeItem(Color color, boolean weak) {
        ItemStack item = ItemStack.of(Material.PAPER);
        item.setData(DataComponentTypes.ITEM_MODEL, weak ? MODEL_KEY_WEAK : MODEL_KEY);
        item.setData(DataComponentTypes.DYED_COLOR, DyedItemColor.dyedItemColor(color));
        return item;
    }

    private void destroy(Player player, int entityId) {
        PacketEvents.getAPI().getPlayerManager().sendPacket(player,
                new WrapperPlayServerDestroyEntities(entityId));
    }
}