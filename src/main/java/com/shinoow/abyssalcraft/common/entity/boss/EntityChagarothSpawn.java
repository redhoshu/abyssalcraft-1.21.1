package com.shinoow.abyssalcraft.common.entity.boss;

import com.shinoow.abyssalcraft.api.entity.IDreadEntity;
import com.shinoow.abyssalcraft.common.entity.ACPlague;
import com.shinoow.abyssalcraft.common.entity.base.EntityACMonster;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 查加罗斯之子（原作 {@code chagaroth_spawn}）：0.6×0.6、30 血、8 攻、移速 0.45，爬墙。
 */
public class EntityChagarothSpawn extends EntityACMonster implements IDreadEntity {

    public EntityChagarothSpawn(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.standardGoals(0.35D);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 60D : 30.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 16D : 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.45D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1D);
    }

    @Override
    protected void onHitEffect(LivingEntity target) {
        ACPlague.dread(target, 100);
    }

    // ---------------------------------------------------------------- 音效（原作三件套走 dreadspawn 音效）

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return com.shinoow.abyssalcraft.registry.ACSounds.DREADSPAWN_AMBIENT.get();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return com.shinoow.abyssalcraft.registry.ACSounds.DREADSPAWN_HURT.get();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return com.shinoow.abyssalcraft.registry.ACSounds.DREADSPAWN_DEATH.get();
    }
}
