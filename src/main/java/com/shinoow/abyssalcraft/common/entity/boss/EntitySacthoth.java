package com.shinoow.abyssalcraft.common.entity.boss;

import com.shinoow.abyssalcraft.common.util.ACParticles;

import com.shinoow.abyssalcraft.api.entity.IOmotholEntity;
import com.shinoow.abyssalcraft.common.entity.base.EntityClimbingMonster;
import com.shinoow.abyssalcraft.common.util.BossDialog;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import com.shinoow.abyssalcraft.common.entity.ai.GoalAttackAllPlayers;
import com.shinoow.abyssalcraft.common.entity.ai.GoalDirectMelee;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 萨克索斯（原作 {@code EntitySacthoth}）：奥莫索尔的阴影猎手。
 * <p>
 * 1:1 对照：移速 0.799 会爬墙；30 格内的非创造玩家持续失明；玩家跑出 50 格时
 * 直接传送到 30 格外继续贴脸；8 格内会喷「阴影烈焰」（掉血 + 失明/缓慢）；
 * 受击单次封顶 30，爆炸与箭矢免疫；死亡演出 200 tick，末了掉噬魂之刃并放出三只阴影。
 */
public class EntitySacthoth extends EntityClimbingMonster implements IOmotholEntity {

    private static final EntityDataAccessor<Integer> SHADOW_FLAME_TIMER =
            SynchedEntityData.defineId(EntitySacthoth.class, EntityDataSerializers.INT);

    public int deathTicks;
    private final BossBarHelper bar;

