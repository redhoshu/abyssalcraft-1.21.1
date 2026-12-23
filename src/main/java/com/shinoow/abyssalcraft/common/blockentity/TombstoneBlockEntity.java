package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.common.entity.ghoul.EntityDepthsGhoul;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityDreadedGhoul;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityGhoul;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityOmotholGhoul;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityShadowGhoul;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 墓碑（原作 {@code TileEntityTombstone}）。
 *
 * <p>原作只在**夜里**（{@code !world.isDaytime()}）、非和平难度、开着 {@code doMobSpawning} 时计时；
 * 攒满 {@code tombstoneCooldown}（默认 200 tick）后，如果 {@code tombstoneGhoulDistance}（默认 15）格内
 * 的食尸鬼不到 {@code tombstoneMaxSpawn}（默认 5）只，就按墓碑材质抖出一只食尸鬼。</p>
 */
public class TombstoneBlockEntity extends BlockEntity {

    private int timer;

    public TombstoneBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntities.TOMBSTONE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TombstoneBlockEntity be) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        if (server.getDifficulty() == Difficulty.PEACEFUL
                || !server.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                || server.isDay()) {
            return;
        }
        int cooldown = com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.TOMBSTONE_COOLDOWN);
        if (cooldown <= 0) {
            return;
        }
        if (++be.timer < cooldown) {
            return;
        }
        be.timer = 0;
        double distance = com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.TOMBSTONE_GHOUL_DISTANCE);
        int maxSpawn = com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.TOMBSTONE_MAX_SPAWN);
        int nearby = server.getEntitiesOfClass(
                com.shinoow.abyssalcraft.common.entity.ghoul.EntityGhoulBase.class,
                new net.minecraft.world.phys.AABB(pos).inflate(distance)).size();
        if (nearby >= maxSpawn) {
            return;
        }
        Block block = state.getBlock();
        var ghoul = createGhoul(server, block);
        if (ghoul == null) {
            return;
        }
        BlockPos spawn = findSpawnPos(server, pos, ghoul);
        ghoul.moveTo(spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D,
                server.random.nextFloat() * 360.0F, 0.0F);
        ghoul.finalizeSpawn(server, server.getCurrentDifficultyAt(spawn),
                MobSpawnType.MOB_SUMMONED, null);
        server.addFreshEntity(ghoul);
        server.broadcastEntityEvent(ghoul, (byte) 23);
        be.setChanged();
    }

    /** 原作 {@code getGhoul}：墓碑材质决定爬出来的是哪一族食尸鬼。 */
    private static com.shinoow.abyssalcraft.common.entity.ghoul.EntityGhoulBase createGhoul(
            ServerLevel level, Block block) {
        if (block == ACBlocks.TOMBSTONE_ABYSSAL_STONE.get() || block == ACBlocks.TOMBSTONE_CORALIUM_STONE.get()) {
            return new EntityDepthsGhoul(com.shinoow.abyssalcraft.registry.ACEntities.DEPTHS_GHOUL.get(), level);
        }
        if (block == ACBlocks.TOMBSTONE_DARKSTONE.get()) {
            return new EntityShadowGhoul(com.shinoow.abyssalcraft.registry.ACEntities.SHADOW_GHOUL.get(), level);
        }
        if (block == ACBlocks.TOMBSTONE_DREADSTONE.get() || block == ACBlocks.TOMBSTONE_ELYSIAN_STONE.get()) {
            return new EntityDreadedGhoul(com.shinoow.abyssalcraft.registry.ACEntities.DREADED_GHOUL.get(), level);
        }
        if (block == ACBlocks.TOMBSTONE_ETHAXIUM.get() || block == ACBlocks.TOMBSTONE_OMOTHOL_STONE.get()) {
            return new EntityOmotholGhoul(com.shinoow.abyssalcraft.registry.ACEntities.OMOTHOL_GHOUL.get(), level);
        }
        return new EntityGhoul(com.shinoow.abyssalcraft.registry.ACEntities.GHOUL.get(), level);
    }

    /** 原作 {@code setPosition}：优先正上方，其次 3×3、再到 9×9 的同高度空位，最后放到头顶。 */
    private static BlockPos findSpawnPos(ServerLevel level, BlockPos pos, net.minecraft.world.entity.Mob mob) {
        if (level.isEmptyBlock(pos.above()) && level.isEmptyBlock(pos.above(2))) {
            return pos.above();
        }
        for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
                BlockPos candidate = pos.offset(i, 1, j);
                if (level.getBlockState(candidate).isAir()) {
                    return candidate;
                }
            }
        }
        for (int i = -4; i < 5; i += 4) {
            for (int j = -4; j < 5; j += 4) {
                BlockPos candidate = pos.offset(i, 1, j);
                if (level.getBlockState(candidate).isAir()) {
                    return candidate;
                }
            }
        }
        if (level.getBlockState(pos.above(2)).isAir()) {
            return pos.above(2);
        }
        // 头顶被堵：原作给 10 tick 抗性 255 再塞到 15/20 格高空
        mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 10, 100));
        return level.getBlockState(pos.above(15)).isAir() ? pos.above(15) : pos.above(20);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Timer", this.timer);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.timer = tag.getInt("Timer");
    }
}
