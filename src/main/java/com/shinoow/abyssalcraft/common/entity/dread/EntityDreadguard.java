package com.shinoow.abyssalcraft.common.entity.dread;

import com.shinoow.abyssalcraft.common.util.ACParticles;

import com.shinoow.abyssalcraft.registry.ACSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 恐惧守卫（原作 {@code dreadguard}，精英）：1.0×3.0、60 血、10 攻、护甲 20 + 韧性 4，
 * 移速 0.23、跟随 42，免疫火焰，命中附恐惧瘟疫。
 * <p>
 * 特色是「呕吐」：目标进 8 格后蓄力 60 tick，站定朝前方持续喷恐惧碎屑，
 * 扫到的人挂恐惧瘟疫 + 缓慢，与 1.12 的 BARF_TIMER 逻辑一致。
 */
public class EntityDreadguard extends EntityDreadBase implements com.shinoow.abyssalcraft.api.entity.IEliteEntity {

    private static final int BARF_LENGTH = 60;
    private int barfTimer = -200;

    public EntityDreadguard(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.standardGoals(1.0D);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 120D : 60.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 20D : 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.FOLLOW_RANGE, 42.0D)
                // 原作 1.12 里 ARMOR 属性不参与减伤，真正生效的是 getTotalArmorValue()=min(super+2,20)=2，
                // ARMOR_TOUGHNESS 4 是有效属性
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0D);
    }

    @Override
    public void aiStep() {
        LivingEntity target = this.getTarget();
        if (target != null && this.distanceToSqr(target) <= 64.0D && this.barfTimer <= -200) {
            this.barfTimer = BARF_LENGTH;
        }

        if (this.barfTimer > 0) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);

            if (this.level().isClientSide) {
                this.spawnBarfParticles();
            } else {
                if (this.barfTimer > 30 && this.tickCount % 5 == 0) {
                    this.playSound(ACSounds.DREADGUARD_BARF.get(), 0.7F + this.random.nextFloat(),
                            this.random.nextFloat() * 0.5F + 0.2F);
                }
                if (this.tickCount % 5 == 0) {
                    this.barfDamage();
                }
            }
        }
        --this.barfTimer;
        super.aiStep();
    }

    private void barfDamage() {
        var hitBox = this.getBoundingBox().inflate(4.0D, 2.0D, 4.0D);
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, hitBox, LivingEntity::isAlive)) {
            if (victim == this) {
                continue;
            }
            float damage = (float) Math.max(1.0D, 4.5D - this.distanceTo(victim));
            if (victim.hurt(this.damageSources().mobAttack(this), damage)) {
                com.shinoow.abyssalcraft.common.entity.ACPlague.dread(victim, 100);
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
            }
        }
    }

    private void spawnBarfParticles() {
        var look = this.getLookAngle();
        for (int i = 0; i < 8; i++) {
            double spread = 5.0D + this.random.nextDouble() * 2.5D;
            double velocity = 0.5D + this.random.nextDouble() * 0.5D;
            double dx = (look.x + this.random.nextGaussian() * 0.0075D * spread) * velocity;
            double dy = (look.y + this.random.nextGaussian() * 0.0075D * spread) * velocity;
            double dz = (look.z + this.random.nextGaussian() * 0.0075D * spread) * velocity;
            com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.ITEM_SLIME,
                    this.getX() + this.random.nextDouble() - 0.5D,
                    this.getY() + this.getEyeHeight() + this.random.nextDouble() - 0.5D,
                    this.getZ() + this.random.nextDouble() - 0.5D,
                    dx, dy, dz);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ACSounds.DREADGUARD_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return ACSounds.DREADGUARD_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ACSounds.DREADGUARD_DEATH.get();
    }
}
