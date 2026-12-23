package com.shinoow.abyssalcraft.common.entity.ghoul;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 恐惧食尸鬼（原作 {@code EntityDreadedGhoul}）：35 血、6 攻、免疫火焰，会攻击普通/深渊食尸鬼。
 */
public class EntityDreadedGhoul extends EntityGhoulBase {

    public EntityDreadedGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.goalSelector.addGoal(3, new FleeSunGoal(this, 1.0D));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, EntityGhoul.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, EntityDepthsGhoul.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createGhoulAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 70D : 35.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 12D : 6.0D);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void onAttacking(LivingEntity target) {
        // 原作施加恐惧瘟疫，等状态效果（M9）落地后接上
    }
}
