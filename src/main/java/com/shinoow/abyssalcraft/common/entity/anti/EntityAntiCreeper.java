package com.shinoow.abyssalcraft.common.entity.anti;

import com.shinoow.abyssalcraft.api.entity.IAntiEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 反苦力怕（原作 {@code EntityAntiCreeper}）：30 血 / 移速 0.25 / 爆炸半径 10。
 * <p>
 * 原作的爆炸逻辑是自写的（{@code explosionRadius = 10}，爆炸当量按引信进度缩放），
 * 原版苦力怕的半径写死在私有字段里改不了，所以这里继承 {@link Monster} 并复刻引爆计时。
 */
public class EntityAntiCreeper extends Monster implements IAntiEntity {

    private static final int MAX_SWELL = 30;
    private static final float EXPLOSION_RADIUS = 10.0F;

    private int swell;
    private int oldSwell;

    public EntityAntiCreeper(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        com.shinoow.abyssalcraft.common.entity.ACHardcoreStats.apply(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 60D : 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                // 原作没写跟随范围，落回 EntityMob 默认 16（1.21 Monster 默认是 35，需显式写回）
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SwellGoal(this));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Ocelot.class, 6.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Creeper.class, true,
                target -> !(target instanceof IAntiEntity)));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }

    @Override
    public void tick() {
        this.oldSwell = this.swell;
        super.tick();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isAlive() && this.swell > 0) {
            if (this.swell >= MAX_SWELL) {
                this.explode();
                return;
            }
            this.swell++;
        }
    }

    private void explode() {
        if (!this.level().isClientSide) {
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), EXPLOSION_RADIUS,
                    Level.ExplosionInteraction.MOB);
        }
        this.discard();
    }

    public float getSwelling(float partialTicks) {
        return net.minecraft.util.Mth.lerp(partialTicks, (float) this.oldSwell, (float) this.swell) / (MAX_SWELL - 2);
    }

    void setSwellTarget(boolean swellUp) {
        if (swellUp) {
            if (this.swell == 0) {
                this.playSound(SoundEvents.CREEPER_PRIMED, 1.0F, 0.5F);
            }
            this.swell = Math.max(this.swell, 1);
        } else if (this.swell > 0) {
            this.swell = 0;
        }
    }

    /** 同族反物质不互相伤害。 */
    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (source.getEntity() instanceof IAntiEntity) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void doPush(Entity entity) {
        if (AntiAnnihilation.tryAnnihilate(this, entity, entity instanceof Creeper && !(entity instanceof IAntiEntity))) {
            return;
        }
        super.doPush(entity);
    }

    // ---------------------------------------------------------------- 音效

    /** 原作 {@code getHurtSound}：苦力怕的挨打声。 */
    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.CREEPER_HURT;
    }

    /** 原作 {@code getDeathSound}：苦力怕的死亡声。 */
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CREEPER_DEATH;
    }

    /** 贴近目标就开始膨胀，目标走远则泄气——对应原作 {@code EntityAIAntiCreeperSwell}。 */
    private static class SwellGoal extends Goal {

        private final EntityAntiCreeper creeper;

        SwellGoal(EntityAntiCreeper creeper) {
            this.creeper = creeper;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.creeper.getTarget();
            return target != null && this.creeper.distanceToSqr(target) < 9.0D;
        }

        @Override
        public void start() {
            this.creeper.setSwellTarget(true);
        }

        @Override
        public void stop() {
            this.creeper.setSwellTarget(false);
        }
    }
}
