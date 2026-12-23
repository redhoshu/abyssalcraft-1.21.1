package com.shinoow.abyssalcraft.common.entity.base;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 爬墙怪物基类（对应原作 {@code EntityClimbingMobBase}）。
 * <p>
 * 原作用一个同步字节位记录「贴墙」状态，并在 {@code isOnLadder()} 里返回它，
 * 同时把寻路换成 {@code PatchedPathNavigateClimber}；1.21 直接用原版
 * {@link WallClimberNavigation}（蜘蛛同款），同步位与 {@link #onClimbable()} 照旧。
 * 默认免疫摔落伤害（原作 {@code takeFallDamage = false}）。
 */
public abstract class EntityClimbingMonster extends EntityACMonster {

    private static final EntityDataAccessor<Byte> DATA_CLIMBING =
            SynchedEntityData.defineId(EntityClimbingMonster.class, EntityDataSerializers.BYTE);

    private final boolean takesFallDamage;

    protected EntityClimbingMonster(EntityType<? extends Monster> type, Level level) {
        this(type, level, false);
    }

    protected EntityClimbingMonster(EntityType<? extends Monster> type, Level level, boolean takesFallDamage) {
        super(type, level);
        this.takesFallDamage = takesFallDamage;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CLIMBING, (byte) 0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.setClimbing(this.horizontalCollision);
        }
    }

    @Override
    public boolean onClimbable() {
        return this.isClimbing();
    }

    public boolean isClimbing() {
        return (this.entityData.get(DATA_CLIMBING) & 1) != 0;
    }

    public void setClimbing(boolean climbing) {
        byte flags = this.entityData.get(DATA_CLIMBING);
        this.entityData.set(DATA_CLIMBING, (byte) (climbing ? flags | 1 : flags & -2));
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return this.takesFallDamage && super.causeFallDamage(distance, multiplier, source);
    }
}
