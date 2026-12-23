package com.shinoow.abyssalcraft.common.entity.shadow;

import com.shinoow.abyssalcraft.registry.ACSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 阴影巨兽（原作 shadow_monster）：40 血、8 攻、跟随 42、击退抗性 0.2。
 */
public class EntityShadowMonster extends EntityShadowBase {

    public EntityShadowMonster(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 80D : 40.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 16D : 8.0D)
                // 原作没写移速，落回 EntityLiving 默认 0.7
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 42.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return ACSounds.SHADOW_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ACSounds.SHADOW_DEATH.get();
    }

    /** 原作叫声音调是随机的尖细声，这里按同一区间抖动。 */
    @Override
    public float getVoicePitch() {
        return this.random.nextFloat() - this.random.nextFloat() * 0.2F + 0.9F;
    }
}
