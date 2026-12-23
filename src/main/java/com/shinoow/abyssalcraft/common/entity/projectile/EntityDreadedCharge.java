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
 * 恐惧爆弹，落地爆炸。
 */
public class EntityDreadedCharge extends ThrowableProjectile implements ItemSupplier {

    public EntityDreadedCharge(EntityType<? extends net.minecraft.world.entity.projectile.ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    public EntityDreadedCharge(Level level, LivingEntity shooter) {
        super(com.shinoow.abyssalcraft.registry.ACEntities.DREADED_CHARGE.get(), shooter, level);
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
        return new ItemStack(net.minecraft.world.item.Items.FIRE_CHARGE);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.05F;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        // 1.21 的 Projectile#canHitEntity 不会像 1.12 的 EntityThrowable 那样排除投掷者，
        // 弹体在 Boss 头部内部生成时会立刻打到自己，这里显式排除。
        if (result.getEntity() == this.getOwner()) {
            return;
        }
        if (!this.level().isClientSide && result.getEntity() instanceof LivingEntity living) {
            living.hurt(this.damageSources().thrown(this, this.getOwner()), 4.0F);
            
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 3.0F, Level.ExplosionInteraction.MOB);
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
}
