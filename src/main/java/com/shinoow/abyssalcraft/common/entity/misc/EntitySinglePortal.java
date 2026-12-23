package com.shinoow.abyssalcraft.common.entity.misc;

import com.shinoow.abyssalcraft.common.world.ACTeleporter;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * 单向传送门（原作 {@code common/entity/misc/EntitySinglePortal}）。
 * <p>
 * 由守门人之杖放下的 1×2 门：任何非骑乘、无冷却的生物走进去就被送到目标维度，
 * 门本身随即消失（「单向」即指一次性）。原作隔 1 tick 才真正传送，是为了让门先被清掉；
 * 这里用「先设冷却 → 传送 → 丢弃」的顺序达到同样效果。
 */
public class EntitySinglePortal extends Entity {

    private static final EntityDataAccessor<String> DATA_DESTINATION =
            SynchedEntityData.defineId(EntitySinglePortal.class, EntityDataSerializers.STRING);

    /** 客户端渲染用的自增计数（原作同名字段）。 */
    public int clientTicks;

    public EntitySinglePortal(EntityType<? extends EntitySinglePortal> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
        this.refreshDimensions();
    }

    public EntitySinglePortal setDestination(ResourceKey<Level> key) {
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
        AABB box = this.getBoundingBox();
        List<Entity> inside = serverLevel.getEntities(this, box,
                entity -> entity.isAlive() && !(entity instanceof EntitySinglePortal));
        for (Entity entity : inside) {
            if (entity.isPassenger() || entity.isVehicle() || entity.getPortalCooldown() > 0) {
                continue;
            }
            // 原作：玩家用 ACConfig.portalCooldown（默认 200），非玩家保留自身冷却。
            int cooldown = entity instanceof net.minecraft.server.level.ServerPlayer
                    ? com.shinoow.abyssalcraft.config.ACConfig.portalCooldown()
                    : Math.max(80, entity.getPortalCooldown());
            entity.setPortalCooldown(cooldown);
            ACTeleporter.travelTo(serverLevel, entity, this.getDestination());
            this.discard();
            return;
        }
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
