package com.shinoow.abyssalcraft.common.entity.shadow;

import com.shinoow.abyssalcraft.registry.ACSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 阴影爬行者（原作 shadow_creature）：0.5×1.0、40 血、6 攻、击退抗性 0.2。
 */
public class EntityShadowCreature extends EntityShadowBase {

    public EntityShadowCreature(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 40D : 20D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 12D : 6D)
                // 原作没写移速，落回 EntityLiving 默认 0.7
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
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
        return this.random.nextFloat() - this.random.nextFloat() * 0.2F + 1.3F;
    }
}
