package com.shinoow.abyssalcraft.common.entity.ghoul;

import com.shinoow.abyssalcraft.common.util.ACParticles;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 暗影食尸鬼（原作 {@code EntityShadowGhoul}）：35 血、6 攻，无叫声、免疫中毒，
 * 身上持续冒暗影粒子，渲染时按自身亮度半透明。
 */
public class EntityShadowGhoul extends EntityGhoulBase implements com.shinoow.abyssalcraft.api.entity.IShadowEntity {

    public EntityShadowGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.goalSelector.addGoal(3, new FleeSunGoal(this, 1.0D));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createGhoulAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 70D : 35.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 12D : 6.0D);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    public void aiStep() {
        if (this.level().isClientSide) {
            for (int i = 0; i < 2; i++) {
                double x = this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth() * 1.6D;
                double y = this.getY() + this.random.nextDouble() * this.getBbHeight();
                double z = this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth() * 1.6D;
                com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
            }
        }
        super.aiStep();
    }

    @Override
    public void onAttacking(LivingEntity target) {
        // 无附加效果
    }
}
