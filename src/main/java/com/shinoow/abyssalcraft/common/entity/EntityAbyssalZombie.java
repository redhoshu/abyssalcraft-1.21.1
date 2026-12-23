package com.shinoow.abyssalcraft.common.entity;

import com.shinoow.abyssalcraft.api.entity.ICoraliumEntity;

import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 深渊僵尸（原作 {@code EntityAbyssalZombie}）。
 * <p>
 * 1.21 直接继承 {@link Zombie}：婴儿、阳光自燃、破门、村民转化这些原版行为与原作实现重合，
 * 差异部分（属性、+2 护甲、击杀同类转化、专属音效）在这里覆盖。
 * 受击注魔（珊瑚瘟疫）等状态效果留到 M9。
 */
public class EntityAbyssalZombie extends Zombie implements ICoraliumEntity {

    public EntityAbyssalZombie(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        com.shinoow.abyssalcraft.common.entity.ACHardcoreStats.apply(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.FOLLOW_RANGE, 42.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23000000417232513D)
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 50D : 25.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 12D : 6.0D)
                // 原作 getTotalArmorValue()=super+2（1.12 的 ARMOR 属性不参与减伤，只有这个方法生效），
                // 所以这里的 2 点是等效实现，不是照抄僵尸自带的那 2 点
                .add(Attributes.ARMOR, 2.0D);
    }

    /**
     * 原作 {@code targetTasks.addTask(2, NearestAttackableTarget(EntityZombie.class, true))}：
     * 深渊僵尸会优先撕咬普通僵尸（排除深渊僵尸自身与反物质镜像）。
     */
    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 原作 tasks.addTask(4, EntityAIFleeSun(this, 1.0D))，1.21 的僵尸没有这个目标
        this.goalSelector.addGoal(4, new net.minecraft.world.entity.ai.goal.FleeSunGoal(this, 1.0D));
        // 原作 tasks.addTask(5, EntityAIMoveTowardsRestriction(this, 1.0D))
        this.goalSelector.addGoal(5, new net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal(this, 1.0D));
        // vanilla 僵尸的目标里多了铁傀儡和海龟，原作只有「僵尸 / 玩家 / 村民」，先清空再按原作重建
        this.targetSelector.removeAllGoals(goal -> true);
        this.targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(
                this, Zombie.class, 10, true, false,
                z -> !(z instanceof EntityAbyssalZombie)));
        this.targetSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(
                this, net.minecraft.world.entity.player.Player.class, true));
        this.targetSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(
                this, net.minecraft.world.entity.npc.Villager.class, false));
    }

    /** 原作固定 +2 护甲，上限 20。 */    @Override
    public int getArmorValue() {
        return Math.min(super.getArmorValue() + 2, 20);
    }

    /**
     * 原作 {@code attackEntityAsMob}：命中即让目标染上珊瑚瘟疫（荒原之海内无条件，
     * 其它维度看 {@code shouldInfect}），空手自燃时还会按难度点燃目标。
     */
    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (!hit) {
            return false;
        }
        if (target instanceof LivingEntity living) {
            boolean wasteland = this.level().dimension()
                    .equals(com.shinoow.abyssalcraft.common.world.ACDimensionIds.ABYSSAL_WASTELAND);
            if ((wasteland || com.shinoow.abyssalcraft.config.ACConfig.coraliumPlagueSpreading())
                    && !(living instanceof ICoraliumEntity)) {
                ACPlague.coralium(living, 100);
            }
            if (this.getMainHandItem().isEmpty() && this.isOnFire()) {
                int id = this.level().getDifficulty().getId();
                if (this.getRandom().nextFloat() < id * 0.3F) {
                    living.setRemainingFireTicks(2 * id * 20);
                }
            }
        }
        return true;
    }

    /**
     * 击杀僵尸/玩家/村民时，把尸体换成深渊僵尸（普通难度 50%、困难必换）。
     */
    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity entity) {
        boolean result = super.killedEntity(level, entity);
        Difficulty difficulty = level.getDifficulty();
        boolean convertable = entity instanceof Zombie || entity instanceof Player || entity instanceof Villager;
        if ((difficulty == Difficulty.NORMAL || difficulty == Difficulty.HARD) && convertable) {
            if (difficulty != Difficulty.HARD && this.random.nextBoolean()) {
                return result;
            }
            EntityAbyssalZombie replacement = ACEntities.ABYSSAL_ZOMBIE.get().create(level);
            if (replacement != null) {
                replacement.moveTo(entity.getX(), entity.getY(), entity.getZ(),
                        entity.getYRot(), entity.getXRot());
                if (entity.isBaby()) {
                    replacement.setBaby(true);
                }
                level.addFreshEntity(replacement);
                level.levelEvent(null, 1026, entity.blockPosition(), 0);
                entity.discard();
            }
        }
        return result;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ACSounds.ABYSSAL_ZOMBIE_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return ACSounds.ABYSSAL_ZOMBIE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ACSounds.ABYSSAL_ZOMBIE_DEATH.get();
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
