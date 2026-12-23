package com.shinoow.abyssalcraft.common.entity.boss;

import com.shinoow.abyssalcraft.common.util.ACParticles;

import com.shinoow.abyssalcraft.api.entity.ICoraliumEntity;
import com.shinoow.abyssalcraft.common.entity.EntityDragonMinion;
import com.shinoow.abyssalcraft.common.entity.base.EntityACMonster;
import com.shinoow.abyssalcraft.common.util.BossDialog;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * 末尾之龙 · 阿索拉（原作 {@code EntityDragonBoss}）：珊瑚瘟疫的源头。
 * <p>
 * 1:1 对照：7 个部位（头 / 身 / 三节尾 / 双翼），本体不可被直接攻击，只能打部位，
 * 非头部伤害除以 4；飞行完全照抄末影龙（环绕目标点、每 100 tick 重选、
 * 头部俯仰跟随目标）；翅膀会把挡路的生物推开，头部撞到谁就让谁掉 10 点血；
 * 每 10 tick 用最近的龙仆从当「治疗圈」回血，血量掉到 50% 以下反而被抽血，
 * 25% 以下会一边回血一边原地爆炸。
 */
public class EntityDragonBoss extends EntityACMonster implements ICoraliumEntity {

    /** 0 头 / 1 身 / 2-4 尾 / 5-6 翼。 */
    private final DragonBossPart[] parts = new DragonBossPart[7];

    /** 部位转发伤害期间的放行标志（见 {@link #isInvulnerableTo(DamageSource)}）。 */
    private boolean damagingFromPart;

    private double targetX;
    private double targetY;
    private double targetZ;

    /** 模型翅膀扇动用的时间轴。 */
    public float animTime;
    public float prevAnimTime;

    public int deathTicks;
    private int healingTimer;
    @Nullable
    private EntityDragonMinion healingCircle;
    private final BossBarHelper bar;

    public EntityDragonBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.bar = new BossBarHelper(this.getDisplayName());
        this.noPhysics = true;
        this.setPersistenceRequired();
        this.parts[0] = new DragonBossPart(this, "head", 4.5F, 4.5F);
        this.parts[1] = new DragonBossPart(this, "body", 7.5F, 4.5F);
        this.parts[2] = new DragonBossPart(this, "tail1", 3.0F, 3.0F);
        this.parts[3] = new DragonBossPart(this, "tail2", 3.0F, 3.0F);
        this.parts[4] = new DragonBossPart(this, "tail3", 3.0F, 3.0F);
        this.parts[5] = new DragonBossPart(this, "wing1", 6.0F, 3.0F);
        this.parts[6] = new DragonBossPart(this, "wing2", 6.0F, 3.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 800D : 400.0D)
                // 原作只写血量与击退抗性：移速落回 0.7、跟随落回 16（位移由 setDeltaMovement 直接驱动）
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return this.parts;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DeathTicks", this.deathTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.deathTicks = tag.getInt("DeathTicks");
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

    // ---------------------------------------------------------------- 受伤

