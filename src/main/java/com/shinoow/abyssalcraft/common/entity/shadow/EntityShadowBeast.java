package com.shinoow.abyssalcraft.common.entity.shadow;

import com.shinoow.abyssalcraft.common.util.ACParticles;

import com.shinoow.abyssalcraft.registry.ACSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 暗影兽（原作 {@code shadow_beast}，精英）：60 血、10 攻、跟随 42、击退抗性 0.3。
 * <p>
 * 特色是停步「吐暗影焰」：锁定目标 8 格内时每 100 tick 蓄力一次，期间不断对目标造成
 * 随距离衰减的暗影伤害并附加失明 + 缓慢，与 1.12 的 breath 攻击同源。
 */
public class EntityShadowBeast extends EntityShadowBase implements com.shinoow.abyssalcraft.api.entity.IEliteEntity {

    private static final int BREATH_LENGTH = 100;
    /** 蓄力冷却，原作是 -300 才开始，这里等价冷却 300 tick。 */
    private static final int BREATH_COOLDOWN = 300;

    private int breathTimer = -BREATH_COOLDOWN;

    public EntityShadowBeast(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 120D : 60.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 20D : 10.0D)
                // 原作没写移速，落回 EntityLiving 默认 0.7
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 42.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D);
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return ACSounds.SHADOW_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ACSounds.SHADOW_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return this.random.nextFloat() - this.random.nextFloat() * 0.2F + 0.6F;
    }

    @Override
    public void aiStep() {
        LivingEntity target = this.getTarget();

        if (target != null && this.distanceToSqr(target) <= 64.0D && this.breathTimer <= -BREATH_COOLDOWN) {
            this.breathTimer = BREATH_LENGTH;
        }

        if (this.breathTimer > 0) {
            // 吐息期间钉在原地
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.05D, 1.0D, 0.05D));

            if (this.level().isClientSide) {
                this.spawnBreathParticles();
            } else {
                if (this.tickCount % 5 == 0) {
                    this.playSound(SoundEvents.GHAST_SHOOT, 0.5F + this.random.nextFloat(),
                            this.random.nextFloat() * 0.7F + 0.3F);
                }
                if (target != null) {
                    this.breathDamage(target, 200);
                }
            }
        }
        --this.breathTimer;
        super.aiStep();
    }

    private void breathDamage(LivingEntity target, int effectDuration) {
        float damage = (float) Math.max(1.0D, 4.5D - this.distanceTo(target));
        if (target.hurt(this.damageSources().mobAttack(this), damage)) {
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, effectDuration));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, effectDuration, 1));
        }
        // 目标周围的活体也会被波及（原作同样按 1/3 概率扫一遍）
        for (LivingEntity nearby : this.level().getEntitiesOfClass(LivingEntity.class,
                target.getBoundingBox().inflate(2.0D), LivingEntity::isAlive)) {
            if (nearby == target || this.random.nextInt(3) != 0) {
                continue;
            }
            float splash = (float) Math.max(1.0D, 4.5D - this.distanceTo(nearby));
            if (nearby.hurt(this.damageSources().mobAttack(this), splash)) {
                nearby.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100));
                nearby.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            }
        }
    }

    private void spawnBreathParticles() {
        var look = this.getLookAngle();
        for (int i = 0; i < 15; i++) {
            double dx = look.x;
            double dy = look.y;
            double dz = look.z;
            double spread = 5.0D + this.random.nextDouble() * 2.5D;
            double velocity = 0.5D + this.random.nextDouble() * 0.5D;
            dx += this.random.nextGaussian() * 0.0075D * spread;
            dy += this.random.nextGaussian() * 0.0075D * spread;
            dz += this.random.nextGaussian() * 0.0075D * spread;
            com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.LARGE_SMOKE,
                    this.getX() + this.random.nextDouble() - 0.5D,
                    this.getY() + this.getEyeHeight() + this.random.nextDouble() - 0.5D,
                    this.getZ() + this.random.nextDouble() - 0.5D,
                    dx * velocity, dy * velocity, dz * velocity);
        }
    }
}
