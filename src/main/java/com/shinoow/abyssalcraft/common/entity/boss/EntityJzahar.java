package com.shinoow.abyssalcraft.common.entity.boss;

import com.shinoow.abyssalcraft.common.util.ACParticles;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.entity.IOmotholEntity;
import com.shinoow.abyssalcraft.common.entity.base.EntityACMonster;
import com.shinoow.abyssalcraft.common.util.BossDialog;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEffects;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import com.shinoow.abyssalcraft.registry.ACSounds;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import com.shinoow.abyssalcraft.common.entity.ai.GoalAttackAllPlayers;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import com.shinoow.abyssalcraft.common.block.RitualAltarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 杰扎哈（原作 {@code EntityJzahar}）：奥莫索尔的守门人。
 * <p>
 * 四个技能对应原作的五条计时器：喊叫（冲击波掀飞）、地震（地面持续抖 + 缓慢/反胃）、
 * 内爆（在目标周围生成内爆点）、黑洞（在目标旁边开洞）；每次放完进 100 tick 冷却。
 * 死亡演出 800 tick：先把周围生物往里吸，再在 790 tick 拆掉 9×9×9 地形，
 * 把 3×3 内的玩家打进黑暗领域，最后留下守门人精粹。
 */
public class EntityJzahar extends EntityACMonster implements IOmotholEntity, RangedAttackMob {

