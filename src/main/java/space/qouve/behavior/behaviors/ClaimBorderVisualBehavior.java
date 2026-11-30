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
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import space.qouve.TerritoryMarker;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.core.Claim;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ClaimBorderVisualBehavior extends AbstractBehavior {
    private static final Material BORDER_BLOCK = Material.LIGHT_BLUE_STAINED_GLASS;
    private static final int FULL_BRIGHT = (15 << 4) | (15 << 20);
    private static final float OFFSET = 0.01f;

    private record Border(int outerId, int innerId) {}

    private final Map<Claim, Border> borders = new ConcurrentHashMap<>();

    @Override
    public void onBehaviorEnable(Claim claim) {
        borders.computeIfAbsent(claim, c -> new Border(
                SpigotReflectionUtil.generateEntityId(),
                SpigotReflectionUtil.generateEntityId()));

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
        Border border = borders.remove(claim);
        if (border == null) return;
        Bukkit.getOnlinePlayers().forEach(player -> destroy(player, border));
    }

    @Override
    public void onChunkLoad(Claim claim, Player player) {
        show(claim, player);
    }

    @Override
    public void onChunkUnload(Claim claim, Player player) {
        Border border = borders.get(claim);
        if (border != null) destroy(player, border);
    }

    private void show(Claim claim, Player player) {
        Border border = borders.get(claim);
        if (border == null) return;

        int a = claim.getA();
        float size = 2 * a + 1 + 2 * OFFSET;

        spawn(player, border.outerId(), claim, -a - OFFSET, size);
        spawn(player, border.innerId(), claim, a + 1 + OFFSET, -size);
    }

    private void spawn(Player player, int entityId, Claim claim, float translation, float scale) {
        var packets = PacketEvents.getAPI().getPlayerManager();

        packets.sendPacket(player, new WrapperPlayServerSpawnEntity(
                entityId, Optional.of(UUID.randomUUID()), EntityTypes.BLOCK_DISPLAY,
                new Vector3d(claim.getX(), claim.getY(), claim.getZ()),
                0f, 0f, 0f, 0, Optional.empty()));

        int blockState = SpigotConversionUtil
                .fromBukkitBlockData(BORDER_BLOCK.createBlockData()).getGlobalId();

        List<EntityData<?>> data = List.of(
                new EntityData<>(11, EntityDataTypes.VECTOR3F,
                        new Vector3f(translation, translation, translation)),
                new EntityData<>(12, EntityDataTypes.VECTOR3F,
                        new Vector3f(scale, scale, scale)),
                new EntityData<>(16, EntityDataTypes.INT, FULL_BRIGHT),
                new EntityData<>(17, EntityDataTypes.FLOAT, 4.0f), // Sichtweite
                new EntityData<>(23, EntityDataTypes.BLOCK_STATE, blockState));

        packets.sendPacket(player, new WrapperPlayServerEntityMetadata(entityId, data));
    }

    private void destroy(Player player, Border border) {
        PacketEvents.getAPI().getPlayerManager().sendPacket(player,
                new WrapperPlayServerDestroyEntities(border.outerId(), border.innerId()));
    }
}