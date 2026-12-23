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
 * 大恐惧孽生（原作 {@code greater_dread_spawn}）：1.2×1.2、50 血、12 攻、移速 0.4、
 * 跟随 42、击退抗性 0.2。
 * <p>
 * 近远切换与 1.12 一致：目标距离平方 &gt; 15、处于飞行状态或高出自身 4 格时改吐
 * 恐惧黏液（每 20 tick 一发，初速 1.6、散布 12，带骷髅射箭音），否则贴身近战。
 * 五只相邻（半径 5）且 32 格内小恐惧兽少于 4 只时融合；每 2000 tick 在同类不足 10 只时
 * 生一只恐惧孽生；死亡炸出两只恐惧孽生。
 */
public class EntityGreaterDreadSpawn extends EntityDreadClimber {

    private int rangedCooldown;

    public EntityGreaterDreadSpawn(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.standardGoals(0.35D, 0.4D, true);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 100D : 50.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 24D : 12.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(Attributes.FOLLOW_RANGE, 42.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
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
        if (target != null && this.rangedCooldown <= 0 && this.shouldAttackRanged(target)) {
            this.throwSlug(target);
            this.rangedCooldown = 20;
        }
        if (this.tickCount % 20 == 0) {
            var nearby = this.level().getEntitiesOfClass(EntityGreaterDreadSpawn.class, this.getBoundingBox().inflate(5.0D));
            var beasts = this.level().getEntitiesOfClass(EntityLesserDreadbeast.class, this.getBoundingBox().inflate(32.0D));
            if (nearby.size() >= 5 && beasts.size() < 4) {
                for (int i = 0; i < 5; i++) {
                    nearby.get(i).discard();
                }
                EntityLesserDreadbeast beast = ACEntities.LESSER_DREADBEAST.get().create(this.level());
                if (beast != null) {
                    beast.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                    this.level().addFreshEntity(beast);
                }
                this.discard();
                return;
            }
        }
        if (this.tickCount % 2000 == 0) {
            var spawns = this.level().getEntitiesOfClass(EntityDreadSpawn.class, this.getBoundingBox().inflate(32.0D));
            if (spawns.size() < 10) {
                this.spawnOne();
            }
        }
    }

    private boolean shouldAttackRanged(LivingEntity target) {
        return this.distanceToSqr(target) > 15.0D
                || target instanceof FlyingMob
                || target.getY() > this.getY() + 4.0D;
    }

    private void throwSlug(LivingEntity target) {
        EntityDreadSlug slug = new EntityDreadSlug(this.level(), this);
        double dx = target.getX() - this.getX();
        double dy = target.getY() + target.getEyeHeight() - 1.1D - slug.getY();
        double dz = target.getZ() - this.getZ();
        float arc = Mth.sqrt((float) (dx * dx + dz * dz)) * 0.2F;
        slug.shoot(dx, dy + arc, dz, 1.6F, 12.0F);
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(slug);
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        if (!this.level().isClientSide) {
            this.spawnOne();
            this.spawnOne();
        }
        super.die(source);
    }

    private void spawnOne() {
        EntityDreadSpawn spawn = ACEntities.DREAD_SPAWN.get().create(this.level());
        if (spawn != null) {
            spawn.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
            this.level().addFreshEntity(spawn);
        }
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
        return this.random.nextFloat() - this.random.nextFloat() * 0.2F + 0.6F;
    }
    /** 原作 {@code getCanSpawnHere}：32 格内同类不足 4 只才允许生成。 */
    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level,
                                   net.minecraft.world.entity.MobSpawnType spawnType) {
        if (level instanceof net.minecraft.world.level.Level world
                && world.getEntitiesOfClass(EntityGreaterDreadSpawn.class, this.getBoundingBox().inflate(32.0D)).size() >= 4) {
            return false;
        }
        return super.checkSpawnRules(level, spawnType);
    }
}
