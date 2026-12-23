package com.shinoow.abyssalcraft.common.entity.ghoul;

import com.shinoow.abyssalcraft.common.entity.base.EntityMobBase;
import com.shinoow.abyssalcraft.registry.ACSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
 * 食尸鬼基类（原作 {@code EntityGhoulBase}）。
 * <p>
 * 数值 1:1：跟随距离 42、移速 0.23、体型 0.9 × 1.7、亡灵生物。
 * 原作的硬核套装/万圣节增伤/装备拾取策略暂缓，等配置与装备体系（M9/M10）落地。
 */
public abstract class EntityGhoulBase extends EntityMobBase {

    protected EntityGhoulBase(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createGhoulAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 42.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23000000417232513D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, EntityGhoulBase.class, 8.0F));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        // 原作双击挥臂，让长臂动画在攻击时张开
        this.swing(InteractionHand.MAIN_HAND);
        this.swing(InteractionHand.OFF_HAND);
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            onAttacking(living);
        }
        return hit;
    }

    /** 命中后的额外效果，由子类实现。 */
    public abstract void onAttacking(LivingEntity target);

    @Override
    protected SoundEvent getAmbientSound() {
        return ACSounds.GHOUL_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ACSounds.GHOUL_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ACSounds.GHOUL_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    /**
     * 亡灵标记：1.21 移除了 {@code MobType}，治疗/伤害反转由这个方法表达。
     */
    @Override
    public boolean isInvertedHealAndHarm() {
        return true;
    }


    /** 原作 onInitialSpawn：硬核模式必拾取，否则按难度 55% 概率拾取。 */
    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(
            net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,
            net.minecraft.world.entity.MobSpawnType spawnType,
            @javax.annotation.Nullable net.minecraft.world.entity.SpawnGroupData data) {
        net.minecraft.world.entity.SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, data);
        float f = difficulty.getSpecialMultiplier();
        this.setCanPickUpLoot(com.shinoow.abyssalcraft.config.ACConfig.hardcore()
                || this.getRandom().nextFloat() < 0.55F * f);
        return result;
    }
}
