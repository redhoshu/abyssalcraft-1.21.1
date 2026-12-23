package com.shinoow.abyssalcraft.common.entity.boss;

import com.shinoow.abyssalcraft.common.util.ACParticles;

import com.shinoow.abyssalcraft.api.entity.IDreadEntity;
import com.shinoow.abyssalcraft.common.entity.ACPlague;
import com.shinoow.abyssalcraft.common.entity.dread.EntityDreadguard;
import com.shinoow.abyssalcraft.common.entity.base.EntityACMonster;
import com.shinoow.abyssalcraft.common.entity.dread.EntityDreadSpawn;
import com.shinoow.abyssalcraft.common.entity.dread.EntityGreaterDreadSpawn;
import com.shinoow.abyssalcraft.common.entity.projectile.EntityDreadSlug;
import com.shinoow.abyssalcraft.common.entity.projectile.EntityDreadedCharge;
import com.shinoow.abyssalcraft.common.util.ACHalloween;
import com.shinoow.abyssalcraft.common.util.BossDialog;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import com.shinoow.abyssalcraft.registry.ACSounds;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import com.shinoow.abyssalcraft.common.entity.ai.GoalAttackAllTargets;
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
 * 查加罗斯（原作 {@code EntityChagaroth}）：恐惧之地的沉睡主君。
 * <p>
 * 1:1 对照的行为：本体移速为 0 永不追人；三颗头各自锁敌，按随机分支抛「恐惧黏液弹」，
 * 并把查加罗斯之拳 / 之子 / 恐惧电荷绑在弹体上砸过来；近身 16 格内会「呕」——朝视线方向
 * 喷出恐惧瘟疫，命中掉血并挂 200 tick 瘟疫（II 级）；受击单次封顶 30，药水全免；
 * 死亡演出 200 tick，末了掉染疫界门钥匙。
 */
public class EntityChagaroth extends EntityACMonster implements IDreadEntity {

