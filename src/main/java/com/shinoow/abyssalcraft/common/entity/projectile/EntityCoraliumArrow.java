package com.shinoow.abyssalcraft.common.entity.projectile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.HitResult;

/**
 * 珊瑚箭，命中挂珊瑚瘟疫。
 */
public class EntityCoraliumArrow extends ThrowableProjectile implements ItemSupplier {

    public EntityCoraliumArrow(EntityType<? extends net.minecraft.world.entity.projectile.ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    public EntityCoraliumArrow(Level level, LivingEntity shooter) {
        super(com.shinoow.abyssalcraft.registry.ACEntities.CORALIUM_ARROW.get(), shooter, level);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(net.minecraft.world.item.Items.ARROW);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.05F;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide && result.getEntity() instanceof LivingEntity living) {
            living.hurt(this.damageSources().thrown(this, this.getOwner()), 6.0F);
            com.shinoow.abyssalcraft.common.entity.ACPlague.coralium(living, 100);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.level().levelEvent(2002, this.blockPosition(), 0);
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
}
