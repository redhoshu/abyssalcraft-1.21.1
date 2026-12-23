package com.shinoow.abyssalcraft.common.entity.base;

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
 * 怪物通用基类：把原作成千上万次重复的「游泳 + 追打 + 回想巡游 + ��看 + 仇恨玩家」
 * 收敛成一个标准 target/goal 组合，子类只给数值和命中特效。
 */
public abstract class EntityACMonster extends EntityMobBase {

    protected EntityACMonster(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    /** 属性底子：0.35 移速 + 16 跟随距离，与多数原作实体一致。 */
    public static AttributeSupplier.Builder baseAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    /**
     * 原作每个实体都是一串 {@code EntityAIAttackMelee(0.35/1.0, longMemory)} + {@code EntityAIWander(同值)}。
     * <p>
     * 这个参数是「AI 速度修饰」，会和 MOVEMENT_SPEED 属性相乘，<b>不是</b>移动速度属性本身。
     * 早期版本把两者混为一谈（传 0.23 这类属性值进去），结果 0.23×0.23 让怪几乎不动。
     */
    protected void standardGoals(double meleeSpeed, double strollSpeed, boolean longMemory) {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, meleeSpeed, longMemory));
        // 原作绝大多数自定义怪都有 EntityAIMoveTowardsRestriction（1.12 index 2~5，速度与漫游一致）
        this.goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, strollSpeed));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, strollSpeed));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** 近战与漫游同速的常见情况（原作绝大多数实体都是这么写的）。 */
    /** 原作 EntityAIHurtByTarget(this, true)：挨打时把同类一起拉进战斗（修格斯幼体用）。 */
    protected void alertAlliesOnHurt() {
        this.targetSelector.removeAllGoals(goal -> goal instanceof HurtByTargetGoal);
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }
    protected void standardGoals(double speed) {
        this.standardGoals(speed, speed, true);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            this.onHitEffect(living);
        }
        return hit;
    }

    /** 命中后的附加效果（瘟疫、缓慢等），子类覆写。 */
    protected void onHitEffect(LivingEntity target) {
    }
}