    private static final EntityDataAccessor<Integer> HEAD_0 =
            SynchedEntityData.defineId(EntityChagaroth.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HEAD_1 =
            SynchedEntityData.defineId(EntityChagaroth.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HEAD_2 =
            SynchedEntityData.defineId(EntityChagaroth.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BARF_TIMER =
            SynchedEntityData.defineId(EntityChagaroth.class, EntityDataSerializers.INT);

    /** 死亡演出计时（模型据此旋转身体）。 */
    public int deathTicks;

    private final BossBarHelper bar;
    private final int[] nextHeadUpdate = new int[2];
    private final int[] idleHeadUpdates = new int[2];

    public EntityChagaroth(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.bar = new BossBarHelper(this.getDisplayName());
        this.setPersistenceRequired();
        this.getNavigation().setCanFloat(true);
        // 原作 tasks：2 EntityAIChagarothAttackMelee(移速 0，reach 放宽到体宽×1.5) / 3 闲看 / 3 盯玩家 16 格。
        // 之前只有目标选择、没有攻击 goal，所以它锁定了玩家也不会动手。
        this.goalSelector.addGoal(2, new GoalDirectMelee(this, 0.0D, 0.75F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new GoalAttackAllTargets(this, e -> !(e instanceof IDreadEntity)));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 2000D : 1000.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 30D : 15.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                // 原作 getTotalArmorValue() 直接 return 10（1.12 的 ARMOR 属性不参与减伤）
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HEAD_0, 0);
        builder.define(HEAD_1, 0);
        builder.define(HEAD_2, 0);
        builder.define(BARF_TIMER, 0);
    }

    // ---------------------------------------------------------------- 数据

    public int getWatchedTargetId(int head) {
        return switch (head) {
            case 0 -> this.entityData.get(HEAD_0);
            case 1 -> this.entityData.get(HEAD_1);
            default -> this.entityData.get(HEAD_2);
        };
    }

    public void updateWatchedTargetId(int head, int id) {
        switch (head) {
            case 0 -> this.entityData.set(HEAD_0, id);
            case 1 -> this.entityData.set(HEAD_1, id);
            default -> this.entityData.set(HEAD_2, id);
        }
    }

    public int getBarfTimer() {
        return this.entityData.get(BARF_TIMER);
    }

    public void setBarfTimer(int value) {
        this.entityData.set(BARF_TIMER, value);
    }

    /** 供模型使用：张嘴的判定就是「正在呕」。 */
    public boolean isMouthOpen() {
        return this.getBarfTimer() > 0;
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.deathTicks > 0) {
            tag.putInt("DeathTicks", this.deathTicks);
        }
        tag.putInt("BarfTimer", this.getBarfTimer());
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.deathTicks = tag.getInt("DeathTicks");
        this.setBarfTimer(tag.getInt("BarfTimer"));
    }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty, MobSpawnType reason,
            @Nullable net.minecraft.world.entity.SpawnGroupData data) {
        data = super.finalizeSpawn(level, difficulty, reason, data);
        ACHalloween.applyDamageBoost(this, 8.0D);
        return data;
    }

    // ---------------------------------------------------------------- 血条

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

    // ---------------------------------------------------------------- 战斗

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            ACPlague.dread(living, 100);
        }
        return hit;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (amount > 30.0F) {
            amount = 10.0F + this.random.nextInt(10);
        }
        if (this.getY() <= this.level().getMinBuildHeight() && !this.level().isClientSide) {
            this.discard();
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public void aiStep() {
        this.setDeltaMovement(0.0D, Math.min(this.getDeltaMovement().y, 0.0D), 0.0D);
        this.getNavigation().stop();

        if (this.level().isClientSide) {
            if (this.isMouthOpen() && this.tickCount % 2 == 0) {
                this.addMouthParticles();
            }
            super.aiStep();
            return;
        }

        this.bar.update(this);
        this.tickHeads();

        // 原作 onLivingUpdate：ticksExisted % chagarothHealingPace == 0 时 heal(chagarothHealingAmount)
        int healAmount = com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.CHAGAROTH_HEALING_AMOUNT);
        int healPace = com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.CHAGAROTH_HEALING_PACE);
        if (healAmount > 0 && healPace > 0 && this.isAlive() && this.tickCount % healPace == 0) {
            this.heal(healAmount);
        }

        LivingEntity target = this.getTarget();
        if (target != null && this.distanceToSqr(target) <= 256.0D && this.getBarfTimer() <= -200) {
            this.setBarfTimer(150);
        }
        if (this.getBarfTimer() > 0) {
            this.barfAttack();
        }
        this.setBarfTimer(this.getBarfTimer() - 1);
        this.tickSummons();

