package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.common.block.BlockSingleMobSpawner;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 单生物生成方块的方块实体（原作 {@code TileEntitySingleMobSpawner} 及其四个子类）。
 * <p>
 * 原作逻辑（逐行照搬）：
 * <pre>
 * if (isActivated()) {
 *     mob.setLocationAndAngles(pos.getX(), pos.getY(), pos.getZ(), rand*360, 10);
 *     mob.onInitialSpawn(difficulty, null);
 *     world.spawnEntity(mob);
 *     world.setBlockToAir(pos);
 * }
 * </pre>
 * {@code isActivated} = 范围内最近玩家存在 且 该玩家不是创造模式（J'zahar 额外要求玩家 Y ≥ 方块 Y-1）。
 * 注意原作坐标没有 +0.5，这里保持一致（否则 Boss 会站在方块中心，与神殿结构的预期位置差半格）。
 */
public class SingleMobSpawnerBlockEntity extends BlockEntity {

    public SingleMobSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntities.SINGLE_MOB_SPAWNER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SingleMobSpawnerBlockEntity be) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        if (!(state.getBlock() instanceof BlockSingleMobSpawner spawner) || !spawner.spawnsMob()) {
            return;
        }
        Player player = nearestPlayer(server, pos, spawner.activationRange());
        if (player == null || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (spawner.requirePlayerAbove() && player.getY() < pos.getY() - 1) {
            return;
        }
        EntityType<?> type = spawner.mobType();
        if (type == null) {
            return;
        }
        Entity entity = type.create(server);
        if (!(entity instanceof Mob mob)) {
            return;
        }
        mob.moveTo(pos.getX(), pos.getY(), pos.getZ(),
                server.getRandom().nextFloat() * 360.0F, 10.0F);
        mob.finalizeSpawn(server, server.getCurrentDifficultyAt(pos), MobSpawnType.SPAWNER, null);
        spawner.spawnAndClear(server, pos, mob);
    }

    /**
     * 调试入口：跳过玩家判定，直接走「创建 → 定位 → 初始化 → 放置 → 清空方块」后四步。
     * 仅供探针验证实体链路，正常游戏里不会调用。
     */
    public static void forceSpawn(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockState(pos).getBlock() instanceof BlockSingleMobSpawner spawner) || !spawner.spawnsMob()) {
            return;
        }
        EntityType<?> type = spawner.mobType();
        if (type == null) {
            return;
        }
        Entity entity = type.create(level);
        if (!(entity instanceof Mob mob)) {
            return;
        }
        mob.moveTo(pos.getX(), pos.getY(), pos.getZ(), level.getRandom().nextFloat() * 360.0F, 10.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.SPAWNER, null);
        spawner.spawnAndClear(level, pos, mob);
    }

    @Nullable
    private static Player nearestPlayer(ServerLevel level, BlockPos pos, double range) {
        return level.getNearestPlayer(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, range,
                entity -> entity instanceof Player p && !p.isSpectator());
    }
}
