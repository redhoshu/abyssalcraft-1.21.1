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
 * 酸液弹，命中造成伤害并附带缓慢。
 */
public class EntityAcidProjectile extends ThrowableProjectile implements ItemSupplier {

    public EntityAcidProjectile(EntityType<? extends net.minecraft.world.entity.projectile.ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    public EntityAcidProjectile(Level level, LivingEntity shooter) {
        super(com.shinoow.abyssalcraft.registry.ACEntities.ACID_PROJECTILE.get(), shooter, level);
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
        return 0.03F;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide && result.getEntity() instanceof LivingEntity living) {
            // 原作：{@code if(!EntityUtil.canEntityBlockDamageSource(...) || !ACConfig.shieldsBlockAcid)}
            // 即「举盾且配置允许」时整段伤害与效果都跳过。
            if (com.shinoow.abyssalcraft.config.ACConfig.shieldsBlockAcid()
                    && living.isBlocking()
                    && living.getUseItem().canPerformAction(
                            net.neoforged.neoforge.common.ItemAbilities.SHIELD_BLOCK)) {
                living.getUseItem().hurtAndBreak(1, living,
                        net.minecraft.world.entity.EquipmentSlot.MAINHAND);
                this.level().broadcastEntityEvent(living, (byte) 30);
                this.level().playSound(null, living.getX(), living.getY(), living.getZ(),
                        net.minecraft.sounds.SoundEvents.SHIELD_BLOCK, net.minecraft.sounds.SoundSource.PLAYERS,
                        1.0F, 0.8F + this.level().getRandom().nextFloat() * 0.4F);
                return;
            }
            // 原作 {@code EntityAcidProjectile} 打的是 {@code AbyssalCraftAPI.acid}（穿甲 + 无视抗性）
            living.hurt(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.acid(this.level()), 4.0F);
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            // 原作：硬核模式下弹射物命中玩家追加 1 点无视护甲/抗性伤害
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
