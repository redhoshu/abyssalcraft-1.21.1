package com.shinoow.abyssalcraft.common.ritual;

import com.shinoow.abyssalcraft.common.blockentity.RitualPedestalBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * 仪式场地工具（原作 {@code lib/util/RitualUtil}）。
 * <p>
 * 原作的祭坛是「中心祭坛 + 八个基座」：四个正交方向偏移 3 格，四个斜角偏移 (±2, ±2)。
 * 位置与原作完全一致，玩家用原版的结构图摆出来就能用。
 */
public final class RitualUtil {

    public static final List<BlockPos> PEDESTAL_OFFSETS = List.of(
            new BlockPos(-3, 0, 0), new BlockPos(0, 0, -3),
            new BlockPos(3, 0, 0), new BlockPos(0, 0, 3),
            new BlockPos(-2, 0, 2), new BlockPos(-2, 0, -2),
            new BlockPos(2, 0, 2), new BlockPos(2, 0, -2)
    );

    private RitualUtil() {}

    /** 仪式完成后的反馈：告诉玩家这次改动影响了多少方块/生物。 */
    public static void announce(Level level, net.minecraft.world.entity.player.Player player, int affected) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable(
                            "message.abyssalcraft.ritual.effect", affected), false);
        }
    }

    /** 检查八个基座是否齐全；缺一个就返回 {@code null}。 */
    @Nullable
    public static List<RitualPedestalBlockEntity> findPedestals(Level level, BlockPos altarPos) {
        List<RitualPedestalBlockEntity> pedestals = new ArrayList<>(PEDESTAL_OFFSETS.size());
        for (BlockPos offset : PEDESTAL_OFFSETS) {
            if (!(level.getBlockEntity(altarPos.offset(offset)) instanceof RitualPedestalBlockEntity pedestal)) {
                return null;
            }
            pedestals.add(pedestal);
        }
        return pedestals;
    }

    // ------------------------------------------------------------------ 活体献祭（本移植新增）

    /** 活体祭品的作用范围：以祭坛为中心，水平 ±8 格、垂直 ±4 格。 */
    private static net.minecraft.world.phys.AABB sacrificeArea(BlockPos altarPos) {
        return new net.minecraft.world.phys.AABB(
                altarPos.getX() - 8.0D, altarPos.getY() - 4.0D, altarPos.getZ() - 8.0D,
                altarPos.getX() + 9.0D, altarPos.getY() + 5.0D, altarPos.getZ() + 9.0D);
    }

    /**
     * 找出「还差几只」的活体祭品清单，返回形如 {@code ["minecraft:chicken x2"]} 的可读条目。
     * 空列表表示已经凑齐。
     */
    public static List<String> missingSacrificeMobs(Level level, BlockPos altarPos,
                                                    java.util.Map<String, Integer> required) {
        List<String> missing = new ArrayList<>();
        if (required.isEmpty()) {
            return missing;
        }
        java.util.Map<String, Integer> found = new java.util.HashMap<>();
        for (net.minecraft.world.entity.Entity entity : level.getEntities((net.minecraft.world.entity.Entity) null,
                sacrificeArea(altarPos), e -> e instanceof net.minecraft.world.entity.LivingEntity)) {
            if (entity instanceof net.minecraft.world.entity.player.Player || !entity.isAlive()) {
                continue;
            }
            String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                    .getKey(entity.getType()).toString();
            found.merge(id, 1, Integer::sum);
        }
        required.forEach((id, need) -> {
            int have = found.getOrDefault(id, 0);
            if (have < need) {
                missing.add(id + " x" + (need - have));
            }
        });
        return missing;
    }

    /**
     * 真正执行活体献祭：按清单把范围内的生物逐个移除（优先取离祭坛最近的），
     * 掉落物照常掉在原地，同时补一圈灵魂粒子。
     */
    public static void consumeSacrificeMobs(Level level, BlockPos altarPos,
                                            java.util.Map<String, Integer> required) {
        if (required.isEmpty()) {
            return;
        }
        net.minecraft.world.phys.Vec3 center = net.minecraft.world.phys.Vec3.atCenterOf(altarPos);
        List<net.minecraft.world.entity.Entity> candidates = new ArrayList<>(level.getEntities(
                (net.minecraft.world.entity.Entity) null, sacrificeArea(altarPos),
                e -> e instanceof net.minecraft.world.entity.LivingEntity
                        && !(e instanceof net.minecraft.world.entity.player.Player) && e.isAlive()));
        candidates.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(center)));
        for (java.util.Map.Entry<String, Integer> entry : required.entrySet()) {
            int left = entry.getValue();
            java.util.Iterator<net.minecraft.world.entity.Entity> it = candidates.iterator();
            while (it.hasNext() && left > 0) {
                net.minecraft.world.entity.Entity entity = it.next();
                String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                        .getKey(entity.getType()).toString();
                if (!id.equals(entry.getKey())) {
                    continue;
                }
                if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                    serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL,
                            entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(),
                            16, 0.25D, 0.3D, 0.25D, 0.02D);
                }
                entity.discard();
                it.remove();
                --left;
            }
        }
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.playSound(null, altarPos, net.minecraft.sounds.SoundEvents.SOUL_ESCAPE.value(),
                    net.minecraft.sounds.SoundSource.BLOCKS, 1.2F, 0.8F);
        }
    }
}
