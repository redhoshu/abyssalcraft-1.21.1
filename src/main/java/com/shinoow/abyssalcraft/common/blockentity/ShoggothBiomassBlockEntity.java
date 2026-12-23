package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.api.entity.IShoggothEntity;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import com.shinoow.abyssalcraft.registry.ACEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 修格斯生物质（原作 {@code TileEntityShoggothBiomass}）。
 * <p>
 * 语义 1:1：每 400 tick 攒一次刷怪机会；只有在非和平难度、开启 {@code doMobSpawning}、
 * 16 格内有玩家、且 32 格内修格斯不足 6 只时才召唤一只；召唤满 5 只后本体变成独石柱。
 * 召唤物按原作比例：1% 强力修格斯，深渊维度下一半概率是普通修格斯，其余为小型修格斯。
 */
public class ShoggothBiomassBlockEntity extends BlockEntity {

    /** 原作 {@code ACConfig.biomassCooldown}，默认 400。 */
    public static int cooldownTicks() {
        return com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.BIOMASS_COOLDOWN);
    }

    /** 原作 {@code ACConfig.biomassPlayerDistance}，默认 16。 */
    public static double playerDistance() {
        return com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.BIOMASS_PLAYER_DISTANCE);
    }

    /** 原作 {@code ACConfig.biomassShoggothDistance}，默认 32。 */
    public static double shoggothDistance() {
        return com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.BIOMASS_SHOGGOTH_DISTANCE);
    }

    /** 原作 {@code ACConfig.biomassMaxSpawn}，默认 6。 */
    public static int maxSpawn() {
        return com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.BIOMASS_MAX_SPAWN);
    }

    private int cooldown;
    private int spawnedShoggoths;

    public ShoggothBiomassBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntities.SHOGGOTH_BIOMASS.get(), pos, state);
    }

    public int getCooldown() {
        return cooldown;
    }

    public void setCooldown(int cooldown) {
        this.cooldown = cooldown;
    }

    public int getSpawnedShoggoths() {
        return spawnedShoggoths;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ShoggothBiomassBlockEntity be) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        if (server.getDifficulty() == Difficulty.PEACEFUL
                || !server.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return;
        }
        be.cooldown++;
        if (be.cooldown < cooldownTicks()) {
            return;
        }
        be.cooldown = server.random.nextInt(10);
        resetNearby(server, pos, true);
        if (!hasNearbyPlayer(server, pos)) {
            return;
        }
        int nearby = server.getEntitiesOfClass(Entity.class,
                new AABB(pos).inflate(shoggothDistance()), e -> e instanceof IShoggothEntity).size();
        if (nearby >= maxSpawn()) {
            return;
        }
        Entity mob = createShoggoth(server);
        if (mob == null) {
            return;
        }
        placeMob(server, pos, mob);
        server.addFreshEntity(mob);
        be.spawnedShoggoths++;
        if (be.spawnedShoggoths >= 5) {
            server.setBlock(pos, ACBlocks.MONOLITHSTONE.get().defaultBlockState(), 2);
        } else {
            be.setChanged();
        }
    }

    /** 原作 {@code getShoggoth}：深渊维度里才有普通/强力修格斯。 */
    @Nullable
    private static Entity createShoggoth(ServerLevel level) {
        if (level.random.nextBoolean()) {
            boolean greater = level.random.nextInt(100) == 0;
            boolean abyssalDim = level.dimension().location().getNamespace().equals("abyssalcraft");
            if (abyssalDim) {
                return greater ? ACEntities.GREATER_SHOGGOTH.get().create(level)
                        : ACEntities.SHOGGOTH.get().create(level);
            }
        }
        return ACEntities.LESSER_SHOGGOTH.get().create(level);
    }

    /** 原作 {@code setPosition}：优先放在上方，其次四周，最后往上顶 15 格并给抗性。 */
    private static void placeMob(ServerLevel level, BlockPos pos, Entity mob) {
        BlockPos above = pos.above();
        if (level.isEmptyBlock(above) && level.isEmptyBlock(above.above())) {
            mob.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                    level.random.nextFloat() * 360.0F, 0.0F);
            return;
        }
        for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
                if (!level.getBlockState(above.offset(i, 0, j)).isSolid()) {
                    mob.moveTo(pos.getX() + 0.5D + i, pos.getY() + 1.0D, pos.getZ() + 0.5D + j,
                            level.random.nextFloat() * 360.0F, 0.0F);
                    return;
                }
            }
        }
        for (int i = -4; i < 5; i += 4) {
            for (int j = -4; j < 5; j += 4) {
                if (!level.getBlockState(above.offset(i, 0, j)).isSolid()) {
                    mob.moveTo(pos.getX() + 0.5D + i, pos.getY() + 1.0D, pos.getZ() + 0.5D + j,
                            level.random.nextFloat() * 360.0F, 0.0F);
                    return;
                }
            }
        }
        if (!level.getBlockState(pos.above(2)).isSolid()) {
            mob.moveTo(pos.getX() + 0.5D, pos.getY() + 2.0D, pos.getZ() + 0.5D,
                    level.random.nextFloat() * 360.0F, 0.0F);
            return;
        }
        int targetY = pos.getY() + (level.getBlockState(pos.above(15)).isSolid() ? 20 : 15);
        if (mob instanceof net.minecraft.world.entity.LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 10, 100));
        }
        mob.moveTo(pos.getX() + 0.5D, targetY, pos.getZ() + 0.5D,
                level.random.nextFloat() * 360.0F, 0.0F);
    }

    /** 原作 {@code resetNearbyBiomass}：把周围八格的生物质冷却重置，避免同一片一起爆发。 */
    private static void resetNearby(ServerLevel level, BlockPos pos, boolean again) {
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5D, pos.getY() + 1.0D,
                pos.getZ() + 0.5D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                BlockEntity neighbour = level.getBlockEntity(pos.offset(dx, 0, dz));
                if (neighbour instanceof ShoggothBiomassBlockEntity other) {
                    other.setCooldown(level.random.nextInt(30));
                    if (again) {
                        resetNearby(level, other.getBlockPos(), false);
                    }
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Cooldown", cooldown);
        tag.putInt("SpawnedShoggoths", spawnedShoggoths);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        cooldown = tag.getInt("Cooldown");
        spawnedShoggoths = tag.getInt("SpawnedShoggoths");
    }

    /** 原作 {@code world.getClosestPlayer(...)}：只要该距离内有玩家（含创造/旁观以外的模式）就可触发。 */
    private static boolean hasNearbyPlayer(ServerLevel level, BlockPos pos) {
        double maxSq = playerDistance() * playerDistance();
        for (var player : level.getServer().getPlayerList().getPlayers()) {
            if (player.level() != level) {
                continue;
            }
            if (player.isSpectator()) {
                continue;
            }
            if (player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= maxSq) {
                return true;
            }
        }
        return false;
    }

    /** 供结构生成调用：原作在放置生物质后把冷却随机成 0~99，让巢穴不会同时爆发。 */
    public static void initCooldown(BlockEntity be, net.minecraft.util.RandomSource random) {
        if (be instanceof ShoggothBiomassBlockEntity biomass) {
            biomass.setCooldown(random.nextInt(100));
        }
    }
}

