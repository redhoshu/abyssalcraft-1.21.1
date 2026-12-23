package com.shinoow.abyssalcraft.common.entity.dread;

import com.shinoow.abyssalcraft.common.entity.projectile.EntityDreadSlug;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 小恐惧兽（原作 {@code lesser_dreadbeast}，精英）：1.8×1.8、100 血、18 攻、移速 0.35、
 * 跟随 42、击退抗性 0.4，节肢类生物。
 * <p>
 * 会爬墙、可水下呼吸、32 格内同类不超过 4 只；远程同大恐惧孽生但散布 15；
 * 每 400 tick 生恐惧孽生（同类不足 10 只）、每 10000 tick 生大恐惧孽生（不足 4 只）；
 * 死亡炸出两只大恐惧孽生。
 */
public class EntityLesserDreadbeast extends EntityDreadClimber implements com.shinoow.abyssalcraft.api.entity.IEliteEntity {

    private int rangedCooldown;

    public EntityLesserDreadbeast(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.standardGoals(0.35D);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 200D : 100.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 36D : 18.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.FOLLOW_RANGE, 42.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4D);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        if (this.rangedCooldown > 0) {
            --this.rangedCooldown;
        }
        LivingEntity target = this.getTarget();
        if (target != null && this.rangedCooldown <= 0
                && (this.distanceToSqr(target) > 15.0D || target instanceof FlyingMob || target.getY() > this.getY() + 4.0D)) {
            this.throwSlug(target);
            this.rangedCooldown = 20;
        }
        if (this.tickCount % 400 == 0) {
            var spawns = this.level().getEntitiesOfClass(EntityDreadSpawn.class, this.getBoundingBox().inflate(32.0D));
            if (spawns.size() < com.shinoow.abyssalcraft.config.ACConfig.dreadSpawnSpawnLimit()) {
                this.spawn(ACEntities.DREAD_SPAWN.get());
            }
        }
        if (this.tickCount % 10000 == 0) {
            var greaters = this.level().getEntitiesOfClass(EntityGreaterDreadSpawn.class, this.getBoundingBox().inflate(32.0D));
            if (greaters.size() < com.shinoow.abyssalcraft.config.ACConfig.greaterDreadSpawnSpawnLimit()) {
                this.spawn(ACEntities.GREATER_DREAD_SPAWN.get());
            }
        }
    }

    private void throwSlug(LivingEntity target) {
        EntityDreadSlug slug = new EntityDreadSlug(this.level(), this);
        double dx = target.getX() - this.getX();
        double dy = target.getY() + target.getEyeHeight() - 1.1D - slug.getY();
        double dz = target.getZ() - this.getZ();
        float arc = Mth.sqrt((float) (dx * dx + dz * dz)) * 0.2F;
        slug.shoot(dx, dy + arc, dz, 1.6F, 15.0F);
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(slug);
    }

    private void spawn(EntityType<? extends Monster> type) {
        Monster mob = type.create(this.level());
        if (mob != null) {
            mob.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
            this.level().addFreshEntity(mob);
        }
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        if (!this.level().isClientSide) {
            this.spawn(ACEntities.GREATER_DREAD_SPAWN.get());
            this.spawn(ACEntities.GREATER_DREAD_SPAWN.get());
        }
        super.die(source);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ACSounds.DREADSPAWN_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return ACSounds.DREADSPAWN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ACSounds.DREADSPAWN_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return this.random.nextFloat() - this.random.nextFloat() * 0.2F + 0.3F;
    }
    /** 原作 {@code getCanSpawnHere}：32 格内同类不足 4 只才允许生成。 */
    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level,
                                   net.minecraft.world.entity.MobSpawnType spawnType) {
        if (level instanceof net.minecraft.world.level.Level world
                && world.getEntitiesOfClass(EntityLesserDreadbeast.class, this.getBoundingBox().inflate(32.0D)).size() >= 4) {
            return false;
        }
        return super.checkSpawnRules(level, spawnType);
    }
}
