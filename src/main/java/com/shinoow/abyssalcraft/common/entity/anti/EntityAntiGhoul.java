package com.shinoow.abyssalcraft.common.entity.anti;

import com.shinoow.abyssalcraft.api.entity.IAntiEntity;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityDepthsGhoul;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityDreadedGhoul;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityGhoul;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityGhoulBase;
import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 反食尸鬼（原作 {@code EntityAntiGhoul}）：食尸鬼家族的反物质镜像。
 * <p>
 * 45 血 / 5 攻（硬核模式 90 / 10，等配置体系）、命中额外 1.5 伤害，
 * 主动猎杀食尸鬼一家；撞上非反物质的食尸鬼会直接湮灭爆炸。
 */
public class EntityAntiGhoul extends EntityGhoulBase implements IAntiEntity {

    public EntityAntiGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createGhoulAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 90D : 45.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 10D : 5.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 原作额外三条：盯着其他反物质生物、猎杀食尸鬼
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, EntityDepthsGhoul.class, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, EntityGhoul.class, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, EntityDreadedGhoul.class, true));
    }

    @Override
    public void onAttacking(LivingEntity target) {
        // 原作 getBonusDamage() = 1.5F
        target.hurt(this.damageSources().mobAttack(this), 1.5F);
    }

    @Override
    protected void doPush(Entity entity) {
        if (AntiAnnihilation.tryAnnihilate(this, entity, entity instanceof EntityGhoulBase)) {
            return;
        }
        super.doPush(entity);
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return true;
    }

    @SuppressWarnings("unused")
    private static EntityType<EntityAntiGhoul> type() {
        return ACEntities.ANTI_GHOUL.get();
    }
}
