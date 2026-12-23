package com.shinoow.abyssalcraft.common.entity.shadow;

import com.shinoow.abyssalcraft.common.util.ACParticles;

import com.shinoow.abyssalcraft.api.entity.IOmotholEntity;
import com.shinoow.abyssalcraft.common.entity.base.EntityMobBase;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 阴影生物基类（原作三个 shadow 家族的公共部分）：
 * 火焰免疫（{@code EntityType} 上开）、免疫中毒、不溺水、持续冒黑烟、仇恨玩家。
 */
abstract class EntityShadowBase extends EntityMobBase implements IOmotholEntity, com.shinoow.abyssalcraft.api.entity.IShadowEntity {

    protected EntityShadowBase(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.35D, true));
        this.goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.35D));
        // 原作 tasks.addTask(5, EntityAIFleeSun(this, 0.35D))
        this.goalSelector.addGoal(5, new net.minecraft.world.entity.ai.goal.FleeSunGoal(this, 0.35D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.35D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(MobEffects.POISON) && super.canBeAffected(effect);
    }

    /** 原作覆写 canBreatheUnderwater；1.21 该方法是 final，这里用水下回满氧气代替。 */
    @Override
    public void aiStep() {
        if (this.isInWater()) {
            this.setAirSupply(this.getMaxAirSupply());
        }
        if (this.level().isClientSide) {
            for (int i = 0; i < 3; i++) {
                double x = this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth() * 1.8D;
                double y = this.getY() + this.random.nextDouble() * this.getBbHeight();
                double z = this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth() * 1.8D;
                com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.LARGE_SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
            }
        }
        super.aiStep();
    }
}
