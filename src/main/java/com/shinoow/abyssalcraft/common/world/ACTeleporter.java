package com.shinoow.abyssalcraft.common.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

/**
 * 维度传送：按“链路下一站”规则把实体送过去，并在地表上方找一个安全落脚点。
 */
public final class ACTeleporter {

    private ACTeleporter() {
    }

    public static void travel(ServerLevel current, Entity entity) {
        var key = ACDimensionIds.next(current.dimension());
        ServerLevel target = current.getServer().getLevel(key);
        if (target == null) {
            return;
        }
        BlockPos base = entity.blockPosition();
        int x = base.getX();
        int z = base.getZ();
        // 目标区块必须先存在：未生成的区块上 getHeight 会返回 0，实体会被直接丢进虚空。
        target.getChunk(x >> 4, z >> 4);
        int y = target.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 1;
        if (y <= target.getMinBuildHeight() + 2) {
            y = target.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) + 1;
        }
        if (y <= target.getMinBuildHeight() + 2) {
            y = 96;
        }
        // 确保脚下不是空气/液体，否则继续往上垫一格实地。
        BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos(x, y, z);
        for (int i = 0; i < 24 && target.isEmptyBlock(probe.below()); i++) {
            probe.move(0, 1, 0);
        }
        y = probe.getY();
        if (!target.getBlockState(probe.below()).canOcclude()) {
            target.setBlockAndUpdate(probe.below(), ACBlocks.DARKSTONE.get().defaultBlockState());
        }

        if (entity instanceof ServerPlayer player) {
            player.teleportTo(target, x + 0.5D, y, z + 0.5D, player.getYRot(), player.getXRot());
        } else {
            Entity moved = entity.changeDimension(new DimensionTransition(target,
                    new Vec3(x + 0.5D, y, z + 0.5D), Vec3.ZERO, entity.getYRot(), entity.getXRot(),
                    DimensionTransition.DO_NOTHING));
            lastTraveled = moved;
            lastTraveledDim = moved == null ? null : moved.level().dimension().location().toString();
            if (moved != null) {
                moved.moveTo(x + 0.5D, y, z + 0.5D, moved.getYRot(), moved.getXRot());
            }
        }
    }

    /** 从某个维度直接回主世界（用于传送门反向/回家法术）。 */
    /** 仅调试/探针使用：记录最近一次成功改变维度的实体。 */
    public static Entity lastTraveled;
    /** 仅调试/探针使用：最近一次跨维度后实体所在维度的 id。 */
    public static String lastTraveledDim;

    public static void travelTo(ServerLevel current, Entity entity, net.minecraft.resources.ResourceKey<Level> key) {
        ServerLevel target = current.getServer().getLevel(key);
        if (target == null || target == current) {
            return;
        }
        BlockPos base = entity.blockPosition();
        int x = base.getX();
        int z = base.getZ();
        // 目标区块必须先存在：未生成的区块上 getHeight 会返回 0，实体会被直接丢进虚空。
        target.getChunk(x >> 4, z >> 4);
        int y = target.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 1;
        if (y <= target.getMinBuildHeight() + 2) {
            y = target.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) + 1;
        }
        if (y <= target.getMinBuildHeight() + 2) {
            y = 96;
        }
        if (entity instanceof ServerPlayer player) {
            player.teleportTo(target, base.getX() + 0.5D, y, base.getZ() + 0.5D, player.getYRot(), player.getXRot());
        } else {
            Entity moved = entity.changeDimension(new DimensionTransition(target,
                    new Vec3(base.getX() + 0.5D, y, base.getZ() + 0.5D), Vec3.ZERO, entity.getYRot(), entity.getXRot(),
                    DimensionTransition.DO_NOTHING));
            if (Boolean.getBoolean("abyssalcraft.staffprobe")) {
                com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info(
                        "[TELE] travelTo -> {} pos=({},{},{}) moved={}", target.dimension().location(),
                        base.getX(), y, base.getZ(),
                        moved == null ? "null" : (moved.getType() + " removed=" + moved.isRemoved()
                                + " lvl=" + moved.level().dimension().location() + " same=" + (moved == entity)));
            }
            lastTraveled = moved;
            lastTraveledDim = moved == null ? null : moved.level().dimension().location().toString();
            if (moved != null) {
                moved.moveTo(base.getX() + 0.5D, y, base.getZ() + 0.5D, moved.getYRot(), moved.getXRot());
            }
        }
    }
}