    private static final EntityDataAccessor<Integer> TIMER_EARTHQUAKE =
            SynchedEntityData.defineId(EntityJzahar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TIMER_BLACKHOLE =
            SynchedEntityData.defineId(EntityJzahar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TIMER_IMPLOSION =
            SynchedEntityData.defineId(EntityJzahar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TIMER_SHOUT =
            SynchedEntityData.defineId(EntityJzahar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TIMER_COOLDOWN =
            SynchedEntityData.defineId(EntityJzahar.class, EntityDataSerializers.INT);

    /** 死亡演出计时。 */
    public int deathTicks;
    private int iframes;
    /** 原作 {@code talkTimer}：创造模式玩家贴脸吐槽的冷却。 */
    private int talkTimer;

    /** 仅供自检探针读取。 */
    public int debugTalkTimer() {
        return this.talkTimer;
    }
    private final BossBarHelper bar;

    public EntityJzahar(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.bar = new BossBarHelper(this.getDisplayName());
        this.setPersistenceRequired();
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.35D, true));
        this.goalSelector.addGoal(3, new RangedAttackGoal(this, 0.4D, 40, 20.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // 原作 targetTasks：2 EntityAINearestAttackableTarget(EntityPlayer.class, true)——
        // 只锁玩家，且不排除创造模式（创造玩家会被追、会触发第四面墙对话）。
        this.targetSelector.addGoal(2, new GoalAttackAllPlayers(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 1000D : 500.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 60D : 30.0D)
                // 原作只写了跟随 80；ARMOR 10 写在 1.12 的 ARMOR 属性上，而那个属性不参与减伤
                // （伤害走 getTotalArmorValue()，J'zahar 没覆写它），所以实际护甲是 0
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 80.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TIMER_EARTHQUAKE, -1);
        builder.define(TIMER_BLACKHOLE, -1);
        builder.define(TIMER_IMPLOSION, -1);
        builder.define(TIMER_SHOUT, -1);
        builder.define(TIMER_COOLDOWN, -1);
    }

    // ---------------------------------------------------------------- 计时器

    public int getTimer(int id) {
        return switch (id) {
            case 0 -> this.entityData.get(TIMER_EARTHQUAKE);
            case 1 -> this.entityData.get(TIMER_BLACKHOLE);
            case 2 -> this.entityData.get(TIMER_IMPLOSION);
            case 3 -> this.entityData.get(TIMER_SHOUT);
            default -> this.entityData.get(TIMER_COOLDOWN);
        };
    }

    public void setTimer(int id, int value) {
        switch (id) {
            case 0 -> this.entityData.set(TIMER_EARTHQUAKE, value);
            case 1 -> this.entityData.set(TIMER_BLACKHOLE, value);
            case 2 -> this.entityData.set(TIMER_IMPLOSION, value);
            case 3 -> this.entityData.set(TIMER_SHOUT, value);
            default -> this.entityData.set(TIMER_COOLDOWN, value);
        }
    }

    /** 原作 {@code decrementTimer}：硬核模式下计时器按 2 倍速度消耗（同样是 (hardcore ? 2 : 1) * amount）。 */
    public void decrementTimer(int id, int amount) {
        this.setTimer(id, this.getTimer(id) - amount * (ACConfig.hardcore() ? 2 : 1));
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DeathTicks", this.deathTicks);
        tag.putInt("TalkTimer", this.talkTimer);
        for (int i = 0; i < 5; ++i) {
            tag.putInt("Timer" + i, this.getTimer(i));
        }
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.deathTicks = tag.getInt("DeathTicks");
        this.talkTimer = tag.getInt("TalkTimer");
        for (int i = 0; i < 5; ++i) {
            this.setTimer(i, tag.getInt("Timer" + i));
        }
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

    /** 原作 {@code heh}：硬核 + 和平难度下的「我不陪你玩」彩蛋是否已经说过。 */
    private boolean heh;

    /**
     * 原作 {@code setDead()}：硬核模式下如果玩家把难度调成和平想白嫖，
     * 扎哈尔不会消失，而是吐槽两句（只在第一次说）；只有血量真的见底且死亡演出走过才允许退场。
     */
    @Override
    public void remove(net.minecraft.world.entity.Entity.RemovalReason reason) {
        if (com.shinoow.abyssalcraft.config.ACConfig.hardcore()
                && this.level().getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) {
            if (!(this.getHealth() <= 0.0F && this.deathTicks > 0)) {
                if (!this.heh) {
                    if (this.level() instanceof ServerLevel server) {
                        BossDialog.jzahar(server,
                                Component.literal("Haha, no. You're not playing fair, and neither will I!"));
                        BossDialog.jzahar(server,
                                Component.literal("Disabling 'Hardcore Mode' now will remove me, however."));
                    }
                    this.heh = true;
                }
                return;
            }
        }
        super.remove(reason);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bar.removePlayer(player);
    }

    // ---------------------------------------------------------------- 受伤与免疫

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE)
                || source.is(DamageTypes.LAVA) || source.is(DamageTypes.HOT_FLOOR)
                || source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC)) {
            return false;
        }
        if (this.iframes > 10) {
            return false;
        }
        this.breakFourthWall(source);
        this.iframes = 30;
        if (amount >= 20.0F) {
            amount = 5.0F + this.random.nextInt(5);
        }
        if (this.getY() <= this.level().getMinBuildHeight() && !this.level().isClientSide) {
            this.discard();
            return false;
        }
        return super.hurt(source, amount);
    }

    // ---------------------------------------------------------------- 主循环

    @Override
    public void aiStep() {
        if (this.iframes > 0) {
            --this.iframes;
        }
        if (this.level().isClientSide) {
            this.spawnCloudParticles();
            super.aiStep();
            return;
        }

        this.bar.update(this);
        this.banishRivals();
        this.tickCreativeTaunt();

        // 原作 onLivingUpdate：ticksExisted % jzaharHealingPace == 0 时 heal(jzaharHealingAmount)
        int healAmount = com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.JZAHAR_HEALING_AMOUNT);
        int healPace = com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.JZAHAR_HEALING_PACE);
        if (healAmount > 0 && healPace > 0 && this.isAlive() && this.tickCount % healPace == 0) {
            this.heal(healAmount);
        }