    public EntitySacthoth(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.bar = new BossBarHelper(this.getDisplayName());
        this.setPersistenceRequired();
        // 原作 tasks：2 近战 0.35 / 3 走近据点 0.35 / 4 巡游 0.35 / 5 闲看 5 盯玩家 8 格；
        // targetTasks：1 受击反击 / 2 锁定最近的玩家。之前这里漏了整套 goalSelector，
        // 导致它能锁定玩家却没有任何攻击/移动动作，只能原地站着。
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new GoalDirectMelee(this, 0.35D));
        this.goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.35D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.35D));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // 原作只以玩家为目标，且不过滤创造模式（打不动但会追）。
        this.targetSelector.addGoal(2, new GoalAttackAllPlayers(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 600D : 300D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 30D : 15D)
                .add(Attributes.MOVEMENT_SPEED, 0.799D)
                // 原作 getTotalArmorValue() 直接 return 20
                .add(Attributes.ARMOR, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4D)
                .add(Attributes.FOLLOW_RANGE, 160.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHADOW_FLAME_TIMER, -1);
    }

    public int getShadowFlameTimer() {
        return this.entityData.get(SHADOW_FLAME_TIMER);
    }

    public void setShadowFlameTimer(int value) {
        this.entityData.set(SHADOW_FLAME_TIMER, value);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DeathTicks", this.deathTicks);
        tag.putInt("ShadowFlameTimer", this.getShadowFlameTimer());
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.deathTicks = tag.getInt("DeathTicks");
        this.setShadowFlameTimer(tag.getInt("ShadowFlameTimer"));
    }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty, MobSpawnType reason,
            @Nullable net.minecraft.world.entity.SpawnGroupData data) {
        data = super.finalizeSpawn(level, difficulty, reason, data);
        com.shinoow.abyssalcraft.common.util.ACHalloween.applyDamageBoost(this, 8.0D);
        return data;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bar.removePlayer(player);
    }

    // ---------------------------------------------------------------- 免疫

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(DamageTypes.EXPLOSION) || source.is(DamageTypes.PLAYER_EXPLOSION)
                || source.is(DamageTypes.ARROW) || source.is(DamageTypes.MOB_PROJECTILE)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (amount > 30.0F) {
            amount = 10.0F + this.random.nextInt(10);
        }
        if (this.getY() <= this.level().getMinBuildHeight()) {
            if (!this.level().isClientSide) {
                this.discard();
            }
            return false;
        }
        // 原作：爆炸和弹射物打不动它，但会出声嘲讽（原作写在客户端分支里，1.21 由服务端广播）
        boolean dialogs = ACConfig.SHOW_BOSS_DIALOGS.get() && this.level() instanceof ServerLevel;
        if (source.is(DamageTypes.EXPLOSION) || source.is(DamageTypes.PLAYER_EXPLOSION)
                || source.is(DamageTypes.BAD_RESPAWN_POINT)) {
            if (dialogs && this.level() instanceof ServerLevel explosionLevel) {
                BossDialog.sacthoth(explosionLevel, Component.translatable("message.sacthoth.damage.explosion"));
            }
            return false;
        }
        if (source.is(DamageTypes.ARROW) || source.is(DamageTypes.TRIDENT)
                || source.is(DamageTypes.THROWN) || source.is(DamageTypes.MOB_PROJECTILE)
                || source.is(DamageTypes.FIREBALL) || source.is(DamageTypes.UNATTRIBUTED_FIREBALL)
                || source.is(DamageTypes.WITHER_SKULL) || source.is(DamageTypes.FIREWORKS)) {
            if (dialogs && this.level() instanceof ServerLevel projectileLevel) {
                BossDialog.sacthoth(projectileLevel, Component.translatable("message.sacthoth.damage.projectile"));
            }
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect().value() != MobEffects.POISON.value()
                && effect.getEffect().value() != MobEffects.HUNGER.value()
                && super.canBeAffected(effect);
    }

    // ---------------------------------------------------------------- 主循环

    @Override
    public void aiStep() {
        if (!this.level().isClientSide) {
            this.bar.update(this);
        }

        LivingEntity target = this.getTarget();
        if (target != null) {
            this.tickShadowFlame(target);
            this.tickTeleport(target);
        }
        // 原作 onLivingUpdate：ticksExisted % sacthothHealingPace == 0 时 heal(sacthothHealingAmount)
        if (!this.level().isClientSide) {
            int healAmount = com.shinoow.abyssalcraft.config.ACConfig.num(
                    com.shinoow.abyssalcraft.config.ACConfig.SACTHOTH_HEALING_AMOUNT);
            int healPace = com.shinoow.abyssalcraft.config.ACConfig.num(
                    com.shinoow.abyssalcraft.config.ACConfig.SACTHOTH_HEALING_PACE);
            if (healAmount > 0 && healPace > 0 && this.isAlive() && this.tickCount % healPace == 0) {
                this.heal(healAmount);
            }
        }
        if (!this.level().isClientSide && this.tickCount % 10 == 0) {
            for (Player player : this.level().getEntitiesOfClass(Player.class,
                    this.getBoundingBox().inflate(30.0D), p -> !p.isCreative() && !p.isSpectator())) {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
            }
        }
        if (this.getShadowFlameTimer() > 0) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.05D, 1.0D, 0.05D));
        }
        this.setShadowFlameTimer(this.getShadowFlameTimer() - 1);
        super.aiStep();
    }

    /** 阴影烈焰：贴脸 8 格内蓄力 100 tick，期间每 5 tick 播恶魂射击，命中掉血 + 失明缓慢。 */
    private void tickShadowFlame(LivingEntity target) {
        if (this.distanceToSqr(target) < 64.0D && this.getShadowFlameTimer() <= -300) {
            this.setShadowFlameTimer(100);
        }
        int timer = this.getShadowFlameTimer();
        if (timer <= 0) {
            return;
        }
        if (!this.level().isClientSide) {
            this.level().broadcastEntityEvent(this, (byte) 23);
            if (timer % 5 == 0) {
                this.playSound(SoundEvents.GHAST_SHOOT, 5.0F, this.random.nextFloat() * 0.4F + 0.8F);
            }
            if (timer % 10 == 0) {
                Entity hit = this.lookTarget(2.0D + this.random.nextDouble() * 8.0D);
                AABB box = hit != null ? hit.getBoundingBox().inflate(2.0D) : this.getBoundingBox().inflate(8.0D);
                for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, box,
                        e -> e != this && e.isAlive() && !(e instanceof IOmotholEntity))) {
                    if (this.random.nextInt(3) != 0 && victim != hit) {
                        continue;
                    }
                    float damage = (float) (7.5D - this.distanceTo(victim));
                    if (damage > 0.0F && victim.hurt(this.damageSources().magic(), damage)) {
                        victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, victim == target ? 200 : 100, 0));
                        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                                victim == target ? 200 : 100, 1));
                    }
                }
            }
        }
        if (timer == 1) {
            this.setShadowFlameTimer(-300);
        }
    }

    /** 玩家拉开 50 格就贴到 30 格外。 */
    private void tickTeleport(LivingEntity target) {
        if (this.level().isClientSide || this.distanceToSqr(target) <= 2500.0D) {
            return;
        }
        double dx = this.getX() - target.getX();
        double dz = this.getZ() - target.getZ();
        double dy = this.getY() - target.getY();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double x;
        double y = target.getY();
        double z;
        int distance = 30;
        if (Math.abs(dx) > Math.abs(dz)) {
            x = target.getX() + Math.signum(dx) * distance;
            z = target.getZ();
        } else {
            x = target.getX();
            z = target.getZ() + Math.signum(dz) * distance;
        }
        if (Math.abs(dy) > 20.0D) {
            y = target.getY() + Math.signum(dy) * 30.0D;
        }
        if (this.randomTeleport(x, y, z, true)) {
            this.playSound(SoundEvents.ENDERMAN_TELEPORT, 5.0F, 0.5F);
        }
    }

    @Nullable
    private Entity lookTarget(double range) {
        Vec3 from = this.getEyePosition();
        Vec3 to = from.add(this.getLookAngle().scale(range));
        AABB search = this.getBoundingBox().inflate(range).expandTowards(this.getLookAngle().scale(range));
        EntityHitResult result = ProjectileUtil.getEntityHitResult(this, from, to, search,
                e -> e instanceof LivingEntity living && !(e instanceof IOmotholEntity), 8.0F);
        return result != null ? result.getEntity() : null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        // 原作：烈焰人的叫声
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        // 原作：烈焰人的挨打声
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        // 原作：模组自定义的萨克索斯死亡音（ACSounds.SACTOTH_DEATH）
        return com.shinoow.abyssalcraft.registry.ACSounds.SACTOTH_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return 5.0F;
    }

    // ---------------------------------------------------------------- 死亡

    @Override
    protected void tickDeath() {
        ++this.deathTicks;
        ++this.deathTime;
        int ticks = this.deathTicks;
        for (int i = 0; i < 10; ++i) {
            com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.LARGE_SMOKE,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 4.0D,
                    this.getY() + this.random.nextDouble() * 3.0D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 4.0D, 0.0D, 0.0D, 0.0D);
            com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.SMOKE,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 4.0D,
                    this.getY() + this.random.nextDouble() * 3.0D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 4.0D, 0.0D, 0.0D, 0.0D);
        }
        if (!this.level().isClientSide) {
            ServerLevel server = (ServerLevel) this.level();
            if (ticks > 150 && ticks % 5 == 0) {
                int remaining = 500;
                while (remaining > 0) {
                    int split = Math.min(remaining, 50);
                    remaining -= split;
                    server.addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(
                            server, this.getX(), this.getY(), this.getZ(), split));
                }
            }
            if (ticks == 100 || ticks == 120 || ticks == 140 || ticks == 160 || ticks == 180) {
                this.dropItem(ACItems.SHADOW_FRAGMENT.get(), 4);
                this.dropItem(ACItems.SHADOW_GEM_SHARD.get(), 2);
                this.dropItem(ACItems.SHADOW_GEM.get(), 1);
                this.dropItem(ACItems.SHARD_OF_OBLIVION.get(), 1);
            }
            if (ticks == 100) {
                this.spawnMinion(server, ACEntities.SHADOW_CREATURE.get().create(server));
            }
            if (ticks == 160) {
                this.spawnMinion(server, ACEntities.SHADOW_MONSTER.get().create(server));
            }
            if (ticks == 200) {
                this.spawnMinion(server, ACEntities.SHADOW_BEAST.get().create(server));
            }
            if (ticks == 200) {
                this.dropItem(ACItems.SACTHOTHS_SOUL_HARVESTING_BLADE.get(), 1);
                this.bar.removeAll();
                this.discard();
            }
        }
    }

    private void spawnMinion(ServerLevel server, @Nullable Mob minion) {
        if (minion == null) {
            return;
        }
        minion.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
        server.addFreshEntity(minion);
        minion.finalizeSpawn(server, server.getCurrentDifficultyAt(this.blockPosition()),
                MobSpawnType.MOB_SUMMONED, null);
    }

    private void dropItem(net.minecraft.world.item.Item item, int count) {
        this.level().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(this.level(),
                this.getX() + (this.random.nextDouble() - 0.5D) * 2.0D,
                this.getY() + 1.0D + this.random.nextDouble(),
                this.getZ() + (this.random.nextDouble() - 0.5D) * 2.0D, new ItemStack(item, count)));
    }
}


