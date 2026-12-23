package com.shinoow.abyssalcraft.common.entity.demon;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 恶魔羊：12 血，免疫火焰，贴图 demon_sheep + demon_sheep_fur。
 */
public class EntityDemonSheep extends EntityDemonAnimal {

    public EntityDemonSheep(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityDemonAnimal.createDemonAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 24D : 12D);
    }

    /** 原作 {@code getAmbientSound}：普通羊的咩叫（音调被基类压到 0.2）。 */
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SHEEP_AMBIENT;
    }

    /** 原作 {@code getHurtSound}：挨打是恶魂惨叫。 */
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GHAST_HURT;
    }

    /** 原作 {@code getDeathSound}：普通羊的死亡声。 */
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SHEEP_DEATH;
    }

    /** 原作 {@code playStepSound}：羊蹄步声，音量 0.15。 */
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SHEEP_STEP, 0.15F, 1.0F);
    }
}