    /** 本体永远打不动（原作 {@code attackEntityFrom} 恒返回 false）。 */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.getY() <= this.level().getMinBuildHeight() && !this.level().isClientSide) {
            this.discard();
        }
        return false;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        // 本体不可被直接打（碰撞箱不在本体上），但部位转发进来的伤害必须放行，
        // 否则 attackFromPart 里的 super.hurt 会被这里挡掉，整只 Boss 打不死。
        return !this.damagingFromPart;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    /** 命中部位：头吃全额，其它部位除以 4；单次封顶 30；打中后重新选一个身前 5 格的目标点。 */
    public boolean attackFromPart(DragonBossPart part, DamageSource source, float amount) {
        if (this.level().isClientSide || this.deathTicks > 0) {
            return false;
        }
        amount = part == this.parts[0] ? amount : amount / 4.0F + 1.0F;
        if (amount > 30.0F) {
            amount = 10.0F + this.random.nextInt(10);
        }
        if (this.getHealth() <= 0.0F) {
            return false;
        }
        boolean hurt;
        this.damagingFromPart = true;
        try {
            hurt = super.hurt(source, amount);
        } finally {
            this.damagingFromPart = false;
        }
        if (hurt) {
            Vec3 look = this.getLookAngle();
            this.targetX = this.getX() + look.x * 5.0D;
            this.targetY = this.getY() + look.y * 5.0D;
            this.targetZ = this.getZ() + look.z * 5.0D;
            this.setTarget(null);
        }
        return hurt;
    }

    // ---------------------------------------------------------------- 主循环

    @Override
    public void aiStep() {
        this.prevAnimTime = this.animTime;
        this.animTime += this.getDeltaMovement().horizontalDistanceSqr() > 0.01D ? 0.12F : 0.06F;

        if (this.level().isClientSide) {
            this.updatePartPositions();
            super.aiStep();
            return;
        }

        this.bar.update(this);
        this.fly();
        this.updatePartPositions();
        this.collideWithParts();
        this.updateHealingCircle();
        super.aiStep();
    }

    /** 末影龙的飞法：朝目标点加速、转弯、选新目标。 */
    private void fly() {
        Vec3 pos = this.position();
        double dx = this.targetX - pos.x;
        double dy = this.targetY - pos.y;
        double dz = this.targetZ - pos.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);

        if (this.tickCount % 100 == 0 || horizontal < 20.0D) {
            this.setNewTarget();
        }

        float yawTarget = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float yawDelta = Mth.wrapDegrees(yawTarget - this.getYRot());
        yawDelta = Mth.clamp(yawDelta, -5.0F, 5.0F);
        this.setYRot(this.getYRot() + yawDelta);
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();

        Vec3 forward = new Vec3(-Mth.sin(this.getYRot() * Mth.DEG_TO_RAD), 0.0D,
                Mth.cos(this.getYRot() * Mth.DEG_TO_RAD));
        double vertical = Mth.clamp(dy, -0.6D, 0.6D) * 0.1D;
        double speed = this.getHealth() < this.getMaxHealth() * 0.25D ? 0.9D : 0.65D;
        Vec3 motion = new Vec3(forward.x * speed, vertical, forward.z * speed);
        this.setDeltaMovement(motion);
        this.setPos(pos.x + motion.x, pos.y + motion.y, pos.z + motion.z);

        float pitch = (float) (-Mth.atan2(dy, horizontal) * (180.0D / Math.PI)) * 0.35F;
        this.setXRot(Mth.clamp(pitch, -35.0F, 35.0F));
    }

    private void setNewTarget() {
        if (this.random.nextInt(2) == 0 && !this.level().players().isEmpty()) {
            Player player = this.level().players().get(this.random.nextInt(this.level().players().size()));
            this.targetX = player.getX();
            this.targetY = player.getY() + 10.0D;
            this.targetZ = player.getZ();
        } else {
            this.targetX = this.getX() + (this.random.nextDouble() * 120.0D - 60.0D);
            this.targetZ = this.getZ() + (this.random.nextDouble() * 120.0D - 60.0D);
            this.targetY = 70.0D + this.random.nextDouble() * 50.0D;
        }
        if (this.targetY < 10.0D) {
            this.targetY = 10.0D + this.random.nextDouble() * 30.0D;
        }
    }

    /** 每 tick 把 7 个部位摆到身上（原作 {@code updateDragonPartPositions} 的等价实现）。 */
    private void updatePartPositions() {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yaw);
        double fz = Mth.cos(yaw);
        double rx = Mth.cos(yaw);
        double rz = Mth.sin(yaw);
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();

        this.parts[1].setPos(x - fx * 1.5D, y + 0.6D, z - fz * 1.5D);
        double headLift = Mth.sin(this.getXRot() * Mth.DEG_TO_RAD) * 9.2D;
        this.parts[0].setPos(x + fx * 9.2D, y + 1.0D + headLift, z + fz * 9.2D);

        double flap = Mth.sin(this.animTime * 0.8F) * 1.5D;
        this.parts[5].setPos(x + rx * 6.5D, y + 2.0D + flap, z + rz * 6.5D);
        this.parts[6].setPos(x - rx * 6.5D, y + 2.0D + flap, z - rz * 6.5D);

        for (int i = 2; i < 5; ++i) {
            int index = i - 1;
            double distance = 3.0D + index * 3.0D;
            this.parts[i].setPos(x - fx * distance, y + 0.3D, z - fz * distance);
        }
    }

    /** 翅膀推开挡路生物；头撞到谁谁掉血。 */
    private void collideWithParts() {
        for (int i = 5; i < 7; ++i) {
            AABB box = this.parts[i].getBoundingBox();
            for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, box,
                    e -> e != this && e.isAlive() && !(e instanceof Player p && p.isCreative()))) {
                double d2 = victim.getX() - this.getX();
                double d4 = victim.getZ() - this.getZ();
                double distance = Math.max(d2 * d2 + d4 * d4, 0.01D);
                victim.push(d2 / distance * 4.0D, 0.2D, d4 / distance * 4.0D);
                victim.hurtMarked = true;
            }
        }
        AABB headBox = this.parts[0].getBoundingBox();
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, headBox,
                e -> e != this && e.isAlive() && !(e instanceof Player p && p.isCreative()))) {
            victim.hurt(this.damageSources().mobAttack(this), 10.0F);
            // 原作 502 行：硬核模式对头撞到的玩家追加 1 点穿甲绝对伤害（× 配置倍数）
            if (com.shinoow.abyssalcraft.config.ACConfig.hardcore()
                    && victim instanceof Player) {
                victim.invulnerableTime = 0;
                victim.hurt(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.hardcoreMobAttack(
                        this.level(), this),
                        (float) (1.0D * Math.max(com.shinoow.abyssalcraft.config.ACConfig.damageAmplifier(), 1.0D)));
            }
        }
    }

    /** 治疗圈：最近的龙仆从。 */
    private void updateHealingCircle() {
        if (++this.healingTimer < 10) {
            return;
        }
        this.healingTimer = 0;
        if (this.healingCircle == null || !this.healingCircle.isAlive()) {
            List<EntityDragonMinion> minions = this.level().getEntitiesOfClass(EntityDragonMinion.class,
                    this.getBoundingBox().inflate(32.0D));
            if (!minions.isEmpty() && this.random.nextInt(10) == 0) {
                this.healingCircle = minions.get(0);
            }
        }
        if (this.healingCircle == null) {
            return;
        }
        float health = this.getHealth();
        float max = this.getMaxHealth();
        if (health < max) {
            if (health < max * 0.5F) {
                this.setHealth(Math.max(1.0F, health - 1.0F));
            } else {
                this.setHealth(health + 1.0F);
            }
        }
        if (health < max * 0.25F) {
            this.setHealth(this.getHealth() + 1.0F);
            ServerLevel server = (ServerLevel) this.level();
            server.explode(this, this.getX(), this.getY() + 2.0D, this.getZ(), 10.0F, Level.ExplosionInteraction.MOB);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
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

        if (ticks == 1) {
            this.playSound(SoundEvents.ENDER_DRAGON_DEATH, 5.0F, 0.8F);
        }
        if (ticks < 200) {
            this.setPos(this.getX(), this.getY() + 0.1D, this.getZ());
            this.yBodyRot = this.getYRot() + 20.0F;
            this.setYRot(this.getYRot() + 20.0F);
            this.updatePartPositions();
        }
        if (ticks >= 180) {
            for (int i = 0; i < 20; ++i) {
                com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), ParticleTypes.EXPLOSION_EMITTER,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 12.0D,
                        this.getY() + this.random.nextDouble() * 8.0D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 12.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        if (!this.level().isClientSide) {
            if (ticks > 150 && ticks % 5 == 0) {
                int remaining = 500;
                while (remaining > 0) {
                    int split = Math.min(remaining, 50);
                    remaining -= split;
                    this.level().addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(
                            this.level(), this.getX(), this.getY(), this.getZ(), split));
                }
            }
            if (ticks == 100 || ticks == 120 || ticks == 140 || ticks == 160 || ticks == 180) {
                // 原作 EntityDragonBoss#onDeath：三种各 1 个（chunk_of_coralium / refined_coralium_ingot / coralium_plagued_flesh）
                this.dropItem(ACItems.CORALIUM.get(), 1);
                this.dropItem(ACItems.REFINED_CORALIUM_INGOT.get(), 1);
                this.dropItem(ACItems.CORALIUM_PLAGUED_FLESH.get(), 1);
            }
            if (ticks == 200) {
                this.dropItem(ACItems.EYE_OF_THE_ABYSS.get(), 1);
                this.bar.removeAll();
                this.discard();
            }
            // 原作：阿索拉倒下的三句遗言由「遗忘者（Oblivionaire）」说出
            if (ACConfig.SHOW_BOSS_DIALOGS.get() && this.level() instanceof ServerLevel server) {
                switch (ticks) {
                    case 20 -> BossDialog.oblivionaire(server, Component.translatable("message.asorah.death.1"));
                    case 80 -> BossDialog.oblivionaire(server, Component.translatable("message.asorah.death.2"));
                    case 140 -> BossDialog.oblivionaire(server, Component.translatable("message.asorah.death.3"));
                    default -> { }
                }
            }
        }
    }

    private void dropItem(net.minecraft.world.item.Item item, int count) {
        this.level().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(this.level(),
                this.getX() + (this.random.nextDouble() - 0.5D) * 6.0D,
                this.getY() + 2.0D + this.random.nextDouble() * 4.0D,
                this.getZ() + (this.random.nextDouble() - 0.5D) * 6.0D, new ItemStack(item, count)));
    }

    /**
     * 原作 {@code EntityDragonBoss#getLootTable} 返回 {@code ACLoot.ENTITY_ASORAH}，
     * 而 {@code asorah.json} 在 1.12 里就是空表 {@code {}} —— 阿索拉本体不靠战利品表，
     * 全部掉落由上面的死亡序列用 {@link #dropItem} 手工生成。
     * <p>
     * 这里必须显式指向 {@code entities/asorah}：注册名是 {@code dragon_boss}，
     * 默认会去找并不存在的 {@code entities/dragon_boss}。
     */
    @Override
    protected net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> getDefaultLootTable() {
        return net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.LOOT_TABLE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                        com.shinoow.abyssalcraft.AbyssalCraft.MOD_ID, "entities/asorah"));
    }
}


