package com.shinoow.abyssalcraft.common.entity.misc;

import com.shinoow.abyssalcraft.common.block.PortalAnchorBlock;
import com.shinoow.abyssalcraft.common.world.ACTeleporter;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * 深渊传送门：站在门里的生物会被送到锚点指定的维度。
 *
 * <p>与 1.12.2 版的差别在于目标维度直接以 {@code ResourceKey<Level>} 同步，
 * 不再依赖 {@code DimensionDataRegistry} 的数字 id。
 */
public class EntityPortal extends Entity {

    private static final EntityDataAccessor<String> DATA_DESTINATION =
            SynchedEntityData.defineId(EntityPortal.class, EntityDataSerializers.STRING);

    /** 客户端渲染用的自增计数（原作同名字段）。 */
    public int clientTicks;

    public EntityPortal(EntityType<? extends EntityPortal> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
        this.refreshDimensions();
    }

    public EntityPortal setDestination(ResourceKey<Level> key) {
        this.entityData.set(DATA_DESTINATION, key.location().toString());
        return this;
    }

    public ResourceKey<Level> getDestination() {
        ResourceLocation location = ResourceLocation.tryParse(this.entityData.get(DATA_DESTINATION));
        if (location == null) {
            return Level.OVERWORLD;
        }
        return ResourceKey.create(Registries.DIMENSION, location);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.clientTicks++;
            return;
        }
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (this.tickCount % 10 == 0) {
            BlockPos below = this.blockPosition().below();
            if (!(serverLevel.getBlockState(below).getBlock() instanceof PortalAnchorBlock)) {
                this.discard();
                return;
            }
            this.trySpawnGuardian(serverLevel);
        }
        AABB box = this.getBoundingBox();
        List<Entity> passengers = serverLevel.getEntities(this, box,
                entity -> entity.isAlive() && !(entity instanceof EntityPortal));
        for (Entity entity : passengers) {
            if (entity.isPassenger() || entity.isVehicle() || entity.getPortalCooldown() > 0) {
                continue;
            }
            // 原作：玩家用 ACConfig.portalCooldown（默认 200），非玩家保留自身冷却。
            int cooldown = entity instanceof ServerPlayer
                    ? com.shinoow.abyssalcraft.config.ACConfig.portalCooldown()
                    : Math.max(80, entity.getPortalCooldown());
            entity.setPortalCooldown(cooldown);
            ACTeleporter.travelTo(serverLevel, entity, this.getDestination());
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide && reason != RemovalReason.UNLOADED_TO_CHUNK) {
            BlockPos below = this.blockPosition().below();
            var state = this.level().getBlockState(below);
            if (state.getBlock() instanceof PortalAnchorBlock && state.getValue(PortalAnchorBlock.ACTIVE)) {
                this.level().setBlockAndUpdate(below, state.setValue(PortalAnchorBlock.ACTIVE, Boolean.FALSE));
            }
        }
        super.remove(reason);
    }

    /**
     * 原作 {@code EntityPortal#onUpdate} 的刷怪段：每 10 tick 一次，
     * 1/2000 × 难度 概率在门口生成"该维度的代表怪物"。
     *
     * <p>原作条件是：目标维度不是当前维度、开着 doMobSpawning、16 格内同族不足 10 只，
     * 以及（配置 {@code portalSpawnsNearPlayer} 打开时）32 格内有玩家。</p>
     */
    private void trySpawnGuardian(ServerLevel level) {
        ResourceKey<Level> destination = this.getDestination();
        if (destination.equals(level.dimension())) {
            return;
        }
        EntityType<?> guardian = guardianFor(destination);
        if (guardian == null) {
            return;
        }
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return;
        }
        int difficulty = level.getDifficulty().getId();
        if (difficulty <= 0 || level.random.nextInt(2000) >= difficulty) {
            return;
        }
        if (com.shinoow.abyssalcraft.config.ACConfig.portalSpawnsNearPlayer()
                && level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 32.0D, false) == null) {
            return;
        }
        AABB area = new AABB(this.blockPosition()).inflate(16.0D);
        if (level.getEntitiesOfClass(Mob.class, area, mob -> mob.getType() == guardian).size() >= 10) {
            return;
        }
        // 从门的坐标往下找第一块实心支撑面，再在它上方生成（原作同款）
        BlockPos spawnPos = this.blockPosition();
        while (spawnPos.getY() > level.getMinBuildHeight()
                && !level.getBlockState(spawnPos).isFaceSturdy(level, spawnPos, Direction.UP)) {
            spawnPos = spawnPos.below();
        }
        BlockPos above = spawnPos.above();
        if (!level.getBlockState(above).isRedstoneConductor(level, above)) {
            Entity spawned = guardian.create(level);
            if (spawned != null) {
                spawned.moveTo(above.getX() + 0.5D, above.getY() + 0.1D, above.getZ() + 0.5D,
                        level.random.nextFloat() * 360.0F, 0.0F);
                if (spawned instanceof Mob mob) {
                    mob.finalizeSpawn(level, level.getCurrentDifficultyAt(above), MobSpawnType.STRUCTURE, null);
                }
                spawned.setPortalCooldown(Math.max(80, spawned.getPortalCooldown()));
                level.addFreshEntity(spawned);
            }
        }
    }

    /** 原作 {@code DimensionData#getMob}：每个维度对应的门口守卫，直接读维度数据表。 */
    public static EntityType<?> guardianFor(ResourceKey<Level> dimension) {
        com.shinoow.abyssalcraft.api.dimension.DimensionData data =
                com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry.instance()
                        .getDataForDim(dimension.location());
        return data == null ? null : data.getMobType();
    }
    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(1.0F, 2.0F);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_DESTINATION, Level.OVERWORLD.location().toString());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Destination")) {
            this.entityData.set(DATA_DESTINATION, tag.getString("Destination"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("Destination", this.getDestination().location().toString());
    }
    /** 原作 `attackEntityFrom` 恒返回 false：该实体不可被攻击摧毁。 */
    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }
}
