package com.shinoow.abyssalcraft.common.entity;

import com.shinoow.abyssalcraft.common.entity.base.EntityACMonster;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 骸骨巨人（原作 {@code skeleton_goliath}，精英）：1.0×4.5、60 血、10 攻、护甲厚、怕阳光，
 * 手持骸骨棒（武器落地后再接）。
 */
public class EntitySkeletonGoliath extends EntityACMonster implements com.shinoow.abyssalcraft.api.entity.IEliteEntity {

    public EntitySkeletonGoliath(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.standardGoals(1.0D);
        this.goalSelector.addGoal(5, new FleeSunGoal(this, 1.0D));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 120D : 60.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 20D : 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.FOLLOW_RANGE, 42.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return this.random.nextFloat() - this.random.nextFloat() * 0.2F + 0.6F;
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
