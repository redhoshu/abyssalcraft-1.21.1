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
 * 墨汁弹，命中致盲。
 */
public class EntityInkProjectile extends ThrowableProjectile implements ItemSupplier {

    public EntityInkProjectile(EntityType<? extends net.minecraft.world.entity.projectile.ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    public EntityInkProjectile(Level level, LivingEntity shooter) {
        super(com.shinoow.abyssalcraft.registry.ACEntities.INK_PROJECTILE.get(), shooter, level);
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
        return new ItemStack(net.minecraft.world.item.Items.INK_SAC);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.03F;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide && result.getEntity() instanceof LivingEntity living) {
            living.hurt(this.damageSources().thrown(this, this.getOwner()), 2.0F);
            // 原作 onImpact：珊瑚瘟疫 / 失明 / 缓慢各 100 tick，另 1 点无视护甲伤害
            if (!(living instanceof com.shinoow.abyssalcraft.api.entity.ICoraliumEntity)) {
                com.shinoow.abyssalcraft.common.entity.ACPlague.coralium(living, 100);
            }
            living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0));
            // 原作：仅硬核模式命中玩家时补 1 点穿甲绝对伤害（非硬核不给）
            if (com.shinoow.abyssalcraft.config.ACConfig.hardcore()
                    && living instanceof net.minecraft.world.entity.player.Player) {
                living.invulnerableTime = 0;
                net.minecraft.world.entity.Entity owner = this.getOwner();
                living.hurt(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.hardcoreMobAttack(
                        this.level(), owner == null ? this : owner), 1.0F);
            }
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