        super.aiStep();
    }

    /** 三头锁敌：头 1/2 各自找 48 格内非恐惧生物，找到了就随机分支开火。 */
    private void tickHeads() {
        for (int i = 1; i < 3; ++i) {
            if (this.tickCount < this.nextHeadUpdate[i - 1]) {
                continue;
            }
            this.nextHeadUpdate[i - 1] = this.tickCount + 10 + this.random.nextInt(10);
            int targetId = this.getWatchedTargetId(i);
            if (targetId > 0) {
                Entity entity = this.level().getEntity(targetId);
                if (entity != null && entity.isAlive() && this.distanceToSqr(entity) <= 48.0D * 48.0D
                        && this.hasLineOfSight(entity)) {
                    if (entity instanceof Player player && player.isCreative()) {
                        this.updateWatchedTargetId(i, 0);
                    } else {
                        this.launchDreadSlug(i, (LivingEntity) entity);
                        this.idleHeadUpdates[i - 1] = 0;
                    }
                } else {
                    this.updateWatchedTargetId(i, 0);
                }
            } else {
                List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class,
                        this.getBoundingBox().inflate(48.0D),
                        e -> e != this && e.isAlive() && !(e instanceof IDreadEntity)
                                && !(e instanceof Player player && player.isCreative()));
                for (int tries = 0; tries < 10 && !list.isEmpty(); ++tries) {
                    LivingEntity candidate = list.get(this.random.nextInt(list.size()));
                    if (candidate.isAlive() && this.hasLineOfSight(candidate)) {
                        this.updateWatchedTargetId(i, candidate.getId());
                        break;
                    }
                    list.remove(candidate);
                }
            }
        }
        this.updateWatchedTargetId(0, this.getTarget() != null ? this.getTarget().getId() : 0);
    }

    private double[] headPos(int head) {
        if (head <= 0) {
            return new double[]{this.getX(), this.getY(), this.getZ()};
        }
        float angle = (this.yBodyRot + 180.0F * (head - 1)) * Mth.DEG_TO_RAD;
        return new double[]{
                this.getX() + Mth.cos(angle) * 1.4D,
                this.getY() + this.getEyeHeight() * 0.8D,
                this.getZ() + Mth.sin(angle) * 1.4D};
    }

    /** 原作 {@code launchWitherSkullToCoords}：先抛一枚黏液弹，再按随机分支加料。 */
    private void launchDreadSlug(int head, LivingEntity target) {
        ServerLevel server = (ServerLevel) this.level();
        double[] origin = this.headPos(head + 1);
        double dx = target.getX() - origin[0];
        double dy = target.getY() + 0.5D - origin[1];
        double dz = target.getZ() - origin[2];
        float arc = Mth.sqrt((float) (dx * dx + dz * dz)) * 0.2F;

        EntityDreadSlug slug = new EntityDreadSlug(server, this);
        slug.setPos(origin[0], origin[1], origin[2]);
        slug.shoot(dx, dy + arc, dz, 1.75F, 1.0F);
        server.addFreshEntity(slug);

        switch (this.random.nextInt(5)) {
            case 0 -> {
                EntityDreadSlug extra = new EntityDreadSlug(server, this);
                extra.setPos(origin[0], origin[1], origin[2]);
                extra.shoot(dx, dy + arc, dz, 1.75F, 1.0F);
                server.addFreshEntity(extra);
                this.nextHeadUpdate[head - 1] = this.tickCount + 10;
            }
            case 1, 2, 3 -> {
                EntityDreadSlug rider = new EntityDreadSlug(server, this);
                rider.setPos(origin[0], origin[1], origin[2]);
                rider.shoot(dx, dy + arc + this.random.nextDouble() * 150.0D, dz, 1.3F, 1.0F);
                server.addFreshEntity(rider);
                Mob cargo = switch (this.random.nextInt(3)) {
                    case 0 -> ACEntities.DREAD_SPAWN.get().create(server);
                    case 1 -> ACEntities.CHAGAROTH_SPAWN.get().create(server);
                    default -> ACEntities.CHAGAROTH_FIST.get().create(server);
                };
                if (cargo != null) {
                    cargo.moveTo(rider.getX(), rider.getY(), rider.getZ(), this.getYRot(), 0.0F);
                    server.addFreshEntity(cargo);
                    cargo.startRiding(rider);
                    cargo.finalizeSpawn(server, server.getCurrentDifficultyAt(this.blockPosition()),
                            MobSpawnType.MOB_SUMMONED, null);
                }
                this.nextHeadUpdate[head - 1] = this.tickCount + 20;
            }
            default -> {
                EntityDreadedCharge charge = new EntityDreadedCharge(server, this);
                charge.setPos(origin[0], origin[1], origin[2]);
                server.addFreshEntity(charge);
                this.nextHeadUpdate[head - 1] = this.tickCount + 100;
            }
        }
    }

    /** 「呕」：朝视线方向 2 格范围内掉血 + 二段恐惧瘟疫。 */
    private void barfAttack() {
        if (this.tickCount % 5 == 0 && this.getBarfTimer() > 30) {
            this.playSound(ACSounds.DREADGUARD_BARF.get(), 0.7F + this.random.nextFloat(),
                    this.random.nextFloat() * 0.6F + 0.2F);
        }
        Entity hit = this.headLookTarget(8.0D + this.random.nextDouble() * 20.0D, 8.0F);
        AABB box = this.getBoundingBox().inflate(8.0D);
        box = hit != null ? hit.getBoundingBox().inflate(2.0D) : box;
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != this && e.isAlive() && !(e instanceof IDreadEntity))) {
            if (this.random.nextInt(3) != 0 && victim != hit) {
                continue;
            }
            float damage = (float) (7.5D - this.distanceTo(victim)) * 2.0F;
            if (damage > 0.0F && victim.hurt(this.damageSources().mobAttack(this), damage)) {
                victim.addEffect(new MobEffectInstance(
                        com.shinoow.abyssalcraft.registry.ACEffects.DREAD_PLAGUE, 200, 1));
            }
        }
    }

    /** 视线拾取（原作 {@code getHeadLookTarget}）。 */
    @Nullable
    private Entity headLookTarget(double range, float border) {
        Vec3 from = this.getEyePosition();
        Vec3 to = from.add(this.getLookAngle().scale(range));
        AABB search = this.getBoundingBox().inflate(range).expandTowards(this.getLookAngle().scale(range));
        EntityHitResult result = ProjectileUtil.getEntityHitResult(this, from, to, search,
                e -> e instanceof LivingEntity living && !(e instanceof IDreadEntity), border * border);
        return result != null ? result.getEntity() : null;
    }

    private void tickSummons() {
        ServerLevel server = (ServerLevel) this.level();
        // 原作注释：查加罗斯的召唤上限是全局上限的一半（dreadSpawnSpawnLimit / 2、greaterDreadSpawnSpawnLimit / 2）
        int dreadCap = com.shinoow.abyssalcraft.config.ACConfig.dreadSpawnSpawnLimit() / 2;
        int greaterCap = com.shinoow.abyssalcraft.config.ACConfig.greaterDreadSpawnSpawnLimit() / 2;
        if (this.tickCount % 600 == 0 && this.isAlive()) {
            if (this.random.nextBoolean() && server.getEntitiesOfClass(EntityDreadSpawn.class,
                    this.getBoundingBox().inflate(32.0D)).size() < dreadCap) {
                this.spawnMinion(server, ACEntities.DREAD_SPAWN.get().create(server));
            } else if (server.getEntitiesOfClass(com.shinoow.abyssalcraft.common.entity.boss.EntityChagarothSpawn.class,
                    this.getBoundingBox().inflate(32.0D)).size() < dreadCap) {
                this.spawnMinion(server, ACEntities.CHAGAROTH_SPAWN.get().create(server));
            }
        }
        if (this.tickCount % 1200 == 0 && server.getEntitiesOfClass(com.shinoow.abyssalcraft.common.entity.boss.EntityChagarothFist.class,
                this.getBoundingBox().inflate(32.0D)).size() < greaterCap) {
            this.spawnMinion(server, ACEntities.CHAGAROTH_FIST.get().create(server));
        }
        if (this.tickCount % 2400 == 0 && server.getEntitiesOfClass(EntityDreadguard.class,
                this.getBoundingBox().inflate(32.0D)).size() < greaterCap) {
            this.spawnMinion(server, ACEntities.DREADGUARD.get().create(server));
        }
        if (this.tickCount % 4800 == 0 && server.getEntitiesOfClass(EntityGreaterDreadSpawn.class,
                this.getBoundingBox().inflate(32.0D)).size() < greaterCap) {
            this.spawnMinion(server, ACEntities.GREATER_DREAD_SPAWN.get().create(server));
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

    // ---------------------------------------------------------------- 表现

    private void addMouthParticles() {
        Vec3 look = this.getLookAngle();
        double px = this.getX() + look.x * 1.5D;
        double py = this.getY() + this.getBbHeight() * 0.75D;
        double pz = this.getZ() + look.z * 1.5D;
        for (int i = 0; i < 6; ++i) {
            double spread = 15.0D + this.random.nextDouble() * 5.0D;
            double velocity = 0.5D + this.random.nextDouble();
            double dx = (look.x + this.random.nextGaussian() * 0.0075D * spread) * velocity;
            double dy = (look.y + this.random.nextGaussian() * 0.0075D) * velocity;
            double dz = (look.z + this.random.nextGaussian() * 0.0075D * spread) * velocity;
            com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(ACItems.DREAD_FRAGMENT.get())),
                    px + this.random.nextDouble() - 0.5D, py + this.random.nextDouble() - 0.5D,
                    pz + this.random.nextDouble() - 0.5D, dx, dy, dz);
            com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.SMOKE,
                    px + this.random.nextDouble() - 0.5D, py + this.random.nextDouble() - 0.5D,
                    pz + this.random.nextDouble() - 0.5D, dx * 0.5D, dy * 0.5D, dz * 0.5D);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ACSounds.DREADGUARD_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ACSounds.DREADGUARD_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ACSounds.DREADGUARD_DEATH.get();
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
        if (this.deathTicks <= 200) {
            float ox = (this.random.nextFloat() - 0.5F) * 8.0F;
            float oy = (this.random.nextFloat() - 0.5F) * 4.0F;
            float oz = (this.random.nextFloat() - 0.5F) * 8.0F;
            com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.FLAME, this.getX() + ox, this.getY() + 2.0D + oy,
                    this.getZ() + oz, 0.0D, 0.0D, 0.0D);
            com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.LARGE_SMOKE, this.getX() + ox, this.getY() + 2.0D + oy,
                    this.getZ() + oz, 0.0D, 0.0D, 0.0D);
            if (this.deathTicks >= 190 && this.deathTicks <= 200) {
                com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.EXPLOSION_EMITTER, this.getX() + ox,
                        this.getY() + 2.0D + oy, this.getZ() + oz, 0.0D, 0.0D, 0.0D);
                com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.EXPLOSION, this.getX() + ox, this.getY() + 2.0D + oy,
                        this.getZ() + oz, 0.0D, 0.0D, 0.0D);
            }
        }
        if (!this.level().isClientSide) {
            if (this.deathTicks > 150 && this.deathTicks % 5 == 0) {
                int remaining = 500;
                while (remaining > 0) {
                    int split = Math.min(remaining, 50);
                    remaining -= split;
                    this.level().addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(
                            this.level(), this.getX(), this.getY(), this.getZ(), split));
                }
            }
            if (this.deathTicks == 100 || this.deathTicks == 120 || this.deathTicks == 140
                    || this.deathTicks == 160 || this.deathTicks == 180) {
                this.dropItem(ACItems.DREAD_FRAGMENT.get(), 4);
                this.dropItem(ACItems.DREADED_SHARD_OF_ABYSSALNITE.get(), 1);
                this.dropItem(ACItems.DREADIUM_INGOT.get(), 1);
            }
            if (this.deathTicks == 200) {
                this.dropItem(ACItems.DREAD_PLAGUED_GATEWAY_KEY.get(), 1);
                this.discard();
            }
            // 原作：查伽洛斯临死前交代钥匙与「恐惧之地的传奇宝藏」的四句话
            if (ACConfig.SHOW_BOSS_DIALOGS.get() && this.level() instanceof ServerLevel server) {
                switch (this.deathTicks) {
                    case 20 -> BossDialog.chagaroth(server, Component.translatable("message.chagaroth.death.1"));
                    case 80 -> BossDialog.chagaroth(server, Component.translatable("message.chagaroth.death.2"));
                    case 140 -> BossDialog.chagaroth(server, Component.translatable("message.chagaroth.death.3"));
                    case 200 -> BossDialog.chagaroth(server, Component.translatable("message.chagaroth.death.4"));
                    default -> { }
                }
            }
        }
    }

    private void dropItem(net.minecraft.world.item.Item item, int count) {
        int spread = 3;
        double dx = this.getX() + (this.random.nextBoolean() ? this.random.nextInt(spread) : -this.random.nextInt(spread));
        double dy = this.getY() + this.random.nextInt(3);
        double dz = this.getZ() + (this.random.nextBoolean() ? this.random.nextInt(spread) : -this.random.nextInt(spread));
        this.level().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(this.level(), dx, dy, dz,
                new ItemStack(item, count)));
    }
}

