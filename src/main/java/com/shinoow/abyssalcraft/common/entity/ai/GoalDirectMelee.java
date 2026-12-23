package com.shinoow.abyssalcraft.common.entity.ai;

import java.util.EnumSet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

/**
 * 「贴上去就打」的近战 goal：不依赖寻路能不能算出路径。
 *
 * <p>1.21 的 {@link net.minecraft.world.entity.ai.goal.MeleeAttackGoal} 在
 * {@code canUse()} 里要求 {@code createPath(target) != null} 或已经站在攻击距离内，
 * 否则整套攻击逻辑根本不会启动。对于碰撞箱很大、目标又贴脸站的 Boss，
 * 寻路经常直接返回 {@code null}（目标就在同一格），于是它们会「锁定玩家但永远不动手」——
 * 这正是萨克索斯、查加罗斯站桩不打人的原因。</p>
 *
 * <p>这里用 {@code MoveControl} 直线贴近（不走寻路），进入攻击距离后按
 * {@link PathfinderMob#doHurtTarget} 出手，间隔 20 tick（与原版近战一致）。</p>
 */
public class GoalDirectMelee extends Goal {

    private final PathfinderMob mob;
    private final double speed;
    /** 攻击距离额外系数：1.0 = 原版公式，扎加罗斯用 1.5（原作 EntityAIChagarothAttackMelee）。 */
    private final float reachScale;
    private int attackCooldown;

    public GoalDirectMelee(PathfinderMob mob, double speed) {
        this(mob, speed, 1.0F);
    }

    public GoalDirectMelee(PathfinderMob mob, double speed, float reachScale) {
        this.mob = mob;
        this.speed = speed;
        this.reachScale = reachScale;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        // 创造模式玩家照样追、照样打（打不掉血而已），与原作 1.12 的 targetTasks 一致
        return !(target instanceof Player player && player.isSpectator());
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.attackCooldown = 0;
        this.mob.setAggressive(true);
    }

    @Override
    public void stop() {
        this.mob.setAggressive(false);
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double distSqr = this.mob.distanceToSqr(target);
        double reach = this.reachSqr(target);
        if (distSqr > reach) {
            // 寻路能走就走路（会绕障碍、会爬墙），走不动就直接朝目标推
            if (this.mob.getNavigation().isDone() && !this.mob.getNavigation().moveTo(target, this.speed)) {
                this.mob.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), this.speed);
            } else if (this.mob.getNavigation().isDone()) {
                this.mob.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), this.speed);
            }
        } else {
            this.mob.getNavigation().stop();
            if (this.attackCooldown <= 0) {
                this.mob.swing(InteractionHand.MAIN_HAND);
                this.mob.doHurtTarget(target);
                this.attackCooldown = 20;
            }
        }
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
    }

    private double reachSqr(LivingEntity target) {
        double width = this.mob.getBbWidth() * this.reachScale;
        return width * 2.0D * width * 2.0D + target.getBbWidth();
    }
}