        LivingEntity target = this.getTarget();
        if (target != null) {
            // 近身：目标贴脸时每 20 tick 直接一巴掌
            double reach = this.getBbWidth() * this.getBbWidth() + target.getBbWidth() * target.getBbWidth() + 36.0D;
            if (this.distanceToSqr(target) <= reach && (this.tickCount + this.getId()) % 20 == 0) {
                this.doHurtTarget(target);
            }
            this.tickAbilities(target);
        }
        for (int i = 0; i < 4; ++i) {
            this.decrementTimer(i, 1);
        }
        this.decrementTimer(4, 1);
        super.aiStep();
    }

    private void tickAbilities(LivingEntity target) {
        boolean ready = this.getTimer(4) < 0;

        // 喊叫：每 20 tick 有 5% 概率，目标需在 96 格内
        if (ready && this.random.nextInt(20) == 0 && this.distanceToSqr(target) < 96.0D * 96.0D) {
            this.setTimer(3, 30);
            this.setTimer(4, 100);
            this.playSound(ACSounds.JZAHAR_SHOUT.get(), 5.0F, 1.0F);
            // 原作开口喊的是这句奥克洛语，紧接着冲击波时喊下一句
            if (ACConfig.SHOW_BOSS_DIALOGS.get() && this.level() instanceof ServerLevel shoutLevel) {
                BossDialog.jzahar(shoutLevel, Component.literal("Uftoin..."));
            }
        }
        if (this.getTimer(3) == 1) {
            this.level().broadcastEntityEvent(this, (byte) 23);
            this.playSound(ACSounds.JZAHAR_BLAST.get(), 5.0F, 1.0F);
            this.shockwave();
            this.setTimer(3, -1);
            if (ACConfig.SHOW_BOSS_DIALOGS.get() && this.level() instanceof ServerLevel blastLevel) {
                BossDialog.jzahar(blastLevel, Component.literal("...mglagln!"));
            }
        }

        // 地震：1/400（硬核 1/200），目标需站在地上
        if (ready && this.random.nextInt(400 / (ACConfig.hardcore() ? 2 : 1)) == 0 && target.onGround()) {
            this.setTimer(0, 1000);
            this.setTimer(4, 100);
            this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 5.0F, 0.6F);
        }
        int quake = this.getTimer(0);
        if (quake > 0) {
            if (quake > 600) {
                for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class,
                        this.getBoundingBox().inflate(64.0D), e -> e != this && e.onGround())) {
                    victim.setDeltaMovement(victim.getDeltaMovement().add(
                            (this.random.nextDouble() - 0.5D) * 0.1D,
                            (this.random.nextDouble() - 0.5D) * 0.1D,
                            (this.random.nextDouble() - 0.5D) * 0.1D));
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3));
                    victim.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
                    if (this.random.nextInt(4) == 0) {
                        victim.hurt(this.damageSources().hotFloor(), 1.0F * (ACConfig.hardcore() ? 2 : 1));
                    }
                }
            }
            if (quake == 1) {
                this.setTimer(0, -1);
            }
        }

        // 内爆：1200 tick 计时，每 200 tick 在目标周围落地一次
        if (ready && this.getTimer(2) < 0 && this.random.nextInt(600) == 0) {
            this.setTimer(2, 1200);
            this.setTimer(4, 100);
        }
        int implosion = this.getTimer(2);
        if (implosion > 0 && implosion % 200 == 0) {
            double x = target.getX() + this.random.nextInt(21) - 10;
            double y = target.getY() + this.random.nextInt(11) - 5;
            double z = target.getZ() + this.random.nextInt(21) - 10;
            com.shinoow.abyssalcraft.common.entity.misc.EntityImplosion shot =
                    new com.shinoow.abyssalcraft.common.entity.misc.EntityImplosion(
                            ACEntities.IMPLOSION.get(), this.level());
            shot.setPos(x, y, z);
            this.level().addFreshEntity(shot);
        }
        if (implosion == 1) {
            this.setTimer(2, -1);
        }

        // 黑洞：1/800，目标旁 5–15 格开洞（原作 {@code no_black_holes} 可整条关掉）
        if (ready && this.random.nextInt(800) == 0
                && !com.shinoow.abyssalcraft.config.ACConfig.flag(
                        com.shinoow.abyssalcraft.config.ACConfig.NO_BLACK_HOLES)) {
            // 原作：setTimer(1, 1600) / 冷却 100，并当场喊一句 "Ph'nilgh'ri n'ghft!"
            this.setTimer(1, 1600);
            this.setTimer(4, 100);
            this.playSound(com.shinoow.abyssalcraft.registry.ACSounds.JZAHAR_BLACK_HOLE.get(), 5.0F, 1.0F);
            if (this.level() instanceof ServerLevel holeLevel) {
                BossDialog.jzahar(holeLevel, Component.literal("Ph'nilgh'ri n'ghft!"));
            }
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double distance = 5.0D + this.random.nextInt(10);
            com.shinoow.abyssalcraft.common.entity.misc.EntityBlackHole hole =
                    new com.shinoow.abyssalcraft.common.entity.misc.EntityBlackHole(
                            ACEntities.BLACK_HOLE.get(), this.level());
            hole.setPos(target.getX() + Math.cos(angle) * distance,
                    target.getY() + this.random.nextInt(6) - 3,
                    target.getZ() + Math.sin(angle) * distance);
            hole.setShooter(this);
            this.level().addFreshEntity(hole);
        }
        if (this.getTimer(1) == 1) {
            this.setTimer(1, -1);
        }
    }

    /** 喊叫冲击波：64 格内非奥莫索尔生物被朝视线方向掀飞，撞墙掉血。 */
    private void shockwave() {
        Vec3 look = this.getLookAngle().normalize();
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(64.0D), e -> e != this && !(e instanceof IOmotholEntity))) {
            double speed = 2.0D + this.random.nextDouble() * 8.0D;
            victim.setDeltaMovement(victim.getDeltaMovement().add(
                    look.x * speed, this.random.nextDouble() * speed * 0.25D, look.z * speed));
            victim.hurtMarked = true;
            victim.hurt(this.damageSources().flyIntoWall(), (float) (2.0D * speed * (ACConfig.hardcore() ? 2 : 1)));
        }
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 5.0F, 0.5F);
    }

    /** 原作 {@code onLivingUpdate}：创造模式玩家贴到 5 格内时开口吐槽，1200 tick 冷却。 */
    private void tickCreativeTaunt() {
        if (this.talkTimer > 0) {
            --this.talkTimer;
            return;
        }
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        for (Player player : serverLevel.players()) {
            if (!player.isCreative() || !player.isAlive() || this.distanceTo(player) > 5.0F) {
                continue;
            }
            this.talkTimer = 1200;
            if (!ACConfig.SHOW_BOSS_DIALOGS.get()) {
                return;
            }
            if (player.hasEffect(ACEffects.CORALIUM_PLAGUE)) {
                // 原作：被珊瑚瘟疫感染时只说一句占位台词
                BossDialog.jzahar(serverLevel, Component.literal("<insert generic text here>"));
            } else if (ACConfig.JZAHAR_BREAKS_FOURTH_WALL.get()) {
                BossDialog.jzahar(serverLevel,
                        Component.translatable("message.jzahar.creative.1", player.getDisplayName()));
                BossDialog.jzahar(serverLevel, Component.translatable("message.jzahar.creative.2"));
            }
            return;
        }
    }

    /**
     * 原作 {@code attackEntityFrom} 里的「打破第四面墙」：被创造模式玩家打时有概率直接把对方
     * 改成生存并秒杀（含清空头盔后再补一刀），然后广播一句「Whoops, I slipped!」。
     */
    private void breakFourthWall(DamageSource source) {
        if (this.level().isClientSide || !ACConfig.JZAHAR_BREAKS_FOURTH_WALL.get()) {
            return;
        }
        if (!(source.getEntity() instanceof ServerPlayer player) || !player.isCreative()) {
            return;
        }
        // 原作写法：先整数除法再乘 100，实际只会得到 0，因此下限 10 恒定生效
        int health = (int) (this.getHealth() / this.getMaxHealth()) * 100;
        if (health < 10) {
            health = 10;
        }
        if (this.random.nextInt(health) != 0) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) this.level();
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        // 原作 DamageSource.causeMobDamage(this).setDamageBypassesArmor().setDamageIsAbsolute()
        player.hurt(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.hardcoreMobAttack(
                this.level(), this), Float.MAX_VALUE);
        if (player.isAlive()) {
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, ItemStack.EMPTY);
            player.hurt(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.hardcoreMobAttack(
                    this.level(), this), Float.MAX_VALUE);
        }
        if (ACConfig.SHOW_BOSS_DIALOGS.get()) {
            BossDialog.jzahar(serverLevel, Component.translatable("message.jzahar.fourthwall"));
        }
    }

    /**
     * 把 64 格内的其它 Boss 全部请走（原作 {@code onLivingUpdate} 的清理段）。
     * <p>
     * 原作按「对手是谁」分别说一句台词：原版凋灵/末影龙、本模组 Boss、另一个扎哈尔、其它 Boss；
     * 遇到另一个扎哈尔时两边一起消失，并有 50% 概率在原地补一个新的。
     */
    private void banishRivals() {
        if (this.tickCount % 40 != 0) {
            return;
        }
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        boolean dialogs = ACConfig.SHOW_BOSS_DIALOGS.get();
        List<Entity> rivals = server.getEntitiesOfClass(Entity.class,
                this.getBoundingBox().inflate(64.0D), e -> e != this);
        for (Entity rival : rivals) {
            if (rival instanceof Player) {
                continue;
            }
            if (rival instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon
                    || rival instanceof net.minecraft.world.entity.boss.wither.WitherBoss) {
                rival.discard();
                if (dialogs) {
                    BossDialog.jzahar(server, Component.translatable("message.jzahar.banish.vanilla"));
                }
            } else if (rival instanceof EntityDragonBoss || rival instanceof EntitySacthoth
                    || rival instanceof EntityChagaroth) {
                rival.discard();
                if (dialogs) {
                    BossDialog.jzahar(server, Component.translatable("message.jzahar.banish.ac"));
                }
            } else if (rival instanceof EntityJzahar) {
                rival.discard();
                this.discard();
                if (this.random.nextBoolean()) {
                    EntityJzahar fresh = ACEntities.JZAHAR.get().create(server);
                    if (fresh != null) {
                        fresh.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                        server.addFreshEntity(fresh);
                    }
                }
                if (dialogs) {
                    BossDialog.jzahar(server, Component.translatable("message.jzahar.banish.jzh"));
                }
                return;
            } else if (rival instanceof LivingEntity living && living.getMaxHealth() >= 150.0F) {
                // 原作这里判的是「不是非 Boss 实体」，用来清掉其它模组的 Boss。
                // 1.21 没有 isNonBoss()，用「血量上限 ≥150」作为 Boss 级生物的等价判据，
                // 避免把普通生物也一并抹掉。
                rival.discard();
                if (dialogs) {
                    BossDialog.jzahar(server, Component.translatable("message.jzahar.banish.other"));
                }
            }
        }
    }

    private void spawnCloudParticles() {
        if (this.getTimer(0) > 600) {
            for (int i = 0; i < 4; ++i) {
                com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.CLOUD,
                        this.getX() + this.random.nextGaussian() * 2.0D,
                        this.getY() + this.random.nextDouble() * 2.0D,
                        this.getZ() + this.random.nextGaussian() * 2.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    // ---------------------------------------------------------------- 远程

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        WitherSkull skull = new WitherSkull(this.level(), this, this.getLookAngle());
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.5D) - skull.getY();
        double dz = target.getZ() - this.getZ();
        skull.shoot(dx, dy, dz, 0.4F, 0.0F);
        this.playSound(SoundEvents.WITHER_SHOOT, 2.0F, 1.0F);
        this.level().addFreshEntity(skull);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        // 原作：烈焰人的叫声
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        // 原作：末影龙的挨打声
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 5.0F;
    }

    // ---------------------------------------------------------------- 死亡

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    protected void tickDeath() {
        // 1.21 只在死亡的头 20 tick 走 tickDeath（超类实现在 deathTime == 20 时直接 remove(KILLED)）。
        // 原作 onDeathUpdate 是 800 tick 的演出，所以这里只推进 deathTime，真正的演出由
        // tick() 里的 runDeathSequence() 驱动，跑到 800 tick 自己 discard()。
        if (this.deathTime < 20) {
            ++this.deathTime;
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide && !this.isAlive() && !this.isRemoved()) {
            this.runDeathSequence();
        }
    }



    private void runDeathSequence() {
        if (this.deathTime < 20) {
            ++this.deathTime;
        }
        ++this.deathTicks;
        BossBarHelper bar = this.bar;
        bar.update(this);


        int ticks = this.deathTicks;
        // 1.21 里 Level#addParticle 在服务端是空实现，粒子必须走 ServerLevel#sendParticles 才会发包给玩家，
        // 否则整段死亡演出「只有声音没有画面」——之前 790 tick 的巨爆就是这么丢的。
        // 原作 EntityJzahar 403/411/427/437 的死亡粒子全部包在 ACConfig.particleEntity 里
        if (ACConfig.particleEntity() && ticks <= 800 && this.level() instanceof ServerLevel particleLevel) {
            for (int i = 0; i < 8; ++i) {
                double ox = (this.random.nextDouble() - 0.5D) * 8.0D;
                double oy = (this.random.nextDouble() - 0.5D) * 6.0D;
                double oz = (this.random.nextDouble() - 0.5D) * 8.0D;
                if (ticks < 400) {
                    particleLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX() + ox, this.getY() + 3.0D + oy,
                            this.getZ() + oz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                } else {
                    particleLevel.sendParticles(ParticleTypes.LAVA, this.getX() + ox, this.getY() + 3.0D + oy,
                            this.getZ() + oz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
            }
            // 原作 deathTicks 790–800：每 tick 一次 EXPLOSION_HUGE + 爆炸音，即玩家看到的「终末大爆炸」
            if (ticks >= 790 && ticks <= 800) {
                particleLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.5D,
                        this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 4.0F,
                        (1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F) * 0.7F);
            }
        }
        if (!this.level().isClientSide) {
            if (ticks == 410) {
                this.playSound(SoundEvents.WITHER_SPAWN, 5.0F, 0.5F);
            }
            if (ticks > 400 && ticks < 800) {
                double pull = 0.05D + 0.0001D * (ticks - 400);
                for (Entity entity : this.level().getEntities(this, this.getBoundingBox().inflate(32.0D),
                        e -> e != this)) {
                    Vec3 toMe = new Vec3(this.getX() - entity.getX(), this.getY() + 2.0D - entity.getY(),
                            this.getZ() - entity.getZ()).normalize().scale(pull);
                    entity.setDeltaMovement(entity.getDeltaMovement().add(toMe));
                    entity.hurtMarked = true;
                }
            }
            if (ticks > 750 && ticks % 5 == 0) {
                int remaining = 500;
                while (remaining > 0) {
                    int split = Math.min(remaining, 50);
                    remaining -= split;
                    this.level().addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(
                            this.level(), this.getX(), this.getY(), this.getZ(), split));
                }
            }
            if (ticks == 790) {
                this.devastate();
            }
            if (this.level() instanceof ServerLevel deathLevel) {
                this.banter(deathLevel);
            }
            if (ticks >= 800) {
                this.bar.removeAll();
                this.discard();
            }
        }
    }

    /**
     * 原作死亡演出的 13 句对话，按 {@code deathTicks} 精确对齐：
     * 20 / 80 / 140 / 200 / 280 / 360 / 420 / 480 / 540 / 600 / 660 / 760 / 800。
     * 说话人分别是「投影」「扎哈尔本体」「约格·索托斯」三方来回吐槽。
     */
    private void banter(ServerLevel server) {
        if (!ACConfig.SHOW_BOSS_DIALOGS.get()) {
            return;
        }
        int ticks = this.deathTicks;
        switch (ticks) {
            case 20 -> BossDialog.simulacra(server, Component.translatable("message.jzahar.death.1"));
            case 80 -> BossDialog.jzahar(server, Component.translatable("message.jzahar.death.2"));
            case 140 -> BossDialog.yogSothoth(server, Component.translatable("message.jzahar.death.3"));
            case 200 -> BossDialog.simulacra(server, Component.translatable("message.jzahar.death.4"));
            case 280 -> BossDialog.jzahar(server, Component.translatable("message.jzahar.death.5"));
            case 360 -> BossDialog.yogSothoth(server, Component.translatable("message.jzahar.death.6"));
            case 420 -> BossDialog.jzahar(server, Component.translatable("message.jzahar.death.7"));
            case 480 -> BossDialog.simulacra(server, Component.translatable("message.jzahar.death.8"));
            case 540 -> BossDialog.jzahar(server, Component.translatable("message.jzahar.death.9"));
            // 原作这一句带接收者名字（JzaharGroup(world, true, ...)）
            case 600 -> BossDialog.jzaharTargeted(server, "message.jzahar.death.10");
            case 660 -> BossDialog.jzahar(server, Component.translatable("message.jzahar.death.11"));
            case 760 -> BossDialog.yogSothoth(server, Component.translatable("message.jzahar.death.12"));
            case 800 -> BossDialog.jzahar(server, Component.translatable("message.jzahar.death.13"));
            default -> { }
        }
    }

    /** 790 tick：拆地形 + 把玩家打进黑暗领域 + 留下守门人精粹。 */
    private void devastate() {
        ServerLevel server = (ServerLevel) this.level();
        BlockPos center = this.blockPosition();
        boolean griefing = server.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
        if (griefing) {
            for (int dx = -9; dx <= 9; ++dx) {
                for (int dy = -9; dy <= 9; ++dy) {
                    for (int dz = -9; dz <= 9; ++dz) {
                        BlockPos pos = center.offset(dx, dy, dz);
                        BlockState state = server.getBlockState(pos);
                        if (state.isAir()) {
                            continue;
                        }
                        if (state.getBlock() instanceof RitualAltarBlock
                                || state.getBlock() instanceof com.shinoow.abyssalcraft.common.block.RitualPedestalBlock) {
                            continue;
                        }
                        if (state.getBlock().getExplosionResistance() < 600000.0F) {
                            server.removeBlock(pos, false);
                        }
                    }
                }
            }
        }

        ServerLevel dark = server.getServer().getLevel(ACDimensionIds.DARK_REALM);
        // 原作 getEntityBoundingBox().grow(3, 1, 3)：以自身包围盒为准向 x/z 各扩 3 格、y 各扩 1 格
        AABB exitBox = this.getBoundingBox().inflate(3.0D, 1.0D, 3.0D);
        for (Player player : server.getEntitiesOfClass(Player.class, exitBox)) {
            player.setHealth(1.0F);
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 2400, 4));
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 2400, 4));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 2400, 4));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 2400, 4));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 2400, 4));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 2400, 4));
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 2400, 4));
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 2400, 4));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 254));
            if (dark != null) {
                BlockPos target = new BlockPos((int) this.getX(), 70, (int) this.getZ());
                player.teleportTo(dark, target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D,
                        java.util.Set.of(), player.getYRot(), player.getXRot());
            }
        }
        for (LivingEntity other : server.getEntitiesOfClass(LivingEntity.class, exitBox,
                e -> e != this && !(e instanceof Player))) {
            other.discard();
        }
        for (net.minecraft.world.entity.item.ItemEntity drop : server.getEntitiesOfClass(
                net.minecraft.world.entity.item.ItemEntity.class, exitBox)) {
            drop.discard();
        }

        Player nearest = BossBarHelper.closestPlayer(this, 64.0D);
        if (nearest != null) {
            com.shinoow.abyssalcraft.common.entity.misc.EntityGatekeeperEssence essence =
                    new com.shinoow.abyssalcraft.common.entity.misc.EntityGatekeeperEssence(
                            server, this.getX(), this.getY() + 1.0D, this.getZ(),
                            new ItemStack(ACItems.GATEWAY_KEY.get()));
            essence.setDeltaMovement(0.0D, 0.5D, 0.0D);
            server.addFreshEntity(essence);
        }
    }
}
