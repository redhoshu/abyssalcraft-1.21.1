package com.shinoow.abyssalcraft.common.entity.ai;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

/**
 * 以任意生物为目标、且不过滤创造模式玩家的目标 goal（原作
 * {@code EntityAINearestAttackableTarget(EntityLivingBase.class, ...)} 的语义）。
 * <p>
 * 与 {@link GoalAttackAllPlayers} 的区别：目标类型是 {@link LivingEntity}，
 * 给「会打一切非同类」的 Boss 用（扎加罗斯、查加罗斯这类）。
 */
public class GoalAttackAllTargets extends NearestAttackableTargetGoal<LivingEntity> {

    public GoalAttackAllTargets(Mob mob, Predicate<LivingEntity> filter) {
        super(mob, LivingEntity.class, 0, true, false, filter);
        this.targetConditions.selector(e -> !e.isSpectator() && filter.test(e));
    }
}
