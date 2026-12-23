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
 * 恐惧黏液弹，命中挂恐惧瘟疫。
 */
public class EntityDreadSlug extends ThrowableProjectile implements ItemSupplier {

    public EntityDreadSlug(EntityType<? extends net.minecraft.world.entity.projectile.ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    public EntityDreadSlug(Level level, LivingEntity shooter) {
        super(com.shinoow.abyssalcraft.registry.ACEntities.DREAD_SLUG.get(), shooter, level);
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
        return new ItemStack(net.minecraft.world.item.Items.SLIME_BALL);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04F;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        // 弹体是从 Boss 头里喷出来的，出生点必然与本体包围盒重叠；
        // 1.12 的 EntityThrowable 会跳过投掷者本体，这里要显式补上，否则 Boss 会自己打死自己。
        if (result.getEntity() == this.getOwner()) {
            return;
        }
        // 原作：if (entityHit instanceof EntityLivingBase && !EntityUtil.isEntityDread(entityHit))
        // 恐惧系生物对自己的黏液弹免疫，漏了这一条会让恐惧怪互相打成血葫芦。
        if (result.getEntity() instanceof com.shinoow.abyssalcraft.api.entity.IDreadEntity) {
            return;
        }
        super.onHitEntity(result);
        if (!this.level().isClientSide && result.getEntity() instanceof LivingEntity living) {
            living.hurt(this.damageSources().thrown(this, this.getOwner()), 5.0F);
            com.shinoow.abyssalcraft.common.entity.ACPlague.dread(living, 100);
            if (com.shinoow.abyssalcraft.config.ACConfig.hardcore()
                    && living instanceof net.minecraft.world.entity.player.Player) {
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
