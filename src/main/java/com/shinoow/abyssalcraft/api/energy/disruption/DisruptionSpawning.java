package com.shinoow.abyssalcraft.api.energy.disruption;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * 扰乱生成实体的落点算法（原作 {@code DisruptionSpawn} / {@code DisruptionSwarm} 里重复的那段）。
 * <p>
 * 逻辑完全照抄，包括那三个看起来很怪的常量（16 格抖动、10 次重试、越界回卷），
 * 以及“实在找不到合法地面就退化到操纵器旁边 ±4 格、±1 格高度”的兜底。
 */
public final class DisruptionSpawning {

    private DisruptionSpawning() {}

    /** 按类型新建一只再放下。 */
    public static boolean spawnNearby(ServerLevel level, BlockPos pos, EntityType<?> type) {
        Entity entity = type.create(level);
        if (entity == null) {
            return false;
        }
        return spawnNearby(level, pos, entity);
    }

    /**
     * 把<b>已经建好</b>的实体放到 {@code pos} 周围 16 格内能站怪的位置（用于需要预先加工实体的场合，
     * 比如先挂隐身效果再生成）。
     *
     * @return 是否真的生成了
     */
    public static boolean spawnNearby(ServerLevel level, BlockPos pos, Entity entity) {
        RandomSource random = level.getRandom();

        int i = pos.getX() + random.nextInt(16);
        int j = pos.getY() + random.nextInt(16);
        int k = pos.getZ() + random.nextInt(16);
        int baseX = i;
        int baseY = j;
        int baseZ = k;

        boolean spawned = false;

        for (int attempt = 0; !spawned && attempt < 10; ++attempt) {
            BlockPos candidate = new BlockPos(i, j, k);
            if (level.canSeeSky(candidate)) {
                candidate = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, candidate);
            }

            if (SpawnPlacementTypes.ON_GROUND.isSpawnPositionOk(level, candidate, entity.getType())) {
                entity.setPos(i + 0.5F, j + 0.5F, k + 0.5F);
                entity.setYRot(random.nextFloat() * 360.0F);
                entity.setXRot(0.0F);
                finalizeMob(level, entity, candidate);
                level.addFreshEntity(entity);
                spawned = true;
            }

            i += random.nextInt(5) - random.nextInt(5);

            for (k += random.nextInt(5) - random.nextInt(5);
                 i < pos.getX() - 16 || i >= pos.getX() + 16
                         || k < pos.getZ() - 16 || k >= pos.getZ() + 16
                         || j < pos.getY() - 16 || j >= pos.getY() + 16;
                 k = baseZ + random.nextInt(5) - random.nextInt(16)) {
                i = baseX + random.nextInt(5) - random.nextInt(16);
                j = baseY + random.nextInt(5) - random.nextInt(16);
            }
        }

        if (!spawned) {
            double x = pos.getX() + (random.nextDouble() - random.nextDouble()) * 4 + 0.5D;
            double y = pos.getY() + random.nextInt(3) - 1;
            double z = pos.getZ() + (random.nextDouble() - random.nextDouble()) * 4 + 0.5D;
            entity.setPos(x, y, z);
            entity.setYRot(random.nextFloat() * 360.0F);
            entity.setXRot(0.0F);
            finalizeMob(level, entity, pos);
            level.addFreshEntity(entity);
            spawned = true;
        }

        return spawned;
    }

    /** 原作 {@code EntityLiving#onInitialSpawn}：只对 Mob 有意义。 */
    private static void finalizeMob(ServerLevel level, Entity entity, BlockPos pos) {
        if (entity instanceof Mob mob) {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        }
    }
}
