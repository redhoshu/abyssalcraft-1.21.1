package com.shinoow.abyssalcraft.common.entity.ghoul;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 食尸鬼（原作 {@code EntityGhoul}）：30 血、5 攻，阳光下着火并躲避。
 */
public class EntityGhoul extends EntityGhoulBase {

    public EntityGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        // 原作 {@code if(ACConfig.ghouls_burn) tasks.addTask(3, new EntityAIFleeSun(...))}
        if (com.shinoow.abyssalcraft.config.ACConfig.flag(
                com.shinoow.abyssalcraft.config.ACConfig.GHOULS_BURN)) {
            this.goalSelector.addGoal(3, new FleeSunGoal(this, 1.0D));
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createGhoulAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 60D : 30.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 10D : 5.0D);
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide && this.isAlive() && this.isSunBurnTick()
                && com.shinoow.abyssalcraft.config.ACConfig.flag(
                        com.shinoow.abyssalcraft.config.ACConfig.GHOULS_BURN)) {
            this.igniteForSeconds(8F);
        }
        super.aiStep();
    }

    @Override
    public void onAttacking(LivingEntity target) {
        // 基础食尸鬼没有附加效果
    }
}
