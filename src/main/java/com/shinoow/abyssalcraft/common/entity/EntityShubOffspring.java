package com.shinoow.abyssalcraft.common.entity;

import com.shinoow.abyssalcraft.common.entity.base.EntityACMonster;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 莎布子嗣（原作 {@code shub_offspring}，精英）：1.0×2.9、40 血、4 攻，
 * 声音直接借羊叫（原作就是这么干的），音量 3.0，眼高 70% 身高。
 */
public class EntityShubOffspring extends EntityACMonster implements com.shinoow.abyssalcraft.api.entity.IEliteEntity {

    public EntityShubOffspring(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.standardGoals(0.35D);
        this.alertAlliesOnHurt();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 80D : 40.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 8D : 4.0D)
                // 原作没写移速与跟随，落回 0.7 / 16（baseAttributes 给的是 0.35）
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SHEEP_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.SHEEP_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SHEEP_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 3.0F;
    }

    @Override
    public float getVoicePitch() {
        return this.random.nextBoolean()
                ? (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.5F
                : (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 0.5F;
    }

    /** 原作 {@code getCanSpawnHere}：夜晚、海平面以上，且新月或按月相概率命中。 */
    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level,
                                   net.minecraft.world.entity.MobSpawnType spawnType) {
        if (level instanceof net.minecraft.world.level.Level world) {
            int phase = world.getMoonPhase();          // 0 = 满月 … 4 = 新月
            float factor = 1.0F - phase / 4.0F;        // 1.12 语义：0 = 新月，1 = 满月
            boolean allowed = !world.isDay() && this.getY() >= world.getSeaLevel()
                    && (phase == 4 || this.random.nextFloat() + 0.01F > factor);
            if (!allowed) {
                return false;
            }
        }
        return super.checkSpawnRules(level, spawnType);
    }
}