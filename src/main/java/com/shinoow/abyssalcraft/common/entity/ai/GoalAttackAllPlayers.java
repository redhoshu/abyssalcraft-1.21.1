package com.shinoow.abyssalcraft.common.entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

/**
 * 锁定玩家（含创造模式）的目标 goal。
 * <p>
 * 1.21 的 {@link NearestAttackableTargetGoal} 默认带 {@code EntitySelector.NO_CREATIVE_OR_SPECTATOR}
 * 过滤，创造模式玩家永远不会被选成目标；而原作的 {@code EntityAINearestAttackableTarget}
 * 不做这层过滤——创造玩家照样被锁定、照样被追着打，只是打不掉血（原作的失明效果也专门
 * 判断过 {@code capabilities.isCreativeMode}，说明作者就是按「创造玩家会在场且被攻击」写的）。
 * <p>
 * 这里把选择器换回「除旁观者之外的所有玩家」，使行为与原作一致。
 */
public class GoalAttackAllPlayers extends NearestAttackableTargetGoal<Player> {

    public GoalAttackAllPlayers(Mob mob) {
        super(mob, Player.class, true);
        this.targetConditions.selector(e -> !e.isSpectator());
    }

    /** 带自定义筛子的版本（原作按实体条件过滤时用）。 */
    public GoalAttackAllPlayers(Mob mob, java.util.function.Predicate<Player> filter) {
        super(mob, Player.class, true, false);
        this.targetConditions.selector(e -> e instanceof Player p && !p.isSpectator() && filter.test(p));
    }
}
