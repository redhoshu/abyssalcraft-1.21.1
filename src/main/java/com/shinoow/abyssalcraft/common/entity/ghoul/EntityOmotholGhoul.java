package com.shinoow.abyssalcraft.common.entity.ghoul;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 奥莫索食尸鬼（原作 {@code EntityOmotholGhoul}）：体型 1.3 × 2.7 的大号变体，
 * 60 血、15 攻、跟随 64、0.2 击退抗性，命中附带缓慢 5s / 失明 1s / 夜视 1s，免疫中毒。
 */
public class EntityOmotholGhoul extends EntityGhoulBase {

    public EntityOmotholGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createGhoulAttributes()
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D)
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 120D : 60.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 30D : 15.0D);
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    @Override
    public float getVoicePitch() {
        return this.random.nextFloat() - this.random.nextFloat() * 0.2F + 0.6F;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    public void onAttacking(LivingEntity target) {
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100));
        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20));
        target.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20));
    }
}
