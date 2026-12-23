package com.shinoow.abyssalcraft.common.entity;

import com.shinoow.abyssalcraft.api.entity.IOmotholEntity;
import com.shinoow.abyssalcraft.common.entity.base.EntityACMonster;
import com.shinoow.abyssalcraft.common.entity.remnant.EntityRemnant;
import com.shinoow.abyssalcraft.common.util.ACHalloween;
import com.shinoow.abyssalcraft.registry.ACSounds;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 守门人仆从（原作 {@code gatekeeper_minion}，精英）：0.8×2.7、100 血、18 攻、跟随 64，
 * 击退抗性 0.2，免疫中毒、可水下呼吸、不自然消失。
 * <p>
 * 挨打时 1/10 概率尖叫（音量 3），并把 16 格内所有残骸激怒、拉向攻击者；
 * 出手是双手同时挥（原作 attackEntityAsMob 里 swingArm 主副手各一次）；
 * 踩踏声是蜘蛛脚步。万圣节攻击力 +5。
 */
public class EntityGatekeeperMinion extends EntityACMonster implements IOmotholEntity, com.shinoow.abyssalcraft.api.entity.IEliteEntity {

    public EntityGatekeeperMinion(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.standardGoals(0.35D, 0.35D, false);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 200D : 100.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 36D : 18.0D)
                // 原作没写移速，落回 0.7（baseAttributes 给的是 0.35）
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(MobEffects.POISON) && super.canBeAffected(effect);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        this.swing(InteractionHand.MAIN_HAND);
        this.swing(InteractionHand.OFF_HAND);
        return super.doHurtTarget(target);
    }

    /** 原作 attackEntityFrom：1/10 概率召唤残骸的怒火。 */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && this.random.nextInt(10) == 0) {
            Entity attacker = source.getEntity();
            if (attacker instanceof LivingEntity living) {
                for (EntityRemnant remnant : this.level().getEntitiesOfClass(EntityRemnant.class,
                        this.getBoundingBox().inflate(16.0D))) {
                    remnant.enrage(false, living);
                }
            }
            this.playSound(ACSounds.REMNANT_SCREAM.get(), 3.0F, 1.0F);
        }
        return super.hurt(source, amount);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData data) {
        data = super.finalizeSpawn(level, difficulty, reason, data);
        ACHalloween.applyDamageBoost(this, 5.0D);
        return data;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 1.0F);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ACSounds.SHADOW_DEATH.get();
    }
}
