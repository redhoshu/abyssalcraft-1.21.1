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
 * 恶魔牛：15 血 / 移速 0.35 / 2 点攻击，免疫火焰，贴图 demon_cow。
 */
public class EntityDemonCow extends EntityDemonAnimal {

    public EntityDemonCow(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityDemonAnimal.createDemonAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 30D : 15D);
    }

    /** 原作 {@code getAmbientSound}：普通牛的叫声（音调被基类压到 0.2）。 */
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.COW_AMBIENT;
    }

    /** 原作 {@code getHurtSound}：挨打是恶魂惨叫。 */
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GHAST_HURT;
    }

    /** 原作 {@code getDeathSound}：普通牛的死亡声。 */
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COW_DEATH;
    }

    /** 原作 {@code playStepSound}：牛蹄步声，音量 0.15。 */
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.COW_STEP, 0.15F, 1.0F);
    }

    /** 原作 {@code getSoundVolume}：牛叫得闷，音量只有 0.4。 */
    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }
}
