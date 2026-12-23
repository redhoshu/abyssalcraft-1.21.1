package com.shinoow.abyssalcraft.common.entity;

import com.shinoow.abyssalcraft.api.entity.ICoraliumEntity;
import com.shinoow.abyssalcraft.common.entity.projectile.EntityInkProjectile;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 珊瑚鱿鱼（原作 {@code coralium_squid}）：普通鱿鱼 + 墨汁弹远程攻击 + 碰撞传播珊瑚瘟疫。
 * <p>
 * 对齐原作 {@code EntityCoraliumSquid}：{@code EntityAIAttackRanged(this, 0.6D, 80, 8.0F)}、
 * 7 格内非创造玩家设为攻击目标、目标超过 8 格清除、碰撞给非珊瑚生物挂 100 tick 珊瑚瘟疫。
 */
public class EntityCoraliumSquid extends Squid implements ICoraliumEntity, RangedAttackMob {

    public EntityCoraliumSquid(EntityType<? extends Squid> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 原作 tasks.addTask(1, new EntityAIAttackRanged(this, 0.6D, 80, 8.0F))
        this.goalSelector.addGoal(1, new RangedAttackGoal(this, 0.6D, 80, 8.0F));
    }

    /** 原作 {@code attackEntityWithRangedAttack}：吐墨汁弹，1.6 速度 / 12 散布。 */
    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        EntityInkProjectile ink = new EntityInkProjectile(this.level(), this);
        double dx = target.getX() - this.getX();
        double dy = target.getY() + target.getEyeHeight() - 1.1D - ink.getY();
        double dz = target.getZ() - this.getZ();
        float arc = Mth.sqrt((float) (dx * dx + dz * dz)) * 0.2F;
        ink.shoot(dx, dy + arc, dz, 1.6F, 12.0F);
        this.playSound(SoundEvents.SQUID_AMBIENT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(ink);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        // 原作 onLivingUpdate：7 格内非创造玩家成为目标，超出 8 格放弃
        Player player = this.level().getNearestPlayer(this, 7.0D);
        if (player != null && !player.isCreative()) {
            this.setTarget(player);
        }
        if (this.getTarget() instanceof Player current && this.distanceTo(current) > 8.0F) {
            this.setTarget(null);
        }
        // 原作 collideWithEntity：碰到非珊瑚生物即传染珊瑚瘟疫
        if (this.tickCount % 10 == 0) {
            for (LivingEntity nearby : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.3D))) {
                if (nearby != this && !(nearby instanceof ICoraliumEntity)) {
                    ACPlague.coralium(nearby, 100);
                }
            }
        }
    }
}
